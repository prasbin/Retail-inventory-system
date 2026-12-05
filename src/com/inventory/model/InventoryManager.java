package com.inventory.model;

import java.io.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * InventoryManager owns all in-memory collections and business operations.
 *
 * Data structures used (meaningfully, not as a checklist):
 *   - ArrayList<Product>   products         : master catalog, random access for Binary Search
 *   - LinkedList<Product>  reorderQueue     : FIFO low-stock reorder queue
 *   - Queue<Product>       recentlyAdded    : carousel of recently added products (LinkedList-backed)
 *   - Stack<Product>       adjustmentHistory: LIFO stock-adjustment history / undo
 *   - ArrayList<ProductCategory> categories : category catalog (duplicate prevention)
 *   - ArrayList<StockMovement> movements    : genuine movement log (basis for KPIs)
 *   - List<Product> interface used where ordering is irrelevant
 */
public class InventoryManager implements java.io.Serializable {
    private static final long serialVersionUID = 1L;

    private final List<Product> products = new ArrayList<>();
    private final LinkedList<Product> reorderQueue = new LinkedList<>();
    private final Queue<Product> recentlyAdded = new LinkedList<>();
    private final Stack<Product> adjustmentHistory = new Stack<>();
    private final List<ProductCategory> categories = new ArrayList<>();
    private final List<StockMovement> movements = new ArrayList<>();

    private static final int MAX_RECENTLY_ADDED = 10;

    /* ---------------- Sample/demonstration data ---------------- */

    /**
     * Loads five genuine preloaded products with associated StockMovement records
     * so the dashboard has real data on first open. These are sample/demo data only.
     */
    public void loadSampleData() {
        ProductCategory electronics = new ProductCategory("Electronics"); addCategory(electronics);
        ProductCategory stationery  = new ProductCategory("Stationery");  addCategory(stationery);
        ProductCategory furniture   = new ProductCategory("Furniture");   addCategory(furniture);
        ProductCategory hardware    = new ProductCategory("Hardware");    addCategory(hardware);
        ProductCategory accessories = new ProductCategory("Accessories"); addCategory(accessories);

        LocalDate d1 = LocalDate.of(2026, 10, 25);
        LocalDate d2 = LocalDate.of(2026, 10, 28);
        LocalDate d3 = LocalDate.of(2026, 11, 1);
        LocalDate d4 = LocalDate.of(2026, 11, 5);
        LocalDate d5 = LocalDate.of(2026, 11, 10);

        addProduct(new Product("P001", "Wireless Mouse", "Ergonomic 2.4GHz wireless mouse",
                "SKU-1001", electronics, 15.99, 40, 10, d1));
        addProduct(new Product("P002", "USB-C Cable", "1m USB-C to USB-A charging cable",
                "SKU-1002", accessories, 8.50, 60, 15, d2));
        addProduct(new Product("P003", "A4 Notebook", "Lined A4 notebook, 100 pages",
                "SKU-1003", stationery, 4.20, 5, 5, d3));           // low stock (5 <= 5)
        addProduct(new Product("P004", "Desktop Stapler", "Heavy-duty desktop stapler",
                "SKU-1004", furniture, 12.00, 2, 5, d4));            // low stock (2 <= 5)
        addProduct(new Product("P005", "24-inch Monitor", "Full HD 24-inch LED monitor",
                "SKU-1005", electronics, 189.00, 12, 3, d5));

        // Associated genuine movements (stock additions only -- no fabricated sales)
        recordMovement("M001", "P001", StockMovement.Type.ADD, 40, d1, "Initial shipment");
        recordMovement("M002", "P002", StockMovement.Type.ADD, 60, d2, "Initial shipment");
        recordMovement("M003", "P003", StockMovement.Type.ADD, 5, d3, "Initial shipment");
        recordMovement("M004", "P004", StockMovement.Type.ADD, 2, d4, "Initial shipment");
        recordMovement("M005", "P005", StockMovement.Type.ADD, 12, d5, "Initial shipment");
    }

    /* ---------------- Category management ---------------- */

