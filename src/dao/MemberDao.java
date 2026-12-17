package dao;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.MemberReguler;
import model.MemberVip;

public class MemberDao {

    private static final String SELECT =
            "SELECT id_member, nama, no_hp, jenis, saldo, poin FROM member";

    // Menyimpan member baru
    public int tambah(String nama, String noHp, String jenis) throws SQLException {
        String sql = "INSERT INTO member (nama, no_hp, jenis) VALUES (?, ?, ?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nama);
            ps.setString(2, noHp);
            ps.setString(3, jenis);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // Mencari berdasarkan ID atau sebagian nama
    public List<MemberReguler> cari(String kataKunci) throws SQLException {
        String sql = SELECT + " WHERE CAST(id_member AS CHAR) = ? OR nama LIKE ? ORDER BY id_member";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kataKunci);
            ps.setString(2, "%" + kataKunci + "%");
            
            try (ResultSet rs = ps.executeQuery()) {
                List<MemberReguler> daftar = new ArrayList<>();
                while (rs.next()) {
                    daftar.add(petakan(rs));
                }
                return daftar;
            }
        }
    }

    // Mengembalikan null jika ID tidak ditemukan
    public MemberReguler cariById(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(SELECT + " WHERE id_member = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    public void ubah(int id, String nama, String noHp, String jenis) throws SQLException {
        jalankan("UPDATE member SET nama = ?, no_hp = ?, jenis = ? WHERE id_member = ?",
                nama, noHp, jenis, id);
    }

    public void hapus(int id) throws SQLException {
        jalankan("DELETE FROM member WHERE id_member = ?", id);
    }

    public void topUpSaldo(int id, double jumlah) throws SQLException {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah top up harus lebih dari 0.");
        }
        jalankan("UPDATE member SET saldo = saldo + ? WHERE id_member = ?", jumlah, id);
    }

    public boolean potongSaldo(Connection c, int id, double jumlah, int poin) throws SQLException {
        String sql = "UPDATE member SET saldo = saldo - ?, poin = poin + ? "
                + "WHERE id_member = ? AND saldo >= ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDouble(1, jumlah);
            ps.setInt(2, poin);
            ps.setInt(3, id);
            ps.setDouble(4, jumlah);
            return ps.executeUpdate() == 1;
        }
    }

    private void jalankan(String sql, Object... parameter) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < parameter.length; i++) {
                ps.setObject(i + 1, parameter[i]);
            }
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Data member tidak ditemukan.");
            }
        }
    }

    private MemberReguler petakan(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_member");
        String nama = rs.getString("nama");
        String noHp = rs.getString("no_hp");
        double saldo = rs.getDouble("saldo");
        int poin = rs.getInt("poin");
        return "VIP".equalsIgnoreCase(rs.getString("jenis"))
                ? new MemberVip(id, nama, noHp, saldo, poin)
                : new MemberReguler(id, nama, noHp, saldo, poin);
    }
}
