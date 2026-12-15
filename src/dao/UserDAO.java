
package dao;

import database.DatabaseConnection;
import model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

public class UserDAO {

    // Hash password using SHA-256
    private String hashPassword(String password)
            throws Exception {

        MessageDigest md =
                MessageDigest.getInstance("SHA-256");

        byte[] hash = md.digest(
                password.getBytes(StandardCharsets.UTF_8)
        );

        StringBuilder hex = new StringBuilder();

        for (byte b : hash) {
            hex.append(String.format("%02x", b));
        }

        return hex.toString();
    }

    // Register a new user
    public boolean register(String username,
                            String password,
                            String fullName) {

        String sql = "INSERT INTO users " +
                "(username, password, full_name) " +
                "VALUES (?, ?, ?)";

        try (Connection con =
                     DatabaseConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, hashPassword(password));
            ps.setString(3, fullName);

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            System.out.println("Registration failed: "
                    + e.getMessage());
            return false;
        }
    }

    // Login an existing user
    public User login(String username, String password) {

        String sql = "SELECT * FROM users " +
                "WHERE username = ? AND password = ?";

        try (Connection con =
                     DatabaseConnection.getConnection();
             PreparedStatement ps =
                     con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, hashPassword(password));

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return new User(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("full_name"),
                            rs.getDouble("balance")
                    );
                }
            }

        } catch (Exception e) {
            System.out.println("Login failed: "
                    + e.getMessage());
        }

        return null;
    }
}
