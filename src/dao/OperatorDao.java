package dao;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Operator;

/**
 * DAO JDBC untuk autentikasi dan pembacaan data operator dari tabel operator.
 * Dikerjakan oleh: Anggota 1
 */
public class OperatorDao {

    private static final String SELECT =
            "SELECT id_operator, username, nama FROM operator";

    /**
     * Memverifikasi kredensial operator menggunakan hash SHA-256 di MySQL.
     *
     * @param username username operator
     * @param password password mentah dari form login
     * @return objek Operator jika cocok, atau null jika login gagal
     * @throws SQLException jika terjadi kesalahan koneksi/query database
     */
    public Operator login(String username, String password) throws SQLException {
        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return null;
        }

        String sql = SELECT + " WHERE username = ? AND password = SHA2(?, 256)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    /**
     * Memvalidasi login operator dan mengembalikan status berhasil/gagal.
     *
     * @param username username operator
     * @param password password mentah dari form login
     * @return true jika kredensial valid, false jika tidak
     * @throws SQLException jika terjadi kesalahan koneksi/query database
     */
    public boolean validasiLogin(String username, String password) throws SQLException {
        return login(username, password) != null;
    }

    /**
     * Mengambil data operator berdasarkan id_operator.
     *
     * @param idOperator ID operator
     * @return objek Operator jika ditemukan, atau null jika tidak ada
     * @throws SQLException jika terjadi kesalahan koneksi/query database
     */
    public Operator getById(int idOperator) throws SQLException {
        String sql = SELECT + " WHERE id_operator = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idOperator);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    /**
     * Mengambil data operator berdasarkan username.
     *
     * @param username username operator
     * @return objek Operator jika ditemukan, atau null jika tidak ada
     * @throws SQLException jika terjadi kesalahan koneksi/query database
     */
    public Operator getByUsername(String username) throws SQLException {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }

        String sql = SELECT + " WHERE username = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? petakan(rs) : null;
            }
        }
    }

    /**
     * Mengambil nama operator berdasarkan username (sesuai Class Diagram).
     *
     * @param username username operator
     * @return nama operator jika ditemukan, atau null jika tidak ada
     * @throws SQLException jika terjadi kesalahan koneksi/query database
     */
    public String getOperator(String username) throws SQLException {
        Operator op = getByUsername(username);
        return op != null ? op.getNama() : null;
    }

    private Operator petakan(ResultSet rs) throws SQLException {
        int idOperator = rs.getInt("id_operator");
        String username = rs.getString("username");
        String nama = rs.getString("nama");
        return new Operator(idOperator, username, nama);
    }
}
