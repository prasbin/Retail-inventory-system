# Screenshot Checklist — CS5003NI Coursework Evidence

Capture genuine screenshots of the running application. Do NOT fabricate images.
Place each capture under `evidence/screenshots/` with the filename shown.

| # | Screen / Workflow | Filename | What to show |
|---|-------------------|----------|--------------|
| 1 | Home screen | `screenshots/home.png` | Welcome message, summary statistics (product count, total value, low stock), navigation buttons incl. "Record Stock Movement" |
| 2 | Dashboard — KPIs | `screenshots/dashboard.png` | Key Statistics row, Recently Added Products carousel (horizontal cards), Recent Stock Movements table, Weekly/Monthly KPI cards (units added/removed/movement count), sample-data note |
| 3 | Product list (CRUD) | `screenshots/crud-productlist.png` | Product records table with ID, name, SKU, category, qty, reorder lvl, unit price, total value, restock date, low-stock flag; Add/Edit/Delete/Refresh/Dashboard buttons |
| 4 | Add product form | `screenshots/crud-add.png` | Add New Product dialog with all fields (ID, name, SKU, category, price, qty, reorder level, date) |
| 5 | Edit product form | `screenshots/crud-edit.png` | Edit Product dialog pre-filled with an existing product's values |
| 6 | Search — binary by name | `screenshots/search-name.png` | Search screen, "Binary Search — Product Name" panel with a matching result and info message |
| 7 | Search — binary by date (duplicates) | `screenshots/search-date.png` | Search screen, "Binary Search — Restock Date" panel showing multiple products on the same date |
| 8 | Search — linear partial | `screenshots/search-linear.png` | Search screen, "Linear Search — Partial Match" panel with keyword matches across name/description/SKU |
| 9 | Sort — ascending | `screenshots/sort-asc.png` | Sort screen with "Ascending" order applied, sorted table, info message |
| 10 | Sort — descending | `screenshots/sort-desc.png` | Sort screen with "Descending" order applied, sorted table reversed |
| 11 | Stock movement form | `screenshots/movement-form.png` | Record Stock Movement dialog: product dropdown, type (ADD/REMOVE/ADJUST), quantity, date, reason |
| 12 | Dashboard after movement | `screenshots/movement-dashboard.png` | Dashboard KPIs and Recent Movements table updated after recording a movement (units added/removed changed, new row in table) |
| 13 | Reorder queue | `screenshots/reorder-queue.png` | Low-Stock Reorder Queue table showing products at/below reorder level (FIFO order), position column |
| 14 | Validation error | `screenshots/validation-name.png` | Error dialog: empty product name rejected with specific message |
| 15 | Validation error — price | `screenshots/validation-price.png` | Error dialog: negative unit price rejected |
| 16 | Validation error — date | `screenshots/validation-date.png` | Error dialog: invalid date format rejected |
| 17 | Validation error — duplicate category | `screenshots/validation-category.png` | Error dialog: duplicate category name rejected |
| 18 | Test results | `TEST_LOG.md` (repo root) | Executed test results: 29 passed, 0 failed (already present) |

## Capture notes
- Run the app via `java -cp build/classes com.inventory.Main` (JDK 25).
- Preloaded sample products (P001–P005) with movements M001–M005 appear on first run — label these as demonstration data in your report.
- To trigger low-stock queue entries, add/edit a product with quantity <= reorderLevel, or record a REMOVE movement that drops quantity to/below reorderLevel.
- To trigger KPI updates, record ADD/REMOVE/ADJUST movements then return to Dashboard.
- Persistence: close and reopen the app; products/movements persist in `data/inventory.dat`.
