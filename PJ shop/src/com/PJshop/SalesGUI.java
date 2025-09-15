package com.PJshop;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.Vector;

public class SalesGUI extends JFrame {

    private JTextField productField, quantityField, priceField, totalField;
    private JButton addButton, submitButton, deleteButton;
    private JTable salesTable;
    private DefaultTableModel tableModel;

    public SalesGUI() {
        setTitle("Sales Entry");
        setSize(700, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(new Color(236, 240, 241));

        Font labelFont = new Font("Segoe UI", Font.PLAIN, 14);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 14);

        JLabel productLabel = new JLabel("Product Name:");
        productLabel.setBounds(30, 30, 120, 25);
        productLabel.setFont(labelFont);
        add(productLabel);

        productField = new JTextField();
        productField.setBounds(150, 30, 180, 25);
        productField.setFont(fieldFont);
        add(productField);

        JLabel quantityLabel = new JLabel("Quantity:");
        quantityLabel.setBounds(30, 70, 120, 25);
        quantityLabel.setFont(labelFont);
        add(quantityLabel);

        quantityField = new JTextField();
        quantityField.setBounds(150, 70, 180, 25);
        quantityField.setFont(fieldFont);
        add(quantityField);

        JLabel priceLabel = new JLabel("Price per unit:");
        priceLabel.setBounds(30, 110, 120, 25);
        priceLabel.setFont(labelFont);
        add(priceLabel);

        priceField = new JTextField();
        priceField.setBounds(150, 110, 180, 25);
        priceField.setFont(fieldFont);
        add(priceField);

        JLabel totalLabel = new JLabel("Total:");
        totalLabel.setBounds(30, 150, 120, 25);
        totalLabel.setFont(labelFont);
        add(totalLabel);

        totalField = new JTextField();
        totalField.setBounds(150, 150, 180, 25);
        totalField.setEditable(false);
        totalField.setFont(fieldFont);
        add(totalField);

        addButton = new JButton("Add to List");
        addButton.setBounds(150, 190, 120, 30);
        styleButton(addButton, new Color(46, 204, 113));
        add(addButton);

        // Table Setup
        tableModel = new DefaultTableModel(new String[]{"Product", "Quantity", "Price", "Total"}, 0);
        salesTable = new JTable(tableModel);
        salesTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        salesTable.setRowHeight(25);
        salesTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        JScrollPane scrollPane = new JScrollPane(salesTable);
        scrollPane.setBounds(350, 30, 320, 300);
        add(scrollPane);

        // Delete Button
        deleteButton = new JButton("Delete Selected");
        deleteButton.setBounds(480, 340, 150, 30);
        styleButton(deleteButton, new Color(231, 76, 60));
        add(deleteButton);

        // Submit All Button
        submitButton = new JButton("Submit All Sales");
        submitButton.setBounds(480, 380, 150, 30);
        styleButton(submitButton, new Color(52, 152, 219));
        add(submitButton);

        // Add Sale to Table
        addButton.addActionListener(e -> addSaleToTable());

        // Delete from Table
        deleteButton.addActionListener(e -> {
            int selectedRow = salesTable.getSelectedRow();
            if (selectedRow >= 0) {
                tableModel.removeRow(selectedRow);
            }
        });

        // Submit to DB
        submitButton.addActionListener(e -> submitAllSales());

        // Update total when quantity or price changes
        KeyAdapter calcTotal = new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                try {
                    int qty = Integer.parseInt(quantityField.getText().trim());
                    double price = Double.parseDouble(priceField.getText().trim());
                    totalField.setText(String.valueOf(qty * price));
                } catch (NumberFormatException ignored) {
                    totalField.setText("");
                }
            }
        };

        quantityField.addKeyListener(calcTotal);
        priceField.addKeyListener(calcTotal);

        setVisible(true);
    }

    private void addSaleToTable() {
        String product = productField.getText().trim();
        String qtyStr = quantityField.getText().trim();
        String priceStr = priceField.getText().trim();

        if (product.isEmpty() || qtyStr.isEmpty() || priceStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields.");
            return;
        }

        try {
            int qty = Integer.parseInt(qtyStr);
            double price = Double.parseDouble(priceStr);
            double total = qty * price;

            tableModel.addRow(new Object[]{product, qty, price, total});

            productField.setText("");
            quantityField.setText("");
            priceField.setText("");
            totalField.setText("");

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid number format!");
        }
    }

    private void submitAllSales() {
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return;

            for (int i = 0; i < tableModel.getRowCount(); i++) {
                String product = tableModel.getValueAt(i, 0).toString();
                int qty = Integer.parseInt(tableModel.getValueAt(i, 1).toString());
                double total = Double.parseDouble(tableModel.getValueAt(i, 3).toString());

                // Check if product exists
                String checkSql = "SELECT id, stock FROM products WHERE name=?";
                PreparedStatement checkStmt = conn.prepareStatement(checkSql);
                checkStmt.setString(1, product);
                ResultSet rs = checkStmt.executeQuery();

                if (rs.next()) {
                    int productId = rs.getInt("id");
                    int stock = rs.getInt("stock");

                    if (stock < qty) {
                        JOptionPane.showMessageDialog(this, "Insufficient stock for product: " + product + " (Stock: " + stock + ")");
                        continue;
                    }

                    // Insert sale
                    String insertSql = "INSERT INTO sales (product_id, quantity, total, sale_date) VALUES (?, ?, ?, NOW())";
                    PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                    insertStmt.setInt(1, productId);
                    insertStmt.setInt(2, qty);
                    insertStmt.setDouble(3, total);
                    insertStmt.executeUpdate();

                    // Update stock
                    String updateStockSql = "UPDATE products SET stock = stock - ? WHERE id = ?";
                    PreparedStatement updateStmt = conn.prepareStatement(updateStockSql);
                    updateStmt.setInt(1, qty);
                    updateStmt.setInt(2, productId);
                    updateStmt.executeUpdate();
                } else {
                    JOptionPane.showMessageDialog(this, "Product not found: " + product);
                }
            }

            JOptionPane.showMessageDialog(this, "All valid sales submitted successfully!");
            tableModel.setRowCount(0);

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    private void styleButton(JButton button, Color bgColor) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SalesGUI::new);
    }
}
