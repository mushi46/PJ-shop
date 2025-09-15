package com.PJshop;

public class Sale {

    private String productId;
    private int quantity;
    private double price;
    private double total;

    // Constructor
    public Sale(String productId, int quantity, double price) {
        this.productId = productId;
        this.quantity = quantity;
        this.price = price;
        this.total = price * quantity;


        SalesReport.addToReport(productId, quantity, total);
    }


    public static boolean recordSale(String productId, int quantity) {
        double defaultPrice = 10.0;
        new Sale(productId, quantity, defaultPrice);
        System.out.println("Sale recorded: " + productId + " x" + quantity);
        return false;
    }

    // Getters
    public String getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public double getTotal() {
        return total;
    }
}
