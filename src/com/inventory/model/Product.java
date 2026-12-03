package com.inventory.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Product is the domain entity equivalent to the coursework's Expense class.
 *
 * Mapping (coursework --> this project):
 *   Expense.title       --> Product.productName
 *   Expense.amount      --> Product.totalStockValue (unitPrice * quantity)
 *   Expense.date        --> Product.restockDate
 *   Expense.category    --> Product.category (ProductCategory)
 *   Expense.description --> Product.description
 *
 * OOP principles: encapsulation (private fields + getters/setters),
 * immutability of id, computed derived field totalStockValue.
 */
public class Product implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;                 // immutable unique identifier
    private String productName;              // coursework: title
    private String description;
    private String sku;                      // stock keeping unit
    private ProductCategory category;        // coursework: category
    private double unitPrice;                // must be non-negative
    private int quantity;                    // must be non-negative
    private int reorderLevel;                // low-stock threshold
    private LocalDate restockDate;           // coursework: date
    private double totalStockValue;          // computed = unitPrice * quantity

    public Product(String id, String productName, String description, String sku,
                   ProductCategory category, double unitPrice, int quantity,
                   int reorderLevel, LocalDate restockDate) {
        this.id = id;
        this.productName = productName;
        this.description = description;
        this.sku = sku;
        this.category = category;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.reorderLevel = reorderLevel;
        this.restockDate = restockDate;
        recomputeTotalStockValue();
    }

    public String getId() { return id; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public ProductCategory getCategory() { return category; }
    public void setCategory(ProductCategory category) { this.category = category; }
    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; recomputeTotalStockValue(); }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; recomputeTotalStockValue(); }
    public int getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }
    public LocalDate getRestockDate() { return restockDate; }
    public void setRestockDate(LocalDate restockDate) { this.restockDate = restockDate; }
    public double getTotalStockValue() { return totalStockValue; }

    /** Recompute the derived total stock value (amount equivalent). */
    private void recomputeTotalStockValue() {
        this.totalStockValue = unitPrice * quantity;
    }

    /** Low-stock detection: quantity at or below reorder level. */
    public boolean isLowStock() {
        return quantity <= reorderLevel;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return Objects.equals(id, product.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return productName + " [" + sku + "] - " + category.getName() +
               " - Qty: " + quantity + " - Value: $" + String.format("%.2f", totalStockValue);
    }

    public String toCsvLine() {
        return String.join("|", id, productName, description, sku,
                category.getName(), String.valueOf(unitPrice), String.valueOf(quantity),
                String.valueOf(reorderLevel), restockDate.toString());
    }

    public static Product fromCsvLine(String line) {
        String[] p = line.split("\\|", -1);
        if (p.length < 9) return null;
        ProductCategory cat = new ProductCategory(p[4]);
        return new Product(
                p[0], p[1], p[2], p[3], cat,
                Double.parseDouble(p[5]), Integer.parseInt(p[6]),
                Integer.parseInt(p[7]), LocalDate.parse(p[8])
        );
    }
}
