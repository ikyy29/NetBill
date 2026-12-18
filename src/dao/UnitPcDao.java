package dao;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.UnitPc;

/**
 * DAO JDBC untuk operasi CRUD data unit PC pada tabel unit_pc.
 * Dikerjakan oleh: Anggota 1
 */
public class UnitPcDao {

    private static final String SELECT =
            "SELECT nomor_pc, spesifikasi, status FROM unit_pc";

    /**
     * Mengambil seluruh data unit PC terurut berdasarkan nomor_pc.
     *
     * @return daftar seluruh UnitPc
     * @throws SQLException jika terjadi kesalahan koneksi/query database
     */
    public List<UnitPc> getAll() throws SQLException {
        String sql = SELECT + " ORDER BY nomor_pc ASC";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<UnitPc> daftar = new ArrayList<>();
            while (rs.next()) {
                daftar.add(petakan(rs));
            }
            return daftar;
        }
    }

    /**
     * Alias dari getAll() untuk kompatibilitas dengan Class Diagram.
     *
     * @return daftar seluruh UnitPc
     * @throws SQLException jika terjadi kesalahan koneksi/query database
     */
    public List<UnitPc> getAllUnitPc() throws SQLException {
        return getAll();
    }

    /**
     * Mengambil daftar unit PC yang berstatus 'Tersedia', terurut berdasarkan nomor_pc.
     *
     * @return daftar UnitPc yang tersedia
     * @throws SQLException jika terjadi kesalahan koneksi/query database
     */
    public List<UnitPc> getTersedia() throws SQLException {
        String sql = SELECT + " WHERE status = ? ORDER BY nomor_pc ASC";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, UnitPc.STATUS_TERSEDIA);
            try (ResultSet rs = ps.executeQuery()) {
                List<UnitPc> daftar = new ArrayList<>();
                while (rs.next()) {
                    daftar.add(petakan(rs));
                }
                return daftar;
            }
        }
    }

    /**
     * Mencari satu unit PC berdasarkan nomor_pc (PRIMARY KEY).
     *
     * @param nomorPc nomor PC (misalnya "PC-01")
     * @return objek UnitPc jika ditemukan, atau null jika tidak ada
     * @throws SQLException jika terjadi kesalahan koneksi/query database
     */
    public UnitPc getByNomorPc(String nomorPc) throws SQLException {
        if (nomorPc == null || nomorPc.trim().isEmpty()) {
            return null;
        }

        String sql = SELECT + " WHERE nomor_pc = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nomorPc.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    /**
     * Menambahkan unit PC baru ke tabel unit_pc.
     *
     * @param pc objek UnitPc yang akan disimpan
     * @return true jika berhasil ditambahkan
     * @throws SQLException jika terjadi kesalahan koneksi/query database
     */
    public boolean insert(UnitPc pc) throws SQLException {
        if (pc == null || pc.getNomorPc() == null || pc.getNomorPc().trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor PC tidak boleh kosong.");
        }
        if (pc.getSpesifikasi() == null || pc.getSpesifikasi().trim().isEmpty()) {
            throw new IllegalArgumentException("Spesifikasi PC tidak boleh kosong.");
        }

        String statusValid = (pc.getStatus() == null || pc.getStatus().trim().isEmpty())
                ? UnitPc.STATUS_TERSEDIA
                : normalisasiStatus(pc.getStatus());

        String sql = "INSERT INTO unit_pc (nomor_pc, spesifikasi, status) VALUES (?, ?, ?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pc.getNomorPc().trim());
            ps.setString(2, pc.getSpesifikasi().trim());
            ps.setString(3, statusValid);
            return ps.executeUpdate() == 1;
        }
    }

    /**
     * Alias dari insert(UnitPc) untuk kompatibilitas dengan Class Diagram.
     *
     * @param pc objek UnitPc yang akan disimpan
     * @return true jika berhasil ditambahkan
     * @throws SQLException jika terjadi kesalahan koneksi/query database
     */
    public boolean tambahUnitPc(UnitPc pc) throws SQLException {
        return insert(pc);
    }

    /**
     * Memperbarui spesifikasi dan status unit PC berdasarkan nomor_pc.
     *
     * @param pc objek UnitPc dengan data terbaru
     * @return true jika baris ditemukan dan berhasil diperbarui
     * @throws SQLException jika terjadi kesalahan koneksi/query database
     */
    public boolean update(UnitPc pc) throws SQLException {
        if (pc == null || pc.getNomorPc() == null || pc.getNomorPc().trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor PC tidak boleh kosong.");
        }
        if (pc.getSpesifikasi() == null || pc.getSpesifikasi().trim().isEmpty()) {
            throw new IllegalArgumentException("Spesifikasi PC tidak boleh kosong.");
        }

        String statusValid = normalisasiStatus(pc.getStatus());
        String sql = "UPDATE unit_pc SET spesifikasi = ?, status = ? WHERE nomor_pc = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, pc.getSpesifikasi().trim());
            ps.setString(2, statusValid);
            ps.setString(3, pc.getNomorPc().trim());
            return ps.executeUpdate() == 1;
        }
    }

    /**
     * Memperbarui status unit PC ('Tersedia', 'Digunakan', atau 'Maintenance').
     *
     * @param nomorPc nomor PC yang akan diubah statusnya
     * @param status  status baru sesuai ENUM database
     * @return true jika baris ditemukan dan berhasil diperbarui
     * @throws SQLException jika terjadi kesalahan koneksi/query database
     */
    public boolean updateStatus(String nomorPc, String status) throws SQLException {
        if (nomorPc == null || nomorPc.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor PC tidak boleh kosong.");
        }

        String statusValid = normalisasiStatus(status);
        String sql = "UPDATE unit_pc SET status = ? WHERE nomor_pc = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, statusValid);
            ps.setString(2, nomorPc.trim());
            return ps.executeUpdate() == 1;
        }
    }

    /**
     * Menghapus unit PC berdasarkan nomor_pc.
     *
     * @param nomorPc nomor PC yang akan dihapus
     * @return true jika baris ditemukan dan berhasil dihapus
     * @throws SQLException jika terjadi kesalahan koneksi/query database
     */
    public boolean delete(String nomorPc) throws SQLException {
        if (nomorPc == null || nomorPc.trim().isEmpty()) {
            throw new IllegalArgumentException("Nomor PC tidak boleh kosong.");
        }

        String sql = "DELETE FROM unit_pc WHERE nomor_pc = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nomorPc.trim());
            return ps.executeUpdate() == 1;
        }
    }

    /**
     * Alias dari delete(String) untuk kompatibilitas dengan Class Diagram.
     *
     * @param nomorPc nomor PC yang akan dihapus
     * @return true jika baris ditemukan dan berhasil dihapus
     * @throws SQLException jika terjadi kesalahan koneksi/query database
     */
    public boolean hapusUnitPc(String nomorPc) throws SQLException {
        return delete(nomorPc);
    }

    private UnitPc petakan(ResultSet rs) throws SQLException {
        String nomorPc = rs.getString("nomor_pc");
        String spesifikasi = rs.getString("spesifikasi");
        String status = rs.getString("status");
        return new UnitPc(nomorPc, spesifikasi, status);
    }

    private String normalisasiStatus(String status) {
        if (status == null) {
            throw new IllegalArgumentException(
                    "Status PC harus salah satu dari: Tersedia, Digunakan, Maintenance.");
        }
        String trimmed = status.trim();
        if (UnitPc.STATUS_TERSEDIA.equalsIgnoreCase(trimmed)) {
            return UnitPc.STATUS_TERSEDIA;
        }
        if (UnitPc.STATUS_DIGUNAKAN.equalsIgnoreCase(trimmed)) {
            return UnitPc.STATUS_DIGUNAKAN;
        }
        if (UnitPc.STATUS_MAINTENANCE.equalsIgnoreCase(trimmed)) {
            return UnitPc.STATUS_MAINTENANCE;
        }
        throw new IllegalArgumentException(
                "Status PC tidak valid: '" + status
                        + "'. Gunakan: Tersedia, Digunakan, atau Maintenance.");
    }
}
