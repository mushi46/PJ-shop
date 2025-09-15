package com.PJshop;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ProductGUI extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private JTextField nameField, priceField, stockField;
    private JButton addButton, updateButton, deleteButton;

    public ProductGUI() {
        setTitle("Manage Products");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setLayout(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        // Labels & Fields
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setBounds(20, 20, 80, 25);
        add(nameLabel);

        nameField = new JTextField();
        nameField.setBounds(100, 20, 150, 25);
        add(nameField);

        JLabel priceLabel = new JLabel("cost_Price:");
        priceLabel.setBounds(270, 20, 50, 25);
        add(priceLabel);

        priceField = new JTextField();
        priceField.setBounds(320, 20, 80, 25);
        add(priceField);

        JLabel stockLabel = new JLabel("Stock:");
        stockLabel.setBounds(420, 20, 50, 25);
        add(stockLabel);

        stockField = new JTextField();
        stockField.setBounds(470, 20, 80, 25);
        add(stockField);

        // Buttons
        addButton = new JButton("Add");
        addButton.setBounds(100, 60, 80, 30);
        add(addButton);

        updateButton = new JButton("Update");
        updateButton.setBounds(200, 60, 100, 30);
        add(updateButton);

        deleteButton = new JButton("Delete");
        deleteButton.setBounds(320, 60, 100, 30);
        add(deleteButton);

        // Table
        model = new DefaultTableModel(new String[]{"ID", "Name", "cost_Price", "Stock"}, 0);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(20, 100, 540, 240);
        add(scrollPane);

        // Load products
        loadProducts();

        // Button actions
        addButton.addActionListener(e -> addProduct());
        updateButton.addActionListener(e -> updateProduct());
        deleteButton.addActionListener(e -> deleteProduct());

        setVisible(true);
    }

    private void loadProducts() {
        model.setRowCount(0);
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return;
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM products");
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("cost_price"),
                        rs.getInt("stock")
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    private void addProduct() {
        String name = nameField.getText();
        double cost_price;
        int stock;

        try {
            cost_price = Double.parseDouble(priceField.getText());
            stock = Integer.parseInt(stockField.getText());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid number for price and stock!");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO products (`name`, `cost_price`, `stock`) VALUES (?, ?, ?)";
            PreparedStatement pst = conn.prepareStatement(sql);
            pst.setString(1, name);
            pst.setDouble(2, cost_price);
            pst.setInt(3, stock);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Product added successfully!");
            loadProducts();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    private void updateProduct() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a product to update!");
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 0);
        String name = nameField.getText();
        double cost_price = 0;
        int stock;

        try {
            cost_price = Double.parseDouble(String.valueOf(cost_price));
            stock = Integer.parseInt(stockField.getText());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid number for price and stock!");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "UPDATE products SET name=?, cost_price=?, stock=? WHERE id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setDouble(2, cost_price);
            stmt.setInt(3, stock);
            stmt.setInt(4, id);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Product updated successfully!");
            loadProducts();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    private void deleteProduct() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a product to delete!");
            return;
        }

        int id = (int) model.getValueAt(selectedRow, 0);

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this product?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection conn = DBConnection.getConnection()) {
            // Check foreign key constraint
            String checkSQL = "SELECT * FROM sales WHERE product_id=?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSQL);
            checkStmt.setInt(1, id);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Cannot delete product, it is linked to a sale!");
                return;
            }

            String sql = "DELETE FROM products WHERE id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "Product deleted successfully!");
            loadProducts();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ProductGUI().setVisible(true));
    }
}
