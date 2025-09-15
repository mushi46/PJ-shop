package com.PJshop;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class SalesReportGUI extends JFrame {
    private JTable reportTable;
    private JComboBox<String> filterBox;
    private JLabel totalSalesLabel, totalProfitLabel;

    public SalesReportGUI() {
        setTitle("Sales Report");
        setSize(750, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(new Color(236, 240, 241));
        setLayout(new BorderLayout(10, 10));

        Font labelFont = new Font("Segoe UI", Font.PLAIN, 14);

        // 🔹 Top Panel (Filter)
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(new Color(236, 240, 241));

        JLabel filterLabel = new JLabel("Filter: ");
        filterLabel.setFont(labelFont);
        topPanel.add(filterLabel);

        filterBox = new JComboBox<>(new String[]{"Daily", "Weekly", "Monthly"});
        filterBox.setFont(labelFont);
        filterBox.setBackground(Color.WHITE);
        filterBox.setFocusable(false);
        topPanel.add(filterBox);

        JButton loadBtn = new JButton("Load Report");
        styleButton(loadBtn, new Color(52, 152, 219));
        topPanel.add(loadBtn);

        // 🔹 Table
        reportTable = new JTable(new DefaultTableModel(
                new String[]{"ID", "Product", "Quantity", "Total", "Date", "Profit"}, 0
        ));
        reportTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        reportTable.setRowHeight(25);
        reportTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        JScrollPane scrollPane = new JScrollPane(reportTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 🔹 Bottom panel (Totals)
        totalSalesLabel = new JLabel("Total Sales: 0.0");
        totalSalesLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));

        totalProfitLabel = new JLabel("Profit: 0.0");
        totalProfitLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));

        JPanel bottomPanel = new JPanel(new GridLayout(1, 2));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        bottomPanel.setBackground(new Color(236, 240, 241));
        bottomPanel.add(totalSalesLabel);
        bottomPanel.add(totalProfitLabel);

        // 🔹 Add components
        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // 🔹 Action
        loadBtn.addActionListener(e -> loadReport());

        setVisible(true);
    }

    private void loadReport() {
        String filter = filterBox.getSelectedItem().toString();
        String query = "SELECT s.id, p.name AS product_name, s.quantity, s.total, s.sale_date, p.cost_price " +
                "FROM sales s JOIN products p ON s.product_id = p.id ";

        if (filter.equals("Daily")) {
            query += "WHERE DATE(s.sale_date) = CURDATE()";
        } else if (filter.equals("Weekly")) {
            query += "WHERE YEARWEEK(s.sale_date, 1) = YEARWEEK(CURDATE(), 1)";
        } else if (filter.equals("Monthly")) {
            query += "WHERE MONTH(s.sale_date) = MONTH(CURDATE()) AND YEAR(s.sale_date) = YEAR(CURDATE())";
        }

        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/pos_system", "root", "");
             PreparedStatement pst = con.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {

            DefaultTableModel model = (DefaultTableModel) reportTable.getModel();
            model.setRowCount(0);

            double totalSales = 0;
            double totalProfit = 0;

            while (rs.next()) {
                int id = rs.getInt("id");
                String product = rs.getString("product_name");
                int qty = rs.getInt("quantity");
                double total = rs.getDouble("total");
                Date date = rs.getDate("sale_date");
                double costPrice = rs.getDouble("cost_price");

                double profit = total - (costPrice * qty);

                model.addRow(new Object[]{id, product, qty, total, date, profit});

                totalSales += total;
                totalProfit += profit;
            }

            totalSalesLabel.setText("Total Sales: " + totalSales);
            totalProfitLabel.setText("Profit: " + totalProfit);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading report: " + ex.getMessage());
            ex.printStackTrace();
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

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SalesReportGUI::new);
    }
}
