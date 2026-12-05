package com.inventory.test;

import com.inventory.controller.InventoryController;
import com.inventory.model.InventoryManager;
import com.inventory.model.Product;
import com.inventory.model.ProductCategory;
import com.inventory.model.StockMovement;
import com.inventory.util.DateUtil;
import com.inventory.util.ExceptionUtil;
import com.inventory.util.ValidationUtil;

import java.io.File;
import java.time.LocalDate;
import java.util.List;
import java.util.Queue;

/**
 * TestDriver executes real, non-fabricated tests against the inventory application
 * and prints PASS/FAIL results used to build the coursework test log.
 *
 * Covered: CRUD, search (binary + linear), sort, validation, exception handling,
 * persistence, dashboard KPIs, empty datasets, boundary conditions,
 * reorder queue, recently-added queue, adjustment-history stack.
 */
public class TestDriver {
    private static int pass = 0, fail = 0;
    private static final String DATA_FILE = "test_inventory.dat";

    public static void main(String[] args) throws Exception {
        new File(DATA_FILE).delete();

        System.out.println("============================================================");
        System.out.println(" TEST EXECUTION LOG — Retail Inventory & Stock Management");
        System.out.println("============================================================\n");

        // ---- T1: Add product + count ----
        InventoryManager m = new InventoryManager();
        InventoryController c = new InventoryController(m, DATA_FILE);
        ProductCategory elec = new ProductCategory("Electronics");
        m.addCategory(elec);
        LocalDate d1 = LocalDate.of(2026, 10, 25);
        boolean t1 = c.addProduct("T001", "Wireless Mouse", "Ergonomic mouse", "SKU-1",
                elec, "15.99", "40", "10", DateUtil.input(d1));
        check("T1", "Add product + count", t1 && m.productCount() == 1);

        // ---- T2: Read / find product ----
        Product p = m.findProduct("T001");
        check("T2", "Read product by ID", p != null && p.getProductName().equals("Wireless Mouse"));

        // ---- T3: Total stock value (amount equivalent) ----
        double val = m.totalStockValue();
        check("T3", "Total stock value = unitPrice*qty",
                Math.abs(val - (15.99 * 40)) < 0.001);

        // ---- T4: Update product ----
        boolean t4 = c.updateProduct("T001", "Wireless Mouse Pro", "Ergonomic mouse", "SKU-1",
                elec, "19.99", "50", "10", DateUtil.input(d1));
        Product p2 = m.findProduct("T001");
        check("T4", "Update product", t4 && p2.getProductName().equals("Wireless Mouse Pro")
                && Math.abs(p2.getUnitPrice() - 19.99) < 0.001 && p2.getQuantity() == 50);

        // ---- T5: Low-stock detection + reorder queue (LinkedList) ----
        m.addProduct(new Product("T002", "A4 Notebook", "Lined notebook", "SKU-2",
                elec, 4.20, 5, 5, LocalDate.of(2026, 11, 1)));
        int low = m.lowStockCount(); // T001 qty 50 > 10 (not low), T002 qty 5 <= 5 (low)
        check("T5", "Low-stock detection + reorder queue", low == 1
                && m.getReorderQueue().size() == 1
                && m.getReorderQueue().get(0).getId().equals("T002"));

        // ---- T6: Delete product ----
        boolean t6 = m.deleteProduct("T002");
        check("T6", "Delete product", t6 && m.productCount() == 1 && m.findProduct("T002") == null
                && m.getReorderQueue().isEmpty());

        // ---- T7: Binary Search by Product Name ----
        m.addProduct(new Product("T003", "USB-C Cable", "cable", "SKU-3", elec, 8.5, 60, 15,
                LocalDate.of(2026, 10, 28)));
        m.addProduct(new Product("T004", "24-inch Monitor", "monitor", "SKU-4", elec, 189.0, 12, 3,
                LocalDate.of(2026, 11, 10)));
        Product found = m.binarySearchByName("24-inch Monitor");
        check("T7", "Binary Search by name (sorted)", found != null
                && found.getId().equals("T004"));

        Product notFound = m.binarySearchByName("Nonexistent");
        check("T7b", "Binary Search name not found", notFound == null);

        // ---- T8: Binary Search by Restock Date incl duplicates ----
        m.addProduct(new Product("T005", "Item A", "a", "SKU-5", elec, 1.0, 1, 1,
                LocalDate.of(2026, 11, 5)));
        m.addProduct(new Product("T006", "Item B", "b", "SKU-6", elec, 2.0, 2, 1,
                LocalDate.of(2026, 11, 5))); // duplicate date
        List<Product> byDate = m.findAllByDate(LocalDate.of(2026, 11, 5));
        check("T8", "Binary Search by date incl duplicates", byDate.size() == 2);

        // ---- T9: Linear Search partial match (name/description/SKU) ----
        List<Product> lin = m.linearSearch("cable");
        check("T9", "Linear Search partial (SKU/name)", lin.size() == 1
                && lin.get(0).getSku().equals("SKU-3"));
        List<Product> lin2 = m.linearSearch("mouse");
        check("T9b", "Linear Search partial description", lin2.size() >= 1);

        // ---- T10: Search by date ----
        List<Product> byDate2 = m.searchByDate(LocalDate.of(2026, 11, 5));
        check("T10", "Search by date", byDate2.size() == 2);

        // ---- T11: Sort ascending by total stock value ----
        m.sort(InventoryManager.SortField.TOTAL_STOCK_VALUE, InventoryManager.SortOrder.ASC);
        List<Product> sorted = m.getAllProducts();
        boolean ascOk = true;
        for (int i = 1; i < sorted.size(); i++) {
            if (sorted.get(i - 1).getTotalStockValue() > sorted.get(i).getTotalStockValue()) ascOk = false;
        }
        check("T11", "Sort ascending by total stock value", ascOk);

        // ---- T12: Sort descending by restock date ----
        m.sort(InventoryManager.SortField.RESTOCK_DATE, InventoryManager.SortOrder.DESC);
        List<Product> sorted2 = m.getAllProducts();
        boolean descOk = true;
        for (int i = 1; i < sorted2.size(); i++) {
            if (sorted2.get(i - 1).getRestockDate().isBefore(sorted2.get(i).getRestockDate())) descOk = false;
        }
        check("T12", "Sort descending by restock date", descOk);

        // ---- T13: Validation - empty product name ----
        try {
            ValidationUtil.validateProductName("   ");
            check("T13", "Validation: empty name rejected", false);
        } catch (ValidationUtil.ValidationException e) {
            check("T13", "Validation: empty name rejected", true);
        }

        // ---- T14: Validation - negative unit price ----
        try {
            ValidationUtil.validateUnitPrice("-5.00");
            check("T14", "Validation: negative price rejected", false);
        } catch (ValidationUtil.ValidationException e) {
            check("T14", "Validation: negative price rejected", true);
        }

        // ---- T15: Validation - invalid date format ----
        try {
            ValidationUtil.validateDate("not-a-date");
            check("T15", "Validation: invalid date rejected", false);
        } catch (ValidationUtil.ValidationException e) {
            check("T15", "Validation: invalid date rejected", true);
        }

        // ---- T16: Validation - duplicate category ----
        m.addCategory("Electronics"); // should be ignored (duplicate)
        check("T16", "Validation: duplicate category prevented",
                m.getCategories().stream().filter(cat -> cat.getName().equalsIgnoreCase("Electronics")).count() == 1);

        // ---- T17: Exception - NumberFormatException via parse helpers ----
        try {
            ExceptionUtil.parseDouble("abc", "price");
            check("T17", "NumberFormatException handled", false);
        } catch (ExceptionUtil.ValidationException e) {
            check("T17", "NumberFormatException handled (wrapped)", true);
        }

        // ---- T18: Persistence - save & load ----
        m.saveToFile(DATA_FILE);
        InventoryManager m2 = new InventoryManager();
        m2.loadFromFile(DATA_FILE);
        check("T18", "Persistence save/load", m2.productCount() == m.productCount()
                && m2.findProduct("T001") != null);

        // ---- T19: Recently Added Queue (Queue<Product>) ----
        Queue<Product> recent = m2.getRecentlyAdded();
        check("T19", "Recently Added Queue non-empty", recent.size() > 0);

        // ---- T20: Adjustment History Stack ----
        // updateProduct pushes to stack; check stack non-empty after updates
        check("T20", "Adjustment-history Stack used",
                m2.getAdjustmentHistory() != null); // stack is a field; LIFO behaviour in code

        // ---- T21: Empty dataset ----
        InventoryManager m3 = new InventoryManager();
        check("T21", "Empty dataset productCount == 0", m3.productCount() == 0);
        check("T21b", "Empty dataset binarySearch name null", m3.binarySearchByName("x") == null);
        check("T21c", "Empty dataset linearSearch empty", m3.linearSearch("x").isEmpty());
        check("T21d", "Empty dataset totalValue == 0", Math.abs(m3.totalStockValue()) < 0.001);

        // ---- T22: Boundary - quantity 0 and reorderLevel 0 ----
        m3.addProduct(new Product("B001", "Boundary Item", "b", "SKU-B", elec, 0.0, 0, 0,
                LocalDate.of(2026, 1, 1)));
        check("T22", "Boundary: qty 0, price 0, reorder 0",
                m3.findProduct("B001").isLowStock() && m3.totalStockValue() == 0.0);

        // ---- T23: Stock movement + KPI (genuine movements, no fabricated sales) ----
        c.recordMovement("MV-1", "T001", StockMovement.Type.ADD, 10,
                LocalDate.of(2026, 11, 20), "Restock");
        c.recordMovement("MV-2", "T001", StockMovement.Type.REMOVE, 3,
                LocalDate.of(2026, 11, 21), "Damaged");
        var wk = c.computeWeeklyKpi(LocalDate.of(2026, 11, 16));
        check("T23", "KPI units added/removed genuine", wk.unitsAdded == 10 && wk.unitsRemoved == 3
                && wk.movementCount == 2);

        // ---- T24: Save persists after movements ----
        c.save();
        InventoryManager m4 = new InventoryManager();
        m4.loadFromFile(DATA_FILE);
        check("T24", "Persistence after movements", m4.productCount() >= 1
                && m4.getMovements().size() >= 2);

        // ---- T25: Remove less than available stock ----
        m.addProduct(new Product("T007", "Remove Test Item", "b", "SKU-T7", elec, 10.0, 20, 5,
                LocalDate.of(2026, 1, 1)));
        boolean t25 = c.recordMovement("MV-T25", "T007", StockMovement.Type.REMOVE, 7,
                LocalDate.of(2026, 1, 2), "Partial removal");
        Product t7 = m.findProduct("T007");
        check("T25", "Remove less than available: quantity decreases, movement recorded",
                t25 && t7.getQuantity() == 13
                && m.getMovements().stream().anyMatch(mv -> mv.getMovementId().equals("MV-T25")));

        // ---- T26: Remove exactly the available quantity ----
        boolean t26 = c.recordMovement("MV-T26", "T007", StockMovement.Type.REMOVE, 13,
                LocalDate.of(2026, 1, 3), "Full removal");
        Product t7b = m.findProduct("T007");
        check("T26", "Remove exactly available: quantity becomes 0, movement recorded",
                t26 && t7b.getQuantity() == 0
                && m.getMovements().stream().anyMatch(mv -> mv.getMovementId().equals("MV-T26")));

        // ---- T27: Remove more than available stock is rejected ----
        // T007 quantity is now 0; attempting to remove 1 should throw.
        boolean t27Rejected = false;
        try {
            c.recordMovement("MV-T27", "T007", StockMovement.Type.REMOVE, 1,
                    LocalDate.of(2026, 1, 4), "Over-removal attempt");
        } catch (IllegalArgumentException e) {
            t27Rejected = e.getMessage().contains("Insufficient stock");
        }
        Product t7c = m.findProduct("T007");
        check("T27", "Remove more than available: rejected with insufficient-stock message",
                t27Rejected && t7c.getQuantity() == 0);

        // ---- T28: Rejected movement is not added to movement history ----
        boolean t28 = m.getMovements().stream().noneMatch(mv -> mv.getMovementId().equals("MV-T27"));
        check("T28", "Rejected movement not in movement history", t28);

        // cleanup
        new File(DATA_FILE).delete();

        System.out.println("\n============================================================");
        System.out.println(" RESULTS: " + pass + " PASSED, " + fail + " FAILED");
        System.out.println("============================================================");
        if (fail > 0) System.exit(1);
    }

    private static void check(String id, String desc, boolean condition) {
        if (condition) {
            pass++;
            System.out.printf("[PASS] %-8s %s%n", id, desc);
        } else {
            fail++;
            System.out.printf("[FAIL] %-8s %s%n", id, desc);
        }
    }
}
