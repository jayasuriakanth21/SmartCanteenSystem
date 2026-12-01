package service;

import dao.UserDAO;
import java.sql.SQLException;
import java.util.regex.Pattern;
import model.Admin;
import model.Customer;
import model.User;
import util.PasswordUtil;

public class UserService {
    private final UserDAO userDAO;
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_.]{4,40}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9+() -]{7,20}$");

    public UserService() { this(new UserDAO()); }
    public UserService(UserDAO userDAO) { this.userDAO = userDAO; }

    public Customer registerCustomer(String fullName, String phone, String username, char[] password) throws SQLException {
        validateAccount(fullName, phone, username, password);
        if (userDAO.usernameExists(username)) {
            throw new IllegalArgumentException("That username is already registered.");
        }
        if (userDAO.phoneExists(phone)) {
            throw new IllegalArgumentException("That phone number is already registered.");
        }
        String salt = PasswordUtil.newSalt();
        String hash = PasswordUtil.hashPassword(password, salt);
        try {
            long id = userDAO.createUser(fullName.trim(), phone.trim(), username.trim(), salt, hash, "CUSTOMER");
            return new Customer(id, fullName.trim(), phone.trim(), username.trim());
        } catch (SQLException e) {
            // The database unique constraints remain the final protection against race conditions.
            if (e.getErrorCode() == 1062) {
                throw new IllegalArgumentException("Username or phone number is already registered.", e);
            }
            throw e;
        }
    }

    public Admin createInitialAdmin(String fullName, String phone, String username, char[] password) throws SQLException {
        if (userDAO.adminExists()) {
            throw new IllegalStateException("An administrator already exists. Use Admin Login instead.");
        }
        validateAccount(fullName, phone, username, password);
        if (userDAO.usernameExists(username)) {
            throw new IllegalArgumentException("That username is already registered.");
        }
        if (userDAO.phoneExists(phone)) {
            throw new IllegalArgumentException("That phone number is already registered.");
        }
        String salt = PasswordUtil.newSalt();
        String hash = PasswordUtil.hashPassword(password, salt);
        long id = userDAO.createUser(fullName.trim(), phone.trim(), username.trim(), salt, hash, "ADMIN");
        return new Admin(id, fullName.trim(), phone.trim(), username.trim());
    }

    public boolean adminExists() throws SQLException {
        return userDAO.adminExists();
    }

    public User login(String username, char[] password) throws SQLException {
        if (username == null || username.trim().length() == 0 || password == null) {
            return null;
        }
        UserDAO.UserRecord record = userDAO.findByUsername(username.trim());
        if (record == null || !PasswordUtil.verify(password, record.getSalt(), record.getPasswordHash())) {
            return null;
        }
        if ("ADMIN".equals(record.getRole())) {
            return new Admin(record.getUserId(), record.getFullName(), record.getPhone(), record.getUsername());
        }
        return new Customer(record.getUserId(), record.getFullName(), record.getPhone(), record.getUsername());
    }

    private void validateAccount(String fullName, String phone, String username, char[] password) {
        if (fullName == null || fullName.trim().length() < 2 || fullName.trim().length() > 100) {
            throw new IllegalArgumentException("Name must contain between 2 and 100 characters.");
        }
        if (phone == null || !PHONE_PATTERN.matcher(phone.trim()).matches()) {
            throw new IllegalArgumentException("Enter a valid phone number (7-20 digits or phone punctuation characters).");
        }
        if (username == null || !USERNAME_PATTERN.matcher(username.trim()).matches()) {
            throw new IllegalArgumentException("Username must be 4-40 characters using letters, numbers, underscore, or dot.");
        }
        if (password == null || password.length < 8 || password.length > 128) {
            throw new IllegalArgumentException("Password must contain 8-128 characters.");
        }
    }
}
