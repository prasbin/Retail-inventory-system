# Evidence — CS5003NI Coursework

This directory holds genuine evidence for the Retail Inventory & Stock Management System.

## Contents

| Evidence | Location | Status |
|---|---|---|
| Class diagram source | `classdiagram.puml` (PlantUML) | Present (includes StockMovementForm) |
| Application architecture | `../README.md`, `classdiagram.puml` | Present |
| Home screen screenshot | `screenshots/home.png` | To capture (manual) |
| Dashboard screenshot | `screenshots/dashboard.png` | To capture (manual) |
| CRUD screenshots | `screenshots/crud-*.png` | To capture (manual) |
| Search screenshots | `screenshots/search-*.png` | To capture (manual) |
| Sorting screenshots | `screenshots/sort-*.png` | To capture (manual) |
| Stock movement form screenshot | `screenshots/movement-form.png` | To capture (manual) |
| Dashboard after movement | `screenshots/movement-dashboard.png` | To capture (manual) |
| Reorder queue screenshot | `screenshots/reorder-queue.png` | To capture (manual) |
| Validation messages | `screenshots/validation-*.png` | To capture (manual) |
| Test results | `../TEST_LOG.md` | Present — 29 executed, 29 passed, 0 failed |
| Build instructions | `../README.md` | Present |
| Screenshot checklist | `evidence/SCREENSHOT_CHECKLIST.md` | Present |
| Manual test checklist | `evidence/MANUAL_TEST_CHECKLIST.md` | Present |

## Notes
- All screenshots must be genuine captures of the running application (no fabricated images).
- The class diagram is PlantUML source; render with any PlantUML viewer to obtain the diagram image.
- Test results are in `../TEST_LOG.md` — 29 executed tests, 29 passed, 0 failed.
- GUI workflows (launch, add/edit/delete, search, sort, record movement, KPI update, reorder queue, validation, persistence) require manual verification — see `MANUAL_TEST_CHECKLIST.md`. These have NOT been individually GUI-tested; only backend logic is covered by TestDriver.
