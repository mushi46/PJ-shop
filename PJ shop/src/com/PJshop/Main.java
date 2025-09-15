package com.PJshop;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Main extends JFrame {
    private String role;

    public Main(String role) {
        this.role = role;

        setTitle("PJ Shop - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);


        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(0, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        // Buttons
        JButton manageProductsBtn = new JButton("Manage Products");
        JButton salesBtn = new JButton("Sales");
        JButton salesReportBtn = new JButton("Sales Report");
        JButton logoutBtn = new JButton("Logout");

        // Actions
        manageProductsBtn.addActionListener(e -> {
            new ProductGUI();
        });

        salesBtn.addActionListener(e -> {
            new SalesGUI();
        });

        salesReportBtn.addActionListener(e -> {
            new SalesReportGUI();
        });

        logoutBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Logged out successfully!");
            dispose();
            new Login();
        });


        if (role.equalsIgnoreCase("boss")) {

            System.out.println("PASED BOSS");
            panel.add(manageProductsBtn);
            panel.add(salesBtn);
            panel.add(salesReportBtn);
            panel.add(logoutBtn);
        } else if (role.equalsIgnoreCase("cashier")) {
            System.out.println("PASED CASHIER");
            panel.add(manageProductsBtn);
            panel.add(salesBtn);
            panel.add(logoutBtn);
        }

        add(panel);
        setVisible(true);
        this.repaint();
    }


    public static void main(String[] args) {

        new Main("boss");
    }

    private record Login() {
    }
}
