package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Konfigurasi koneksi JDBC ke database MySQL (Laragon).
 * Dikerjakan oleh: Anggota 1
 */
public class DatabaseConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/warnet_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private DatabaseConnection() {
        // Mencegah instansiasi langsung
    }

    /**
     * Membuka dan mengembalikan koneksi baru ke database warnet_db.
     *
     * @return objek Connection yang aktif
     * @throws SQLException jika koneksi ke database gagal
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL JDBC tidak ditemukan. Pastikan JAR sudah ditambahkan di folder lib/.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
