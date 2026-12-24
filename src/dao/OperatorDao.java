package dao;

import config.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Operator;

public class OperatorDao {

    public Operator login(String username, String password) throws SQLException {
        if (username == null || username.trim().isEmpty()
                || password == null || password.isEmpty()) {
            return null;
        }

        String sql = "SELECT id_operator, username, nama FROM operator "
                + "WHERE username = ? AND password = SHA2(?, 256)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Operator(
                            rs.getInt("id_operator"),
                            rs.getString("username"),
                            rs.getString("nama"));
                }
                return null;
            }
        }
    }
}
