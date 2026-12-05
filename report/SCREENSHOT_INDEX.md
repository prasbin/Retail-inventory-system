# Screenshot Index — CS5003NI Coursework Report

**Project:** Retail Inventory & Stock Management System
**Report:** `report/COURSEWORK_REPORT.md` (→ `report/COURSEWORK_REPORT.pdf`)
**Source of truth for descriptions:** the running application and the repository at commit `405c300`

## Rules for capturing these images

1. **Nothing in this index has been captured yet.** Every figure in the report is a placeholder. Do not generate, mock, draw over, or "recreate" a screenshot of the application — capture the real running program.
2. Capture at the application's native window size (1200 × 750) unless the figure is specifically about layout at another size.
3. Crop to the relevant region; do not include desktop wallpaper, personal folders, unrelated windows or browser tabs.
4. Save as PNG under `evidence/screenshots/` using the filename given below, then replace the matching placeholder in `COURSEWORK_REPORT.md`.
5. For Figures 1–7 the image is a **wireframe / prototype sketch**, not a screenshot of the program. It may be hand-drawn (photographed at good resolution) or produced in a design tool, but it must be labelled as a design artefact.
6. If a figure cannot be captured honestly, delete the placeholder and say so in `REPORT_VERIFICATION.md` rather than substituting a fabricated image.

## Index

| Figure | Report section | Filename (suggested) | Image type | What the image must prove |
|:---|:---|:---|:---|:---|
| **Figure 1** | §3 — Screen 1 | `evidence/screenshots/wireframe-home.png` | Wireframe / prototype | Structural sketch of the Home screen: header title, centre welcome area, three summary-statistic cards along the bottom, six-button navigation column on the left |
| **Figure 2** | §3 — Screen 2 | `evidence/screenshots/wireframe-dashboard.png` | Wireframe / prototype | Planned dashboard hierarchy: statistics strip, horizontal carousel band, movements table, two KPI cards on the right, refresh button |
| **Figure 3** | §3 — Screen 3 | `evidence/screenshots/wireframe-productlist.png` | Wireframe / prototype | Ten-column product table region with the five-button control strip (Add / Edit / Delete / Refresh / Dashboard) |
| **Figure 4** | §3 — Screens 4/5 | `evidence/screenshots/wireframe-productform.png` | Wireframe / prototype | Nine-row labelled form grid, asterisked mandatory fields, category drop-down, Cancel/Save pair |
| **Figure 5** | §3 — Screens 4/5 | `evidence/screenshots/wireframe-movementform.png` | Wireframe / prototype | Five-row movement form including the ADD/REMOVE/ADJUST type selector |
| **Figure 6** | §3 — Screen 6 | `evidence/screenshots/wireframe-searchsort.png` | Wireframe / prototype | Three search panels wrapping in the top row, separate Sort Products row with four buttons, results table beneath |
| **Figure 7** | §3 — Screen 7 | `evidence/screenshots/wireframe-reorderqueue.png` | Wireframe / prototype | Reorder queue table with an explicit Position column showing FIFO ordering |
| **Figure 8** | §3 — Screen 8 | `evidence/screenshots/home.png` | **Genuine application screenshot** | The real Home screen running: welcome text, summary statistics, navigation buttons — so it can be compared directly with Figure 1 |
| **Figure 9** | §4.2 | `evidence/screenshots/class-diagram.png` | Rendered diagram | The UML diagram rendered from `report/CLASS_DIAGRAM.puml`, showing all classes in four packages and their relationships |
| **Figure 10** | §5 | `evidence/screenshots/testdriver-output.png` | **Console screenshot** | The actual `TestDriver` run: all 33 `[PASS]` lines and the `RESULTS: 33 PASSED, 0 FAILED` banner |
| **Figure 11** | §6 | `evidence/screenshots/git-history.png` | **Console / GitHub screenshot** | `git log --oneline` (or the GitHub commits page) showing the nine milestone commits and the repository URL |
| **Figure 12** | §6 | `evidence/screenshots/build-evidence.png` | **Console screenshot** | `java -version`, a clean `javac` invocation and the application starting |
| **Figure 13** | §7.2 (key issue 1) | `evidence/screenshots/searchsort-clipped.png` | **Genuine application screenshot** | The *original* clipped layout: four panels forced into `GridLayout(1,4)`, truncated borders/labels, sort controls hard to reach. If the pre-fix build is no longer buildable, use `git checkout 22d57e3^` to rebuild it — do not edit the image |
| **Figure 14** | §7.2 (key issue 1) | `evidence/screenshots/searchsort-redesigned.png` | **Genuine application screenshot** | The final layout at the same window size as Figure 13: three search panels legible, `Sort Products` on its own row with all four buttons (`Value ▲`, `Value ▼`, `Date ▲`, `Date ▼`), results table beneath |
| **Figure 15** | §7.3 (key issue 2) | `evidence/screenshots/over-removal-rejected.png` | **Genuine application screenshot** | The error dialog from a REMOVE larger than stock on hand, naming the product, units available and units requested |
| **Figure 16** | §7.6 | `evidence/screenshots/persistence-restart.png` | **Genuine application screenshot** | Products and movements present after fully closing and reopening the application |
| **Figure 17** | §7.7 | `evidence/screenshots/validation-empty-name.png` | **Genuine application screenshot** | The specific validation dialog for a blank product name |
| **Figure 18** | §7.7 | `evidence/screenshots/dashboard-after-movement.png` | **Genuine application screenshot** | Dashboard weekly/monthly KPI figures and the Recent Stock Movements table reflecting a movement recorded moments earlier |

