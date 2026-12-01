package model;

/** Abstract parent class for every authenticated account. */
public abstract class User {
    private long userId;
    private String fullName;
    private String phone;
    private String username;

    public User(long userId, String fullName, String phone, String username) {
        this.userId = userId;
        this.fullName = fullName;
        this.phone = phone;
        this.username = username;
    }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public abstract String getRoleCode();
    public abstract String getRoleLabel();
}
