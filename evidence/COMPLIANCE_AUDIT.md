# Coursework Compliance Audit — Stage 4

Comparison of the finished Retail Inventory & Stock Management System against the original coursework brief and `REQUIREMENTS_CHECKLIST.md`.

## A. Requirements genuinely satisfied (implemented + backend-verified)

| # | Requirement | Implementation | Evidence |
|---|-------------|---------------|----------|
| 1 | Binary Search by Product Name | `InventoryManager.binarySearchByName()` sorts by name before O(log n) search | TestDriver T7/T7b PASS |
| 1 | Binary Search by Restock Date (duplicates) | `binarySearchByDate()` + `findAllByDate()` sorts by date then name, expands neighbours for duplicates | TestDriver T8/T10 PASS |
| 2 | `reorderLevel` on Product | Field + getter/setter + `isLowStock()` (qty <= reorderLevel) | Compiles; T5/T22 PASS |
| 2 | Auto low-stock detection | `Product.isLowStock()` | T5/T22 PASS |
| 2 | LinkedList reorder queue maintained on qty change | `InventoryManager.updateReorderQueue()` called in add/update/move/delete | T5/T6 PASS |
| 3 | Dashboard refreshes after CRUD | `MainFrame.refreshViews()` + Refreshable screens; `AddProductForm`/`EditProductForm` call `frame.refreshViews()` | Compiles |
| 3 | Dashboard refreshes after stock movements | `recordMovement()` mutates qty → `updateReorderQueue()`; `StockMovementForm` calls `frame.refreshViews()` | Compiles; logic covered by T23 |
| 3 | Stock movement recording UI (ADD/REMOVE/ADJUST) | `StockMovementForm` dialog + HomeScreen nav button | Compiles (new in Stage 3) |
| 4 | Weekly KPIs from genuine StockMovement | `computeWeeklyKpi()` | T23 PASS |
| 4 | Monthly KPIs from genuine StockMovement | `computeMonthlyKpi()` | No fabricated sales/revenue |
| 4 | Units added / removed / movement counts | `KpiSummary.unitsAdded`, `unitsRemoved`, `movementCount` | T23 PASS |
| 5 | Horizontal Recently Added Products Carousel (Queue) | `DashboardScreen.carouselPanel` BoxLayout X_AXIS + `Queue<Product>` | Compiles |
| 6 | Five preloaded products identified as sample data | `loadSampleData()` P001–P005 + dashboard note | Code present |
| 6 | Associated movements identified as sample data | M001–M005 ("Initial shipment") | Code present |
| 7 | Validation: empty product name | `ValidationUtil.validateProductName()` | T13 PASS |
| 7 | Validation: valid date range | `validateDate()` (2000-01-01 .. now+1yr) | T15 PASS |
| 7 | Validation: non-negative unit price | `validateUnitPrice()` | T14 PASS |
| 7 | Validation: non-negative quantity | `validateQuantity()` | Backend logic |
| 7 | Validation: duplicate categories | `validateCategory()` / `addCategory()` duplicate prevention | T16 PASS |
| 7 | Meaningful error messages | User-facing specific `ValidationException` messages | Code present |
| 8 | Git repo verified; remote configured; milestones committed; pushed; remote==HEAD | origin = https://github.com/prasbin/Retail-inventory-system; HEAD 6350249 matches remote | Verified |
| 9 | MVC architecture preserved | model/ / controller/ / view/ packages | Structure intact |
| 9 | ANT build structure preserved | build.xml targets init/compile/run/clean/jar | Unchanged |
| 10 | Requirement-to-implementation checklist | `REQUIREMENTS_CHECKLIST.md` | Updated after each verification |

## B. Required data structures (all present and used meaningfully)

| Structure | Class / Field | Use |
|-----------|---------------|-----|
| `ArrayList<Product>` | `InventoryManager.products` | Master catalog; random access for Binary Search |
| `LinkedList<Product>` | `InventoryManager.reorderQueue` | FIFO low-stock reorder queue |
| `Queue<Product>` (LinkedList-backed) | `InventoryManager.recentlyAdded` | Recently-added products carousel |
| `Stack<Product>` | `InventoryManager.adjustmentHistory` | LIFO stock-adjustment history |
| `ArrayList<ProductCategory>` | `InventoryManager.categories` | Category catalog (duplicate prevention) |
| `ArrayList<StockMovement>` | `InventoryManager.movements` | Genuine movement log for weekly/monthly KPIs |

## C. Requirements only partially satisfied / needing manual verification

The backend logic for every requirement is implemented and verified by TestDriver (29 pass, 0 fail). However, **GUI-level workflows have NOT been manually tested** — they require the user to run the application and work through `evidence/MANUAL_TEST_CHECKLIST.md`:

1. Launch application successfully — backend compiles, but GUI launch not observed
2. Add/edit/delete products through the UI — controller methods tested, but dialog interactions not observed
3. Search/Sort through the UI — backend algorithms tested, but SearchScreen/SortScreen interactions not observed
4. Record ADD/REMOVE/ADJUST movements through `StockMovementForm` — `recordMovement()` tested (T23), but form interaction not observed
5. Dashboard KPI/movement-table updates after a movement — logic tested, but screen refresh not observed
6. Low-stock products entering/leaving the reorder queue — queue logic tested (T5/T6), but screen interaction not observed
7. Validation error dialogs — `ValidationUtil` tested (T13–T17), but JOptionPane display not observed
8. Persistence after close/reopen — `saveToFile`/`loadFromFile` tested (T18/T24), but app close/reopen cycle not observed

## D. Discrepancies between checklist and actual implementation

None found. Every item marked `[x]` in `REQUIREMENTS_CHECKLIST.md` has corresponding implementation and (for backend) TestDriver evidence. The only gap is that GUI workflows are marked complete based on code inspection + backend test coverage, not direct GUI observation — this is explicitly noted as "manual verification required" in section C above.

## E. MVC / ANT / Persistence confirmation

- **MVC:** `model/` (Product, ProductCategory, StockMovement, InventoryManager), `controller/` (InventoryController), `view/` (Swing screens + forms) — separation preserved; no view logic leaked into model/controller.
- **ANT:** `build.xml` unchanged — targets `init`, `compile`, `run`, `clean`, `jar`; main class `com.inventory.Main`.
- **Persistence:** Java serialization via `PersistenceManager`/`InventoryManager.saveToFile`/`loadFromFile` to `data/inventory.dat`; tested T18/T24.

## F. Honest limitations for the viva

- No `ant` binary is installed on this machine; compile/run via `javac`/`java` directly (README option B). `ant compile`/`ant run` work if ANT is installed.
- GUI workflows verified by code inspection + backend tests only; manual GUI testing required before demonstration (see `evidence/MANUAL_TEST_CHECKLIST.md`).
- Sample data (P001–P005, M001–M005) is preloaded and labeled as demonstration data — disclose this during the demo.
- Persistence uses Java serialization; `data/inventory.dat` is gitignored (created at runtime).
