package com.PJshop;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;

public class ManageProductsGUI extends JFrame {

    private JTable productTable;
    private DefaultTableModel tableModel;
    private JTextField nameField, cost_priceField, stockField;
    private JButton addBtn, updateBtn, deleteBtn;

    public ManageProductsGUI(CallableStatement pst) {
        setTitle("Manage Products");
        setSize(700, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(null);
        getContentPane().setBackground(new Color(236, 240, 241)); // Light background

        Font labelFont = new Font("Segoe UI", Font.PLAIN, 14);
        Font fieldFont = new Font("Segoe UI", Font.PLAIN, 14);

        // 🔹 Labels and Fields
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setBounds(20, 20, 120, 25);
        nameLabel.setFont(labelFont);
        add(nameLabel);

        nameField = new JTextField();
        nameField.setBounds(80, 20, 130, 25);
        nameField.setFont(fieldFont);
        add(nameField);

        JLabel priceLabel = new JLabel("Cost Price:");
        priceLabel.setBounds(220, 20, 80, 25);
        priceLabel.setFont(labelFont);
        add(priceLabel);

        cost_priceField = new JTextField();
        cost_priceField.setBounds(300, 20, 80, 25);
        cost_priceField.setFont(fieldFont);
        add(cost_priceField);

        JLabel stockLabel = new JLabel("Stock:");
        stockLabel.setBounds(390, 20, 60, 25);
        stockLabel.setFont(labelFont);
        add(stockLabel);

        stockField = new JTextField();
        stockField.setBounds(450, 20, 80, 25);
        stockField.setFont(fieldFont);
        add(stockField);

        // 🔹 Buttons
        addBtn = new JButton("Add");
        addBtn.setBounds(550, 20, 100, 30);
        styleButton(addBtn, new Color(46, 204, 113)); // Green
        add(addBtn);

        updateBtn = new JButton("Update");
        updateBtn.setBounds(550, 60, 100, 30);
        styleButton(updateBtn, new Color(52, 152, 219)); // Blue
        add(updateBtn);

        deleteBtn = new JButton("Delete");
        deleteBtn.setBounds(550, 100, 100, 30);
        styleButton(deleteBtn, new Color(231, 76, 60)); // Red
        add(deleteBtn);

        // 🔹 Table
        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Cost Price", "Stock"}, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable = new JTable(tableModel);
        productTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        productTable.setRowHeight(25);
        productTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        JScrollPane scrollPane = new JScrollPane(productTable);
        scrollPane.setBounds(20, 150, 640, 200);
        add(scrollPane);

        // 🔹 Load data
        loadProducts();

        // 🔹 Actions
        addBtn.addActionListener(e -> addProduct(pst));
        updateBtn.addActionListener(e -> updateProduct());
        deleteBtn.addActionListener(e -> deleteProduct());

        productTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent evt) {
                int selectedRow = productTable.getSelectedRow();
                if (selectedRow >= 0) {
                    nameField.setText(tableModel.getValueAt(selectedRow, 1).toString());
                    cost_priceField.setText(tableModel.getValueAt(selectedRow, 2).toString());
                    stockField.setText(tableModel.getValueAt(selectedRow, 3).toString());
                }
            }
        });

        setVisible(true);
    }

    // 🔹 Load products from DB
    private void loadProducts() {
        tableModel.setRowCount(0);
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM products";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            while (rs.next()) {
                tableModel.addRow(new Object[]{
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

    // 🔹 Add product
    private void addProduct(CallableStatement pst) {
        String name = nameField.getText().trim();
        double price;
        int stock;

        try {
            price = Double.parseDouble(cost_priceField.getText().trim());
            stock = Integer.parseInt(stockField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid number input!");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO products (`name`, `cost_price`, `stock`) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            pst.setString(1, name);
            pst.setDouble(2, price);
            pst.setInt(3, stock);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Product added successfully!");
            loadProducts();
            nameField.setText("");
            cost_priceField.setText("");
            stockField.setText("");

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage());
        }
    }

    // 🔹 Update product
    private void updateProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a product first!");
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);
        String name = nameField.getText().trim();
        double price;
        int stock;

        try {
            price = Double.parseDouble(cost_priceField.getText().trim());
            stock = Integer.parseInt(stockField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid number input!");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "UPDATE products SET name=?, cost_price=?, stock=? WHERE id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setDouble(2, price);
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

    // 🔹 Delete product
    private void deleteProduct() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Select a product first!");
            return;
        }

        int id = (int) tableModel.getValueAt(selectedRow, 0);

        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure to delete this product?");
        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "DELETE FROM products WHERE id=?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, id);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Product deleted successfully!");
            loadProducts();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Cannot delete product linked to sales!");
        }
    }

    // 🔹 Button Styling
    private void styleButton(JButton button, Color bgColor) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(bgColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        // Hover effect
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

    // 🔹 Main
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CallableStatement pst = null;
            new ManageProductsGUI(pst).setVisible(true);
        });
    }
}
