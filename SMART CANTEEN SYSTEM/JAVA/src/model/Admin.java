package model;

public class Admin extends User {
    public Admin(long userId, String fullName, String phone, String username) {
        super(userId, fullName, phone, username);
    }

    public String getRoleCode() { return "ADMIN"; }
    public String getRoleLabel() { return "Administrator"; }
}
