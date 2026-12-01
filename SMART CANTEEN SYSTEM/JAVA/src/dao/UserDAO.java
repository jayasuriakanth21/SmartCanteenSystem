package dao;

import database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Data access for customer and administrator accounts. */
public class UserDAO {
    public static class UserRecord {
        private final long userId;
        private final String fullName;
        private final String phone;
        private final String username;
        private final String role;
        private final String salt;
        private final String passwordHash;

        public UserRecord(long userId, String fullName, String phone, String username,
                          String role, String salt, String passwordHash) {
            this.userId = userId;
            this.fullName = fullName;
            this.phone = phone;
            this.username = username;
            this.role = role;
            this.salt = salt;
            this.passwordHash = passwordHash;
        }
        public long getUserId() { return userId; }
        public String getFullName() { return fullName; }
        public String getPhone() { return phone; }
        public String getUsername() { return username; }
        public String getRole() { return role; }
        public String getSalt() { return salt; }
        public String getPasswordHash() { return passwordHash; }
    }

    public boolean usernameExists(String username) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username = ? LIMIT 1";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public boolean phoneExists(String phone) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE phone = ? LIMIT 1";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, phone);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    public long createUser(String fullName, String phone, String username,
                           String salt, String passwordHash, String role) throws SQLException {
        String sql = "INSERT INTO users (full_name, phone, username, password_salt, password_hash, role) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, fullName);
            statement.setString(2, phone);
            statement.setString(3, username);
            statement.setString(4, salt);
            statement.setString(5, passwordHash);
            statement.setString(6, role);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }
        throw new SQLException("The database did not return a new user ID.");
    }

    public UserRecord findByUsername(String username) throws SQLException {
        String sql = "SELECT user_id, full_name, phone, username, role, password_salt, password_hash FROM users WHERE username = ? LIMIT 1";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return new UserRecord(result.getLong("user_id"), result.getString("full_name"),
                            result.getString("phone"), result.getString("username"), result.getString("role"),
                            result.getString("password_salt"), result.getString("password_hash"));
                }
            }
        }
        return null;
    }

    public boolean adminExists() throws SQLException {
        String sql = "SELECT 1 FROM users WHERE role = 'ADMIN' LIMIT 1";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            return result.next();
        }
    }
}
