package com.PJshop;

import javax.swing.*;

public class User {
    private String username;
    private String password;
    private String role; // boss or cashier

    public User(String username, String password, String role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }
    public String getRole() {
        return role;
    }

    // Fake authentication (for demo)
    public static User authenticate(String username, String password) {
        if (username.equals("boss") && password.equals("123")) {
            return new User(username, password, "boss");
        } else if (username.equals("cashier") && password.equals("123")) {
            return new User(username, password, "cashier");
        }
        return null; // invalid credentials
    }

    public void add(JButton reportButton) {
    }
}