## Additional captures required by the coursework brief but not yet numbered in the report

These support the "Tool Used / Usage / Evidence" requirement of Task B, Section 6, and the manual checklist in `evidence/MANUAL_TEST_CHECKLIST.md`. Number them as Figures 19+ if they are added to the report, otherwise keep them in `evidence/` and cite them.

| Suggested filename | What it must prove |
|:---|:---|
| `evidence/screenshots/ide-or-editor.png` | The editor/IDE actually used to write the code (name it explicitly in §6 — currently **unconfirmed**) |
| `evidence/screenshots/ant-build.png` | `ant compile` / `ant run` executing successfully (requires Ant to be installed — currently **unconfirmed**) |
| `evidence/screenshots/plantuml-render.png` | The PlantUML renderer producing Figure 9 from `CLASS_DIAGRAM.puml` |
| `evidence/screenshots/dashboard.png` | Dashboard with all regions populated from sample data |
| `evidence/screenshots/crud-productlist.png` | Product Records table with all ten columns populated |
| `evidence/screenshots/crud-add.png` / `crud-edit.png` | Add and Edit dialogs open with their fields visible |
| `evidence/screenshots/search-name.png` | Binary search by name returning an exact match |
| `evidence/screenshots/search-date.png` | Binary search by date returning several products sharing that date |
| `evidence/screenshots/search-linear.png` | Linear search returning partial, case-insensitive matches |
| `evidence/screenshots/sort-asc.png` / `sort-desc.png` | Sorting ascending and descending applied from the interface |
| `evidence/screenshots/movement-form.png` | The Record Stock Movement dialog with its type selector |
| `evidence/screenshots/reorder-queue.png` | The Low-Stock Reorder Queue populated |
| `evidence/screenshots/validation-price.png` / `validation-date.png` / `validation-category.png` | The remaining validation messages |

## Verification rule

A figure counts as *done* only when (a) the placeholder in `COURSEWORK_REPORT.md` has been replaced with an image reference, (b) the image file exists in `evidence/screenshots/`, and (c) the image was produced by the actions it claims to show. Update `report/REPORT_VERIFICATION.md` with the completion status before submission.
