package com.restaurant.backend.service;

import com.restaurant.backend.data.MockDatabase;
import com.restaurant.backend.model.User;

import java.util.Arrays;

public class AuthService {

    private final MockDatabase db;
    private User currentUser;

    public AuthService(MockDatabase db) {
        this.db = db;
    }

    public User login(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new ValidationException("Enter both your username and password.");
        }
        for (User user : db.getUsers()) {
            if (user.getUsername().equalsIgnoreCase(username.trim()) && user.checkPassword(password)) {
                currentUser = user;
                return user;
            }
        }
        throw new ValidationException("That username and password don't match a staff account.");
    }

    public User login(String username, char[] password) {
        try {
            return login(username, password == null ? null : new String(password));
        } finally {
            if (password != null) {
                Arrays.fill(password, '\0');
            }
        }
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }
}
