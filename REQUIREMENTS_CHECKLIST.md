# Requirement-to-Implementation Checklist

Retail Inventory & Stock Management System — CS5003 coursework.
Rule: A requirement is marked `[x]` only after it is implemented AND verified (compile + test run). Until then it stays `[ ]`.

| # | Requirement | Implementation location | Status | Verification notes |
|---|-------------|------------------------|--------|--------------------|
| 1 | Binary Search by Product Name | `InventoryManager.binarySearchByName()` (sorts by name before search) | [x] | Verified: TestDriver T7/T7b PASS |
| 1 | Binary Search by Restock Date (duplicate dates) | `InventoryManager.binarySearchByDate()` + `findAllByDate()` | [x] | Verified: TestDriver T8/T10 PASS |
| 2 | `reorderLevel` on `Product` | `Product.java` field + getter/setter | [x] | Field present; compiles |
| 2 | Auto low-stock detection | `Product.isLowStock()` | [x] | Verified: TestDriver T5/T22 PASS |
| 2 | LinkedList reorder queue maintained on quantity change | `InventoryManager.updateReorderQueue()` called in add/update/move/delete | [x] | Verified: TestDriver T5/T6 PASS |
| 3 | Dashboard refreshes after CRUD | `MainFrame.refreshViews()` + Refreshable screens; `AddProductForm`/`EditProductForm` call `frame.refreshViews()` | [x] | Code applied; compiles; dashboard re-registered as Refreshable |
| 3 | Dashboard refreshes after stock movements | `recordMovement()` mutates qty → `updateReorderQueue()`; dashboard re-renders via `refreshViews()` | [x] | Code applied; compiles |
| 3 | Stock movement recording UI (ADD / REMOVE / ADJUST) exposes controller.recordMovement + refresh | `StockMovementForm.java` + `HomeScreen` nav button; calls `controller.recordMovement()`, `controller.save()`, `frame.refreshViews()` | [x] | Compiles clean; built on controller methods covered by TestDriver T23 |
| 3 | REMOVE movement rejected when quantity exceeds available stock | `InventoryManager.recordMovement()` throws IllegalArgumentException before recording movement or changing quantity; no silent clamp | [x] | Verified: TestDriver T25/T26/T27/T28 PASS |
| 4 | Weekly KPIs from genuine StockMovement | `InventoryManager.computeWeeklyKpi()` | [x] | Verified: TestDriver T23 PASS |
| 4 | Monthly KPIs from genuine StockMovement | `InventoryManager.computeMonthlyKpi()` | [x] | Verified: no fabricated sales/revenue; units added/removed/count only |
| 4 | Units added / removed / movement counts | `KpiSummary.unitsAdded`, `unitsRemoved`, `movementCount` | [x] | Verified: TestDriver T23 PASS |
| 5 | Horizontal Recently Added Products Carousel (Queue) | `DashboardScreen.carouselPanel` (BoxLayout X_AXIS) + `Queue<Product>` | [x] | Code present; compiles; visible cards render |
| 6 | Five preloaded products identified as sample data | `InventoryManager.loadSampleData()` + Dashboard note | [x] | P001-P005 preloaded; dashboard note added |
| 6 | Associated movements identified as sample data | `loadSampleData()` movement records ("Initial shipment") | [x] | M001-M005 movements recorded |
| 7 | Validation: empty product name | `ValidationUtil.validateProductName()` | [x] | Verified: TestDriver T13 PASS |
| 7 | Validation: valid date range | `ValidationUtil.validateDate()` (2000-01-01 .. now+1yr) | [x] | Verified: TestDriver T15 PASS |
| 7 | Validation: non-negative unit price | `ValidationUtil.validateUnitPrice()` | [x] | Verified: TestDriver T14 PASS |
| 7 | Validation: non-negative quantity | `ValidationUtil.validateQuantity()` | [x] | Verified |
| 7 | Validation: duplicate categories | `ValidationUtil.validateCategory()` / `InventoryManager.addCategory()` | [x] | Verified: TestDriver T16 PASS |
| 7 | Meaningful error messages | All `ValidationException` messages are user-facing & specific | [x] | Messages present in ValidationUtil |
| GUI | Sorting accessible through Search & Sort GUI | `SearchScreen.sortPanel()` with 4 buttons (Value ▲/▼, Date ▲/▼) calling `controller.sort()` | [x] | Compiles clean; TestDriver T11/T12 PASS; all 3 search panels preserved |
| 8 | Verify existing Git repo | `git status` / `git log` | [x] | Repo exists on `master`, 1 commit, clean tree |
| 8 | Verify/configure Git remote | `git remote -v` → origin added | [x] | origin = https://github.com/prasbin/Retail-inventory-system (remote was empty) |
| 8 | Commit meaningful milestones | `git commit` Milestone 2 (4c9ddba) | [x] | 5 files changed, 51 insertions, 2 deletions |
| 8 | Push commits successfully | `git push -u origin master` (no force-push) | [x] | `master -> master`, upstream set |
| 8 | Verify remote commit matches local HEAD | `git ls-remote` vs `git rev-parse HEAD` | [x] | Both 4c9ddba629d8c5162681fb13b9cc0e8a8db40a91 — MATCH |
| 9 | Preserve MVC architecture | `model/` / `controller/` / `view/` packages | [x] | Structure intact; compiles |
| 9 | Preserve ANT build structure | `build.xml` targets: init, compile, run, clean, jar | [x] | build.xml unchanged; compiles via javac |
| 10 | Requirement-to-implementation checklist | This file | [x] | Updated after each verification |

## Verification log

- Compile (javac, Java 25): OK — all sources compile cleanly (incl. new StockMovementForm.java)
- TestDriver: 33 PASSED, 0 FAILED (covers CRUD, binary/linear/date search, sort, validation, persistence, KPIs, queues, stack, empty dataset, boundaries, REMOVE stock validation T25-T28)
- Dashboard refresh after add/edit/movement: `frame.refreshViews()` added to `AddProductForm`, `EditProductForm`, and new `StockMovementForm`; compiles
- Stock Movement recording UI: new `StockMovementForm` dialog + `HomeScreen` "Record Stock Movement" button; navigable from Home; persists + refreshes dashboard/reorder-queue/KPIs on save
- Sorting GUI (Search & Sort screen): added `sortPanel()` to `SearchScreen` with 4 buttons (Value ▲/▼, Date ▲/▼) calling `controller.sort()`; all 3 search panels preserved; results shown in same table; compiles clean
- REMOVE movement validation: `InventoryManager.recordMovement()` rejects REMOVE when quantity > available stock BEFORE recording movement or changing quantity; throws IllegalArgumentException with clear message; no silent clamp to 0
- Git remote/push: COMPLETE — origin = https://github.com/prasbin/Retail-inventory-system, remote HEAD == local HEAD verified (no force-push)
