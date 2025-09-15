package com.PJshop;

import java.util.ArrayList;
import java.util.List;

public class SalesReport {
    private static List<Sale> reportList = new ArrayList<>();
    private static Sale Sale;


    public static void addToReport(String productId, int quantity, double total) {
        String reportEntry = "Product ID: " + productId +
                ", Quantity: " + quantity +
                ", Total: " + total;
        reportList.add(Sale);
    }

    public static List<Sale> getAllSalesReport() {
        return reportList;
    }

    public record ReportItem() {
    }
}
