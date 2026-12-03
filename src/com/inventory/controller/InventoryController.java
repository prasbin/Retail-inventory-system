package com.inventory.controller;

import com.inventory.model.InventoryManager;
import com.inventory.model.InventoryManager.KpiSummary;
import com.inventory.model.Product;
import com.inventory.model.ProductCategory;
import com.inventory.model.StockMovement;
import com.inventory.util.DateUtil;
import com.inventory.util.ExceptionUtil;
import com.inventory.util.PersistenceManager;
import com.inventory.util.ValidationUtil;

import java.time.LocalDate;
import java.util.List;

/**
 * InventoryController coordinates between the Model (InventoryManager) and the
 * Swing Views. It owns validation, exception handling, CRUD orchestration,
 * search and sort delegation, and dashboard KPI computation.
 */
public class InventoryController {

    private final InventoryManager manager;
    private final PersistenceManager persistence;

    public InventoryController(InventoryManager manager, String dataFile) {
        this.manager = manager;
        this.persistence = new PersistenceManager(dataFile);
    }

    public InventoryManager getManager() { return manager; }

    /* ---------------- Initialization ---------------- */

    public void initialize() {
        try {
            persistence.load(manager);
        } catch (PersistenceManager.PersistenceException e) {
            // First run or corrupt file: fall back to sample data rather than crash.
            manager.loadSampleData();
        }
        if (manager.productCount() == 0) {
            manager.loadSampleData();
        }
    }

    public void save() throws PersistenceManager.PersistenceException {
        persistence.save(manager);
    }

    /* ---------------- Category CRUD ---------------- */

    public boolean addCategory(String name) {
        try {
            ValidationUtil.validateCategory(name, manager);
            return manager.addCategory(name);
        } catch (ValidationUtil.ValidationException e) {
            return false; // caller shows message
        }
    }

    public boolean removeCategory(String name) {
        for (ProductCategory c : manager.getCategories()) {
            if (c.getName().equalsIgnoreCase(name)) {
                return manager.removeCategory(c);
            }
        }
        return false;
    }

    public List<ProductCategory> getCategories() {
        return manager.getCategories();
    }

    /* ---------------- Product CRUD ---------------- */

    public boolean addProduct(String id, String productName, String description, String sku,
                              ProductCategory category, String unitPriceStr,
                              String quantityStr, String reorderLevelStr,
                              String dateStr) throws ValidationUtil.ValidationException {
        ValidationUtil.validateProductName(productName);
        ValidationUtil.validateSku(sku);
        ValidationUtil.validateUnitPrice(unitPriceStr);
        ValidationUtil.validateQuantity(quantityStr);
        ValidationUtil.validateReorderLevel(reorderLevelStr);
        LocalDate date = ValidationUtil.validateDate(dateStr);
        ValidationUtil.validateUniqueId(id, manager);

        double unitPrice = Double.parseDouble(unitPriceStr.trim());
        int quantity = Integer.parseInt(quantityStr.trim());
        int reorderLevel = Integer.parseInt(reorderLevelStr.trim());

        // Create product with quantity 0; the initial stock is applied through
        // recordMovement(ADD) so stock is counted exactly once (no double counting).
        Product p = new Product(id, productName.trim(), description.trim(), sku.trim(),
                category, unitPrice, 0, reorderLevel, date);
        boolean ok = manager.addProduct(p);
        if (ok) {
            recordMovement("MV-" + id, id, StockMovement.Type.ADD, quantity, date, "Initial stock added");
        }
        return ok;
    }

    public boolean updateProduct(String id, String productName, String description, String sku,
                                 ProductCategory category, String unitPriceStr,
                                 String quantityStr, String reorderLevelStr,
                                 String dateStr) throws ValidationUtil.ValidationException {
        ValidationUtil.validateProductName(productName);
        ValidationUtil.validateSku(sku);
        ValidationUtil.validateUnitPrice(unitPriceStr);
        ValidationUtil.validateQuantity(quantityStr);
        ValidationUtil.validateReorderLevel(reorderLevelStr);
        LocalDate date = ValidationUtil.validateDate(dateStr);

        Product existing = manager.findProduct(id);
        if (existing == null) throw new ValidationUtil.ValidationException("Product not found: " + id);

        double unitPrice = Double.parseDouble(unitPriceStr.trim());
        int quantity = Integer.parseInt(quantityStr.trim());
        int reorderLevel = Integer.parseInt(reorderLevelStr.trim());

        Product updated = new Product(id, productName.trim(), description.trim(), sku.trim(),
                category, unitPrice, quantity, reorderLevel, date);
        return manager.updateProduct(updated);
    }

    public boolean deleteProduct(String id) {
        return manager.deleteProduct(id);
    }

    public Product findProduct(String id) {
        return manager.findProduct(id);
    }

    public List<Product> getAllProducts() {
        return manager.getAllProducts();
    }

    public int productCount() { return manager.productCount(); }
    public double totalStockValue() { return manager.totalStockValue(); }
    public int lowStockCount() { return manager.lowStockCount(); }

    /* ---------------- Stock movement + reorder queue ---------------- */

    public boolean recordMovement(String movementId, String productId,
                                  StockMovement.Type type, int quantity,
                                  LocalDate date, String reason) {
        return manager.recordMovement(movementId, productId, type, quantity, date, reason);
    }

    public List<Product> getReorderQueue() {
        return manager.getReorderQueue();
    }

    public List<StockMovement> getMovements() {
        return manager.getMovements();
    }

    /* ---------------- Recently Added carousel (Queue) ---------------- */

    public java.util.Queue<Product> getRecentlyAdded() {
        return manager.getRecentlyAdded();
    }

    /* ---------------- Search ---------------- */

    /**
     * Binary Search by Product Name. Data sorted by name internally before search.
     */
    public Product binarySearchByName(String productName) {
        return manager.binarySearchByName(productName);
    }

    /**
     * Binary Search by Restock Date. Handles duplicate dates via findAllByDate.
     */
    public java.util.List<Product> binarySearchByDate(LocalDate date) {
        return manager.findAllByDate(date);
    }

    /**
     * Linear Search partial match across product name, description, SKU.
     */
    public java.util.List<Product> linearSearch(String query) {
        return manager.linearSearch(query);
    }

    public java.util.List<Product> searchByDate(LocalDate date) {
        return manager.searchByDate(date);
    }

    /* ---------------- Sort ---------------- */

    public void sort(InventoryManager.SortField field, InventoryManager.SortOrder order) {
        manager.sort(field, order);
    }

    public java.util.List<Product> getSortedCopy(InventoryManager.SortField field,
                                                 InventoryManager.SortOrder order) {
        return manager.getSortedCopy(field, order);
    }

    /* ---------------- Dashboard KPIs (genuine movement data) ---------------- */

    public KpiSummary computeWeeklyKpi(LocalDate weekStart) {
        return manager.computeWeeklyKpi(weekStart);
    }

    public KpiSummary computeMonthlyKpi(int year, int month) {
        return manager.computeMonthlyKpi(year, month);
    }

    /* ---------------- Exception wrapper helpers ---------------- */

    public static class ControllerException extends Exception {
        public ControllerException(String message) { super(message); }
    }
}
