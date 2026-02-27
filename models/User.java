package models;

public abstract class User {
    private int userId;
    private String username;
    private String password;

    public User(int userId, String username, String password) {
        if (username == null || username.isBlank())
            throw new IllegalArgumentException("Username cannot be empty.");
        if (password == null || password.isBlank())
            throw new IllegalArgumentException("Password cannot be empty.");

        this.userId = userId;
        this.username = username.trim();
        this.password = password.trim();
    }

    public boolean login(String username, String password) {
        return this.username.equals(username) && this.password.equals(password);
    }

    public abstract String getRole();

    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    @Override
    public String toString() {
        return String.format("[%s] ID: %d | Username: %s", getRole(), userId, username);
    }

}
