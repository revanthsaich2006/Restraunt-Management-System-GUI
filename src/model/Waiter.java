package model;

import enums.Role;

public class Waiter extends User {
    public Waiter(String username, String password) {
        super(username, password, Role.WAITER);
    }
}
