package com.PJshop;

import java.util.ArrayList;
import java.util.List;

class Product {
    private static List<Product> products = new ArrayList<>();
    private static int counter = 1;

    private int id;
    private String name;
    private double price;
    private int stock;

    public Product(String name, double price, int stock) {
        this.id = counter++;
        this.name = name;
        this.price = price;
        this.stock = stock;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }

    public void setName(String name) { this.name = name; }
    public void setPrice(double price) { this.price = price; }
    public void setStock(int stock) { this.stock = stock; }

    // CRUD methods
    public static void addProduct(String name, double price, int stock) {
        products.add(new Product(name, price, stock));
    }

    public static void updateProduct(int id, String name, double price, int stock) {
        for (Product p : products) {
            if (p.id == id) {
                p.setName(name);
                p.setPrice(price);
                p.setStock(stock);
                return;
            }
        }
    }

    public static void deleteProduct(int id) {
        products.removeIf(p -> p.id == id);
    }

    public static Product getProductById(int id) {
        for (Product p : products) {
            if (p.id == id) return p;
        }
        return null;
    }

    public static List<Product> getAllProducts() {
        return products;
    }
}
