package model;

import enums.Role;

public class Admin extends User {
    public Admin(String username, String password) {
        // Pass credentials to the parent User class and automatically assign Admin permissions
        super(username, password, Role.ADMIN);
    }
}