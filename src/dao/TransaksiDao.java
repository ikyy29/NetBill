package dao;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.MemberReguler;
import model.Transaksi;

public class TransaksiDao {

    private static final String SELECT = "SELECT id_transaksi, id_operator, id_member, nama_pelanggan, nomor_pc, " + "jenis_paket, durasi_jam, total_bayar, waktu_mulai, waktu_selesai " + "FROM transaksi";

    private final MemberDao memberDao = new MemberDao();

    // Menyimpan transaksi selesai sekaligus memotong saldo & menambah poin jika pelanggan adalah member
    public void simpan(Transaksi t) throws SQLException { String sql = "INSERT INTO transaksi (id_operator, id_member, nama_pelanggan, nomor_pc, " + "jenis_paket, durasi_jam, total_bayar, waktu_mulai, waktu_selesai) " + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                if (t.getPelanggan() instanceof MemberReguler) {
                    int poin = t.hitungPoinDidapat();
                    boolean cukup = memberDao.potongSaldo(
                            c, t.getPelanggan().getId(), t.getTotalBayar(), poin);
                    if (!cukup) {
                        throw new SQLException("Saldo member tidak mencukupi.");
                    }
                }

                int idOperator = ambilIdOperatorValid(c, t.getIdOperator());

                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, idOperator);
                    if (t.getIdMember() != null) {
                        ps.setInt(2, t.getIdMember());
                    } else {
                        ps.setNull(2, Types.INTEGER);
                    }
                    ps.setString(3, t.getNamaPelanggan());
                    ps.setString(4, t.getNomorPc());
                    ps.setString(5, t.getJenisPaket());
                    ps.setInt(6, t.getDurasiJam());
                    ps.setDouble(7, t.getTotalBayar());
                    ps.setTimestamp(8, Timestamp.valueOf(
                            t.getWaktuMulai() != null ? t.getWaktuMulai() : LocalDateTime.now()));
                    ps.setTimestamp(9, Timestamp.valueOf(
                            t.getWaktuSelesai() != null ? t.getWaktuSelesai() : LocalDateTime.now()));
                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) {
                            t.setIdTransaksi(rs.getInt(1));
                        }
                    }
                }

                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // Memuat daftar riwayat transaksi (bisa difilter per jenis paket atau "Semua")
    public List<Transaksi> muatRiwayat(String filterPaket) throws SQLException {
        boolean pakaiFilter = filterPaket != null
                && !filterPaket.isEmpty()
                && !"Semua".equalsIgnoreCase(filterPaket);

        String sql = pakaiFilter
                ? SELECT + " WHERE jenis_paket = ? ORDER BY id_transaksi DESC"
                : SELECT + " ORDER BY id_transaksi DESC";

        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (pakaiFilter) {
                ps.setString(1, filterPaket);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Transaksi> daftar = new ArrayList<>();
                while (rs.next()) {
                    daftar.add(petakan(rs));
                }
                return daftar;
            }
        }
    }

    // Menghitung total seluruh pendapatan dari tabel transaksi
    public double hitungTotalPendapatan() throws SQLException {
        String sql = "SELECT COALESCE(SUM(total_bayar), 0) FROM transaksi";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0;
        }
    }

    private int ambilIdOperatorValid(Connection c, int idDefault) throws SQLException {
        String sql = "SELECT id_operator FROM operator ORDER BY id_operator LIMIT 1";
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : idDefault;
        }
    }

    private Transaksi petakan(ResultSet rs) throws SQLException {
        int idTransaksi = rs.getInt("id_transaksi");
        int idOperator = rs.getInt("id_operator");
        int rawMember = rs.getInt("id_member");
        Integer idMember = rs.wasNull() ? null : rawMember;

        String namaPelanggan = rs.getString("nama_pelanggan");
        String nomorPc = rs.getString("nomor_pc");
        String jenisPaket = rs.getString("jenis_paket");
        int durasiJam = rs.getInt("durasi_jam");
        double totalBayar = rs.getDouble("total_bayar");

        Timestamp tsMulai = rs.getTimestamp("waktu_mulai");
        Timestamp tsSelesai = rs.getTimestamp("waktu_selesai");
        LocalDateTime mulai = tsMulai != null ? tsMulai.toLocalDateTime() : null;
        LocalDateTime selesai = tsSelesai != null ? tsSelesai.toLocalDateTime() : null;

        return new Transaksi(idTransaksi, idOperator, idMember, namaPelanggan, nomorPc, jenisPaket, durasiJam, totalBayar, mulai, selesai);
    }
}
