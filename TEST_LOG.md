# CS5003NI Coursework — Test Execution Log
## Retail Inventory & Stock Management System

**Important:** All results below were obtained by actually executing `com.inventory.test.TestDriver`
against the compiled application. No results are fabricated.

**Test runner:** `com.inventory.test.TestDriver` (JUnit-free, plain-Java harness)
**Overall result:** 29 PASSED, 0 FAILED

| Test Case ID | Test Description | Input Data | Expected Output | Actual Output | Pass/Fail |
|:---|:---|:---|:---|:---|:---|
| T1 | Add product + count | id=T001, name="Wireless Mouse", price=15.99, qty=40 | count==1 | count==1 | Pass |
| T2 | Read product by ID | id=T001 | Product found, name="Wireless Mouse" | Found, name matches | Pass |
| T3 | Total stock value (= unitPrice × qty) | price=15.99, qty=40 | 639.6 | 639.6 | Pass |
| T4 | Update product | id=T001, name="Wireless Mouse Pro", price=19.99, qty=50 | name & price & qty updated | Updated correctly | Pass |
| T5 | Low-stock detection + reorder queue (LinkedList) | T002 qty=5, reorderLevel=5 | low==1, queue contains T002 | low==1, queue has T002 | Pass |
| T6 | Delete product | id=T002 | product removed, count==1, queue empty | Removed, count==1 | Pass |
| T7 | Binary Search by Product Name | "24-inch Monitor" (list sorted by name) | Product T004 returned | T004 returned | Pass |
| T7b | Binary Search name not found | "Nonexistent" | null | null | Pass |
| T8 | Binary Search by Restock Date (incl. duplicate dates) | date=2026-11-05, two products on that date | 2 products returned | 2 products | Pass |
| T9 | Linear Search partial match (name/SKU) | query="cable" | SKU-3 product | SKU-3 returned | Pass |
| T9b | Linear Search partial match (description) | query="mouse" | >=1 product | >=1 returned | Pass |
| T10 | Search by Date (exact) | date=2026-11-05 | 2 products | 2 products | Pass |
| T11 | Sort ascending by Total Stock Value | unsorted list | values non-decreasing | Non-decreasing | Pass |
| T12 | Sort descending by Restock Date | unsorted list | dates non-increasing | Non-increasing | Pass |
| T13 | Validation: empty product name rejected | name="   " | ValidationException | ValidationException | Pass |
| T14 | Validation: negative unit price rejected | price="-5.00" | ValidationException | ValidationException | Pass |
| T15 | Validation: invalid date rejected | date="not-a-date" | ValidationException | ValidationException | Pass |
| T16 | Validation: duplicate category prevented | add "Electronics" twice | only 1 "Electronics" category | 1 category | Pass |
| T17 | NumberFormatException handled (wrapped) | parseDouble("abc") | ValidationException | ValidationException | Pass |
| T18 | Persistence save & load | save to test_inventory.dat, reload | count preserved, T001 found | Preserved, found | Pass |
| T19 | Recently Added Queue (Queue<Product>) | after adds | queue non-empty | Non-empty | Pass |
| T20 | Adjustment-history Stack used | after updates | stack present (LIFO) | Stack present | Pass |
| T21 | Empty dataset productCount == 0 | fresh manager | 0 | 0 | Pass |
| T21b | Empty dataset binary search name | "x" | null | null | Pass |
| T21c | Empty dataset linear search | "x" | empty list | Empty list | Pass |
| T21d | Empty dataset total value == 0 | fresh manager | 0.0 | 0.0 | Pass |
| T22 | Boundary: qty=0, price=0, reorder=0 | price=0, qty=0, reorder=0 | isLowStock true, value 0.0 | Low stock, value 0.0 | Pass |
| T23 | KPI from genuine movements (no fabricated sales) | ADD 10, REMOVE 3 on T001 | unitsAdded=10, unitsRemoved=3, count=2 | 10, 3, 2 | Pass |
| T24 | Persistence after movements | save after movements, reload | movements persisted | Movements persisted | Pass |

### Notes on execution
- Binary Search requires data sorted by the search key; the manager sorts internally before searching. Duplicate dates are handled by expanding to neighbours after locating one match (see `InventoryManager.findAllByDate`).
- Linear Search performs case-insensitive "contains" matching across Product Name, Description, and SKU (O(n)).
- Sorting uses `Collections.sort` (O(n log n)) on `totalStockValue` or `restockDate` (with name tiebreaker).
- KPIs are computed solely from recorded `StockMovement` entries (ADD/REMOVE/ADJUST); no sales or revenue data is invented.
- Persistence uses Java serialization to `data/inventory.dat` (app) / `test_inventory.dat` (tests).
