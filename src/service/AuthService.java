package service;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;

import enums.Role;
import model.Admin;
import model.User;
import model.Waiter;
import util.PathsUtil;

public class AuthService {
    private List<User> users = new ArrayList<>();

    public AuthService() {
        loadUsers();
    }

    // Reads the user database file and converts each line into the correct User type
    private void loadUsers() {
        users.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(PathsUtil.USERS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 3) continue;
                
                String username = parts[0];
                String password = parts[1];
                Role role = Role.valueOf(parts[2].trim());

                // Create the specific subclass based on the role assigned in the file
                if (role == Role.ADMIN) {
                    users.add(new Admin(username, password));
                } else if (role == Role.WAITER) {
                    users.add(new Waiter(username, password));
                }
            }
        } catch (Exception e) {
            System.err.println("Error loading users: " + e.getMessage());
        }
    }

    // Searches the loaded list for a match; returns the User object if found, or null if denied
    public User login(String username, String password) {
        for (User u : users) {
            if (u.getUsername().equals(username) && u.checkPassword(password)) {
                return u;
            }
        }
        return null;
    }
}