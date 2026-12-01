package model;

public class Customer extends User {
    public Customer(long userId, String fullName, String phone, String username) {
        super(userId, fullName, phone, username);
    }

    public String getRoleCode() { return "CUSTOMER"; }
    public String getRoleLabel() { return "Customer"; }
}
