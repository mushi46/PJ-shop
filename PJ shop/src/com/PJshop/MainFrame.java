package com.PJshop;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MainFrame extends JFrame {
    private String role;

    public MainFrame(String role) {
        this.role = role;

        setTitle("Sales System - Dashboard");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10,10));

        // Welcome label
        JLabel welcomeLabel = new JLabel("Welcome, " + role, SwingConstants.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(20,0,20,0));
        add(welcomeLabel, BorderLayout.NORTH);

        // Panel for buttons
        JPanel panel = new JPanel(new GridLayout(4, 1, 15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 100, 10, 100));
        panel.setBackground(new Color(245, 245, 245));

        // Buttons with styling helper
        JButton salesBtn = createButton("Sales", new Color(46, 204, 113));
        JButton manageProductsBtn = createButton("Manage Products", new Color(52, 152, 219));
        JButton salesReportBtn = createButton("Sales Report", new Color(26, 188, 156));
        JButton logoutBtn = createButton("Logout", new Color(231, 76, 60));

        // Action listeners
        salesBtn.addActionListener(e -> JOptionPane.showMessageDialog(this, "Open Sales Window"));
        manageProductsBtn.addActionListener(e -> JOptionPane.showMessageDialog(this, "Open Manage Products Window"));
        salesReportBtn.addActionListener(e -> JOptionPane.showMessageDialog(this, "Open Sales Report Window"));
        logoutBtn.addActionListener(e -> {
            dispose();
            JOptionPane.showMessageDialog(null, "Logged out");
            // Here you can open your login window if exists
        });

        // Add buttons based on role
        if (role.equalsIgnoreCase("Boss")) {
            panel.add(salesBtn);
            panel.add(manageProductsBtn);
            panel.add(salesReportBtn);
            panel.add(logoutBtn);
        } else if (role.equalsIgnoreCase("Cashier")) {
            panel.add(salesBtn);
            panel.add(manageProductsBtn);
            panel.add(logoutBtn);
        } else {
            JOptionPane.showMessageDialog(this, "Unknown role!");
        }

        add(panel, BorderLayout.CENTER);
    }

    private JButton createButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bgColor);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(200, 50));

        // Hover effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgColor);
            }
        });

        return btn;
    }

    // Test standalone
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainFrame("Boss").setVisible(true);   // test Boss
            // new MainFrame("Cashier").setVisible(true); // test Cashier
        });
    }
}

