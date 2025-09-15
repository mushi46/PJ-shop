package com.PJshop;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class DashboardGUI extends JFrame {

    public DashboardGUI(String username, String role) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            System.out.println("⚠ Failed to set Nimbus LookAndFeel, using default.");
        }

        // 🔹 Window setup
        setTitle("Dashboard - POS_System");
        setSize(700, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 🔹 Main Panel
        JPanel panel = new JPanel(new GridLayout(2, 2, 20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        panel.setBackground(new Color(236, 240, 241)); // Light grey

        // 🔹 Buttons
        JButton salesBtn    = new JButton("🛒 Sales");
        JButton productBtn  = new JButton("📦 Manage Products");
        JButton reportBtn   = new JButton("📊 Sales Report");
        JButton logoutBtn   = new JButton("🚪 Logout");

        // 🔹 Style buttons
        styleButton(salesBtn,    new Color(46, 204, 113));   // Green
        styleButton(productBtn,  new Color(52, 152, 219));   // Blue
        styleButton(reportBtn,   new Color(26, 188, 156));   // Teal
        styleButton(logoutBtn,   new Color(231, 76, 60));    // Red

        // 🔹 Add buttons based on role
        if (role.equalsIgnoreCase("boss")) {
            panel.add(salesBtn);
            panel.add(productBtn);
            panel.add(reportBtn);
            panel.add(logoutBtn);
        } else if (role.equalsIgnoreCase("cashier")) {
            panel.add(salesBtn);
            panel.add(productBtn);
            panel.add(logoutBtn);
        } else {
            JOptionPane.showMessageDialog(this, "Unknown role: " + role);
        }

        // 🔹 Button Actions
        salesBtn.addActionListener(e -> new SalesGUI().setVisible(true));
        productBtn.addActionListener(e -> new ProductGUI().setVisible(true));
        reportBtn.addActionListener(e -> new SalesReportGUI().setVisible(true));
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginGUI().setVisible(true);
        });

        // 🔹 Welcome Label
        JLabel welcomeLabel = new JLabel("Welcome, " + username + " (" + role + ")", JLabel.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        welcomeLabel.setOpaque(true);
        welcomeLabel.setBackground(new Color(44, 62, 80)); // Dark blue
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));

        // 🔹 Add components
        add(welcomeLabel, BorderLayout.NORTH);
        add(panel, BorderLayout.CENTER);
    }

    // 🔹 Styling method for buttons
    private void styleButton(JButton button, Color bgColor) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bgColor.darker(), 1, true),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)
        ));
        button.setPreferredSize(new Dimension(150, 50));

        // 🔹 Hover effect
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });
    }
}
