package model;

import enums.Role;

/**
 * This is the base blueprint for anyone accessing the system.
 * It's abstract because you can't just be a "User"—you have to be an Admin or a Waiter.
 */
public abstract class User {
    protected String username;
    protected String password;
    protected Role role;

    public User(String username, String password, Role role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public String getUsername() { return username; }
    public Role getRole() { return role; }

    // Simple security check to see if the provided password matches our records
    public boolean checkPassword(String pw) {
        return this.password.equals(pw);
    }
}