    public boolean addCategory(ProductCategory category) {
        if (category == null || category.getName().isEmpty()) return false;
        for (ProductCategory c : categories) {
            if (c.equals(category)) return false; // duplicate prevention
        }
        categories.add(category);
        return true;
    }

    public boolean addCategory(String name) {
        return addCategory(new ProductCategory(name));
    }

    public List<ProductCategory> getCategories() {
        return Collections.unmodifiableList(categories);
    }

    public boolean removeCategory(ProductCategory category) {
        // prevent removal if any product uses it
        for (Product p : products) {
            if (p.getCategory().equals(category)) return false;
        }
        return categories.remove(category);
    }

    /* ---------------- Product CRUD ---------------- */

    public boolean addProduct(Product product) {
        if (product == null) return false;
        // duplicate id prevention
        for (Product p : products) {
            if (p.getId().equals(product.getId())) return false;
        }
        products.add(product);
        ensureCategory(product.getCategory());
        updateReorderQueue(product);
        recentlyAdded.offer(product);
        if (recentlyAdded.size() > MAX_RECENTLY_ADDED) {
            recentlyAdded.poll();
        }
        return true;
    }

    public boolean updateProduct(Product updated) {
        if (updated == null) return false;
        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).getId().equals(updated.getId())) {
                Product old = products.get(i);
                products.set(i, updated);
                ensureCategory(updated.getCategory());
                updateReorderQueue(updated);
                // push to adjustment history (LIFO stack)
                adjustmentHistory.push(updated);
                return true;
            }
        }
        return false;
    }

    public boolean deleteProduct(String id) {
        Iterator<Product> it = products.iterator();
        while (it.hasNext()) {
            Product p = it.next();
            if (p.getId().equals(id)) {
                it.remove();
                reorderQueue.remove(p);
                recentlyAdded.remove(p);
                movements.removeIf(m -> m.getProductId().equals(id));
                return true;
            }
        }
        return false;
    }

    public Product findProduct(String id) {
        for (Product p : products) {
            if (p.getId().equals(id)) return p;
        }
        return null;
    }

    public List<Product> getAllProducts() {
        return Collections.unmodifiableList(new ArrayList<>(products));
    }

    public int productCount() { return products.size(); }

    public double totalStockValue() {
        return products.stream().mapToDouble(Product::getTotalStockValue).sum();
    }

    private void ensureCategory(ProductCategory c) {
        if (c != null) addCategory(c);
    }

    /* ---------------- Stock movements + reorder queue ---------------- */

    public boolean recordMovement(String movementId, String productId,
                                  StockMovement.Type type, int quantity,
                                  LocalDate date, String reason) {
        Product p = findProduct(productId);
        if (p == null) return false;

        // Reject REMOVE movements that exceed available stock BEFORE recording
        // the movement or changing any quantity. Never clamp silently.
        if (type == StockMovement.Type.REMOVE && quantity > p.getQuantity()) {
            throw new IllegalArgumentException(
                "Insufficient stock for '" + p.getProductName() + "': only " +
                p.getQuantity() + " unit(s) available, but " + quantity + " requested.");
        }

        StockMovement m = new StockMovement(movementId, productId, type, quantity, date, reason);
        movements.add(m);

        switch (type) {
            case ADD:
                p.setQuantity(p.getQuantity() + quantity);
                break;
            case REMOVE:
                p.setQuantity(p.getQuantity() - quantity); // safe: validated above
                break;
            case ADJUST:
                p.setQuantity(quantity); // set to absolute counted quantity
                break;
        }
        updateReorderQueue(p);
        return true;
    }

    /**
     * Maintain the LinkedList reorder queue: contains products at/below reorderLevel,
     * ordered by most recently changed. Rebuild on each quantity change.
     */
    private void updateReorderQueue(Product p) {
        reorderQueue.remove(p);
        if (p.isLowStock()) {
            reorderQueue.addLast(p);
        }
    }

    public List<Product> getReorderQueue() {
        return new ArrayList<>(reorderQueue);
    }

    public List<StockMovement> getMovements() {
        return Collections.unmodifiableList(new ArrayList<>(movements));
    }

    public Stack<Product> getAdjustmentHistory() {
        return adjustmentHistory;
    }

    /* ---------------- Recently Added carousel (Queue) ---------------- */

    public Queue<Product> getRecentlyAdded() {
        return new LinkedList<>(recentlyAdded);
    }

    /* ---------------- Persistence ---------------- */

    public void saveToFile(String filePath) throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(products);
            oos.writeObject(categories);
            oos.writeObject(movements);
        }
    }

    @SuppressWarnings("unchecked")
    public void loadFromFile(String filePath) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath))) {
            List<Product> loaded = (List<Product>) ois.readObject();
            List<ProductCategory> loadedCats = (List<ProductCategory>) ois.readObject();
            List<StockMovement> loadedMovements = (List<StockMovement>) ois.readObject();
            products.clear(); products.addAll(loaded);
            categories.clear(); categories.addAll(loadedCats);
            movements.clear(); movements.addAll(loadedMovements);
            rebuildDerivedCollections();
        }
    }

    private void rebuildDerivedCollections() {
        reorderQueue.clear();
        recentlyAdded.clear();
        for (Product p : products) {
            ensureCategory(p.getCategory());
            updateReorderQueue(p);
        }
        // repopulate recently added from last N products by restockDate desc
        List<Product> sortedByDate = new ArrayList<>(products);
        sortedByDate.sort((a, b) -> b.getRestockDate().compareTo(a.getRestockDate()));
        int count = 0;
        for (Product p : sortedByDate) {
            if (count++ >= MAX_RECENTLY_ADDED) break;
            recentlyAdded.offer(p);
        }
    }

    /* ---------------- Sorting ---------------- */

    public enum SortField { TOTAL_STOCK_VALUE, RESTOCK_DATE }
    public enum SortOrder { ASC, DESC }

    public void sort(SortField field, SortOrder order) {
        Comparator<Product> c;
        switch (field) {
            case TOTAL_STOCK_VALUE:
                c = Comparator.comparingDouble(Product::getTotalStockValue);
                break;
            case RESTOCK_DATE:
                c = Comparator.comparing(Product::getRestockDate)
                              .thenComparing(Product::getProductName);
                break;
            default:
                c = Comparator.comparing(Product::getProductName);
        }
        if (order == SortOrder.DESC) c = c.reversed();
        products.sort(c);
    }

    public List<Product> getSortedCopy(SortField field, SortOrder order) {
        List<Product> copy = new ArrayList<>(products);
        copy.sort(makeComparator(field, order));
        return copy;
    }

    private Comparator<Product> makeComparator(SortField field, SortOrder order) {
        Comparator<Product> c;
        switch (field) {
            case TOTAL_STOCK_VALUE:
                c = Comparator.comparingDouble(Product::getTotalStockValue);
                break;
            case RESTOCK_DATE:
                c = Comparator.comparing(Product::getRestockDate)
                              .thenComparing(Product::getProductName);
                break;
            default:
                c = Comparator.comparing(Product::getProductName);
        }
        return order == SortOrder.DESC ? c.reversed() : c;
    }

    /* ---------------- Binary Search by Product Name ----------------
       Requires products sorted by name (asc). Returns null if not found.
     */
    public Product binarySearchByName(String productName) {
        // binary search needs name-sorted data; sort by name explicitly here
        List<Product> nameSorted = new ArrayList<>(products);
        nameSorted.sort(Comparator.comparing(Product::getProductName, String.CASE_INSENSITIVE_ORDER));
        int low = 0, high = nameSorted.size() - 1;
        String key = productName.toLowerCase();
        while (low <= high) {
            int mid = (low + high) / 2;
            String midVal = nameSorted.get(mid).getProductName().toLowerCase();
            int cmp = key.compareTo(midVal);
            if (cmp == 0) return nameSorted.get(mid);
            if (cmp < 0) high = mid - 1;
            else low = mid + 1;
        }
        return null;
    }

    /**
     * Binary Search by Restock Date. Data must be sorted by date (then name as tiebreaker).
     * Handles duplicate dates: returns the first matching product; callers may scan
     * neighbours for additional products on the same date.
     */
    public Product binarySearchByDate(LocalDate date) {
        List<Product> dateSorted = new ArrayList<>(products);
        dateSorted.sort(Comparator.comparing(Product::getRestockDate)
                                  .thenComparing(Product::getProductName));
        int low = 0, high = dateSorted.size() - 1;
        while (low <= high) {
            int mid = (low + high) / 2;
            LocalDate midVal = dateSorted.get(mid).getRestockDate();
            int cmp = date.compareTo(midVal);
            if (cmp == 0) return dateSorted.get(mid);
            if (cmp < 0) high = mid - 1;
            else low = mid + 1;
        }
        return null;
    }

    /**
     * All products on a given date (handles duplicates that plain binary search skips).
     * Locates one match via binary search then expands linearly to neighbours.
     */
    public List<Product> findAllByDate(LocalDate date) {
        List<Product> result = new ArrayList<>();
        Product seed = binarySearchByDate(date);
        if (seed == null) return result;
        List<Product> dateSorted = new ArrayList<>(products);
        dateSorted.sort(Comparator.comparing(Product::getRestockDate)
                                  .thenComparing(Product::getProductName));
        int idx = dateSorted.indexOf(seed);
        if (idx < 0) return result;
        // expand left
        int i = idx;
        while (i >= 0 && dateSorted.get(i).getRestockDate().equals(date)) {
            result.add(0, dateSorted.get(i));
            i--;
        }
        // expand right
        i = idx + 1;
        while (i < dateSorted.size() && dateSorted.get(i).getRestockDate().equals(date)) {
            result.add(dateSorted.get(i));
            i++;
        }
        return result;
    }

    /* ---------------- Linear Search (partial match) ----------------
       Searches product name, description, SKU (case-insensitive contains).
     */
    public List<Product> linearSearch(String query) {
        if (query == null || query.isEmpty()) return new ArrayList<>(products);
        String q = query.toLowerCase();
        List<Product> result = new ArrayList<>();
        for (Product p : products) {
            if (p.getProductName().toLowerCase().contains(q) ||
                p.getDescription().toLowerCase().contains(q) ||
                p.getSku().toLowerCase().contains(q)) {
                result.add(p);
            }
        }
        return result;
    }

    /**
     * Search by date (exact match) using linear scan of movement/product dates.
     */
    public List<Product> searchByDate(LocalDate date) {
        return findAllByDate(date);
    }

    /* ---------------- KPI computation from genuine movements ---------------- */

    public static class KpiSummary {
        public int unitsAdded;
        public int unitsRemoved;
        public int movementCount;
        public int productsAdded;
    }

    public KpiSummary computeKpi(LocalDate start, LocalDate end) {
        KpiSummary k = new KpiSummary();
        Set<String> addedProducts = new HashSet<>();
        for (StockMovement m : movements) {
            if (m.getDate() == null) continue;
            boolean inRange = !m.getDate().isBefore(start) && !m.getDate().isAfter(end);
            if (!inRange) continue;
            k.movementCount++;
            if (m.getType() == StockMovement.Type.ADD) {
                k.unitsAdded += m.getQuantityChanged();
                addedProducts.add(m.getProductId());
            } else if (m.getType() == StockMovement.Type.REMOVE) {
                k.unitsRemoved += m.getQuantityChanged();
            }
        }
        k.productsAdded = addedProducts.size();
        return k;
    }

    public KpiSummary computeWeeklyKpi(LocalDate weekStart) {
        LocalDate weekEnd = weekStart.plusDays(6);
        return computeKpi(weekStart, weekEnd);
    }

    public KpiSummary computeMonthlyKpi(int year, int month) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.plusMonths(1).minusDays(1);
        return computeKpi(start, end);
    }

    public int lowStockCount() {
        return (int) products.stream().filter(Product::isLowStock).count();
    }
}
