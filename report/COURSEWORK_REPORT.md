```{=typst}
#set document(title: "Retail Inventory & Stock Management System - CS5003NI Coursework Report", author: "CS5003NI Coursework Report")
#set page(margin: (x: 2.3cm, y: 2.3cm), numbering: "1", number-align: center)
#set heading(numbering: "1.")
#set text(size: 11pt)
#show heading.where(level: 1): set text(size: 16pt)
#show heading.where(level: 2): set text(size: 13pt)
#show heading.where(level: 3): set text(size: 11.5pt)
```

**CS5003NI — Data Structures and Specialist Programming**

**Individual Coursework Report — Academic Year 2026/2027**

**Project title:** Retail Inventory & Stock Management System

**Assessment:** Task B — Written report (PDF), 30% of module marks

**Institution:** Islington College

**Awarding university:** London Metropolitan University

**Module code / title:** CS5003NI — Data Structures and Specialist Programming

**Module leader:** Mr Sudip Dahal

**Report prepared from source code at:** repository commit `405c300` ("Milestone 8: Bug fix — prevent REMOVE stock movement beyond available quantity")

**GitHub repository (public):** <https://github.com/prasbin/Retail-inventory-system>

**Student name and student number:** *\[ADD YOUR NAME AND STUDENT NUMBER HERE — required on the cover page\]*

**Date of submission:** *\[ADD DATE OF SUBMISSION\]*

---

**Document control**

| Item | Detail |
|:---|:---|
| Deliverable | `report/COURSEWORK_REPORT.md` and `report/COURSEWORK_REPORT.pdf` |
| Supporting files | `report/CLASS_DIAGRAM.puml`, `report/SCREENSHOT_INDEX.md`, `report/REPORT_VERIFICATION.md` |
| Source tree analysed | `RetailInventorySystem/src/` (21 Java files, 2,411 lines) |
| Build description | `RetailInventorySystem/build.xml` (Apache Ant: `init`, `compile`, `run`, `jar`, `clean`) |
| Automated test harness | `RetailInventorySystem/src/com/inventory/test/TestDriver.java` |
| Latest automated result | **33 PASSED, 0 FAILED** (re-executed and re-verified for this report) |
| Application source modified? | **No.** This report adds documentation only; no application source file was changed. |

*Note on figures.* Every figure in this report is a clearly marked placeholder. No screenshot has been generated, simulated or reproduced for this document. Each placeholder states exactly which genuine capture must be inserted and what that capture must prove. A consolidated list is given in Appendix A (`report/SCREENSHOT_INDEX.md`).

```{=typst}
#pagebreak()
#outline(title: [Table of Contents], depth: 3)
#pagebreak()
```

# Introduction

## Project title and domain

The project is entitled **Retail Inventory & Stock Management System**. It is a stand-alone desktop application, written in Java and rendered with the Java Swing toolkit, that lets a small retail business keep a computerised record of the products it stocks, record every change to their quantity, and see at a glance which products are running low and what the stock on the shelf is worth. Each product belongs to a category, carries a unique identifier and a stock keeping unit (SKU) code, and has a unit price, a quantity on hand, a reorder level that defines when the item must be replenished, and a restock date. The application supports the full life cycle of a stock record — creating, reading, updating and deleting it — together with the recording of stock movements of type `ADD`, `REMOVE` and `ADJUST`.

The coursework brief for CS5003NI (London Metropolitan University, 2026) presents a *Personal Expenses Management System* as an illustrative scenario, but it explicitly instructs students that this scenario "cannot be used as your coursework project" and that each must instead "propose a new and original project idea that is distinct from any other projects from students". The retail inventory domain was therefore chosen as an original proposal. The mapping to the brief's vocabulary is direct and is documented in the source code itself: the *Expense* record corresponds to `Product`, *Category* to `ProductCategory`, "amount spent" to `totalStockValue` (`unitPrice × quantity`), and "expense date" to `restockDate`. Because every algorithmic and structural requirement of the brief is expressed in terms of a generic record collection, the retail domain satisfies it without any loss of technical content.

> **\[PERSONAL REFLECTION REQUIRED\]** *The paragraph below is a prompt, not your writing. Replace it with your own short account of why you selected the retail inventory domain, what alternatives you considered, and how you satisfied yourself that the idea was original. This must be in your own words and based on your own decision-making process.*

## Purpose of the project

The purpose of the project is threefold. First, it provides a working demonstration of the module's core technical material — data structures, searching, sorting, object-oriented design, input validation and exception handling — applied to a realistic problem rather than to an artificial exercise. Second, it provides a single-screen admin dashboard that converts a raw list of stock records into useful management information: total products held, total value of stock on the shelf, items at or below their reorder level, a carousel of recently added products, a log of recent stock movements, and weekly and monthly key performance indicators for units added, units removed and movement counts. Third, it persists the record to disk so that data survives closing and reopening the application, which distinguishes a real system from a throw-away demonstration.

## Intended audience

The primary audience is the owner or stock controller of a small independent retail shop — a business holding tens or hundreds of stock lines that currently tracks them on paper or in a spreadsheet. That user is assumed to have basic computer literacy but no programming knowledge, so every interaction is performed through labelled buttons, drop-down lists and message boxes rather than a command line. A secondary audience is the assessor, who must be able to compile and run the system, read the source, execute the test harness and inspect the evidence files. A tertiary audience is the developer, since the code is written to be read: it is split into `model`, `controller`, `view` and `util` packages and commented throughout.

## Aims and objectives

The overall aim of the coursework is to design, implement, test and document a correct, usable and well-structured desktop inventory application that demonstrates the full range of CS5003NI learning outcomes. That aim is decomposed into the following measurable objectives:

1. **To implement the Model-View-Controller (MVC) architectural pattern**, with a model package that owns the data and business rules, a Swing view layer built on `JFrame` and `JPanel`, and a controller that mediates between them so that no view ever manipulates a collection directly.
2. **To provide complete CRUD functionality for product records**, including duplicate-identifier prevention, category assignment, and the removal of all dependent stock movements when a product is deleted.
3. **To model product categories explicitly**, preventing the creation of duplicate categories and preventing the removal of a category that is still referenced by a product.
4. **To record stock movements of three kinds — `ADD`, `REMOVE` and `ADJUST`** — and to make those movements the single source of truth for dashboard KPIs, so that no sales, revenue or demand figure is ever invented.
5. **To use a range of Java collections purposefully**, specifically `ArrayList` for the master catalogue and movement log, `LinkedList` as a first-in-first-out (FIFO) low-stock reorder queue, `Queue` for a recently-added-products carousel bounded at ten entries, and `Stack` for last-in-first-out (LIFO) adjustment history.
6. **To implement binary search by product name and by restock date**, including correct handling of duplicate dates, and **linear search** for partial, case-insensitive matching across product name, description and SKU.
7. **To implement sorting in both ascending and descending order** on two fields — total stock value and restock date — reachable from the graphical interface.
8. **To apply validation and exception handling systematically**, so that empty names, negative prices, negative quantities, out-of-range or malformed dates, duplicate categories, duplicate identifiers, non-numeric input and file errors all produce a specific, human-readable message rather than an unhandled exception or an application crash.
9. **To persist the data to disk and reload it**, so that a close-and-reopen cycle preserves products, categories and movements.
10. **To test the system honestly**, using an executable test driver for the backend and a documented manual checklist for the graphical interface, and to report results that can be reproduced.
11. **To document the system to coursework standard**, including a UML class diagram derived from the real code, wireframe descriptions of every major screen, a test-case table, a critical analysis, a screenshot index and a verified bibliography.

## Structure of this report

The report follows the structure mandated by Task B of the coursework brief: Section 2 states the problem and evaluates existing approaches; Section 3 sets out the wireframes; Section 4 explains every class, with a UML diagram and excerpts from the real source; Section 5 separates automated from manual test evidence; Section 6 documents the tools and the search and sorting algorithms; Section 7 is the critical analysis; Section 8 concludes and recommends; Section 9 is the bibliography; and Section 10 holds the appendices, including the screenshot index.

# Problem Statement

## The situation facing a small retailer

A small retail business — a stationery shop, a hardware counter, a phone-accessories kiosk — typically holds a few dozen to a few hundred distinct stock lines. In the absence of a dedicated system, the record of those lines is maintained in one of three ways: a paper stock book, a spreadsheet, or the memory of the person behind the counter. Each of these methods fails in characteristic ways, and the failures are not merely inconvenient; they translate directly into lost money. Stock that cannot be found cannot be sold. Stock that is reordered before it is needed ties up cash. Stock that is reordered after it has run out produces an empty shelf and a customer who buys elsewhere.

The **paper stock book** is the oldest method and still extremely common. Every entry is a hand-written transcription, and transcription is where errors enter: a quantity of 40 becomes 14, a decimal point is misplaced, a product is written twice under two slightly different spellings. There is no automatic arithmetic, so the "total value of stock held" must be recomputed by hand each time it is wanted and is therefore rarely computed at all. Nothing can be searched quickly — finding every line restocked on a particular date means reading the whole book — and nothing alerts the shopkeeper that the stapler has fallen below five units. Because paper books are not backed up, a spill or a misplaced notebook destroys the entire record.

The **spreadsheet** is a substantial improvement and the most likely competitor to this application: it gives arithmetic for free, can be sorted and filtered, and can be saved and copied. It nevertheless has well-documented weaknesses for stock control (Richards, 2018). It is a free-form grid, so nothing prevents a user typing a negative quantity, a text string in a price column, or the same product code on two rows, and nothing detects it afterwards. Derived quantities such as `line total = unit price × quantity` are stored as literal values that silently become wrong when any input cell is edited. Sheets are easily overwritten or saved to the wrong version, and multi-user work is unsupported. Most importantly, a spreadsheet has no notion of a stock movement: the previous quantity is lost when a cell is replaced, so there is no audit trail explaining why the count changed from 40 to 37.

The third option is a **commercial warehouse or retail management package**. Such systems are capable and, in modern form, cloud-hosted with barcode scanning, point-of-sale integration, multi-site stock transfer and supplier automation (Richards, 2018). For the target user they are inappropriate on grounds of cost, complexity and infrastructure: they require a subscription, a network connection, training and usually hardware the shop does not have. They are also a poor fit for this coursework, whose object is to demonstrate the underlying data-structure and object-oriented techniques rather than to purchase a product.

A fourth, subtler problem applies to *all* of these approaches: **decisions are made without indicators**. "How much stock did we receive this week, and how much left the shelf?" is a question about flow, not level. Paper and spreadsheets record the level only; the flow is invisible, so a retailer cannot distinguish a product that is selling from one that was simply restocked.

## How the proposed system addresses these problems

The proposed Retail Inventory & Stock Management System addresses each limitation directly, and the mapping between problem and remedy is summarised in Table 1.

| # | Problem in existing systems | How the proposed system addresses it |
|:--|:---|:---|
| 1 | Transcription errors and duplicate entries | A product identifier is checked for uniqueness before insertion (`ValidationUtil.validateUniqueId`); duplicate product codes are rejected with a specific message. |
| 2 | No arithmetic, or stale derived values | `Product.totalStockValue` is a private derived field recomputed automatically inside `setUnitPrice` and `setQuantity`, so the total can never go stale. |
| 3 | No low-stock alerting | Each product carries a `reorderLevel`; `Product.isLowStock()` compares quantity with that level, and qualifying products are pushed onto a FIFO `LinkedList` reorder queue that is rendered on a dedicated screen. |
| 4 | No audit trail | Every change of quantity is written as an immutable `StockMovement` record before the quantity is altered, so the history of each product is reconstructable. |
| 5 | No usable reporting | The dashboard computes total records, total stock value, low-stock count and weekly/monthly KPIs directly from the movement log. |
| 6 | Records are hard to find | Binary search by product name and by restock date (`O(log n)` on sorted data) plus case-insensitive linear partial search across name, description and SKU. |
| 7 | Records are hard to order | Sorting in ascending and descending order on total stock value or restock date, implemented with `List.sort` (`O(n log n)`). |
| 8 | Invalid or nonsensical input accepted | A central `ValidationUtil` class rejects empty names, empty SKUs, negative prices, negative quantities, negative reorder levels, malformed dates and dates outside `2000-01-01` to "one year from today". |
| 9 | Unhandled errors crash the process | `NumberFormatException`, `DateTimeParseException` and `IOException` are caught and re-thrown as checked exceptions carrying user-facing messages; every dialog wraps its body in a catch-all handler. |
| 10 | Data lost when the program closes | Products, categories and movements are serialised to `data/inventory.dat` on every successful mutation and reloaded on start-up. |
| 11 | Commercial systems are too costly or complex | The system is a dependency-free Java desktop application that runs offline on an ordinary laptop. |

**Table 1** — Mapping between the limitations of existing systems and the implemented remedies.

## Scope, assumptions and constraints

The proposed system is deliberately bounded, and the boundaries are part of the problem definition rather than omissions. It is **single-user and offline**: there is no network layer, no database server and no concurrent-access control, because the target user is one person on one machine. The catalogue is held **in memory** as Java collections and mirrored to a single serialisation file, which suits hundreds of records but not millions. Products are identified by a user-typed code rather than a scanned barcode, because barcode hardware is outside the assumed budget. Only one warehouse location is modelled; multi-site transfer, supplier orders and point-of-sale integration are out of scope. Product creation is also deliberately routed through the movement log: a product added through the interface is created with quantity zero and its initial stock applied by an `ADD` movement, so stock is counted exactly once and the movement log always reconciles with the quantity on the shelf.

Finally, the system ships with five clearly-labelled demonstration products and five associated "Initial shipment" movements so that a first-time user sees a populated dashboard rather than an empty shell. This sample data is announced both in the source code and by an italic note on the dashboard, so that it can never be mistaken for the student's own recorded activity.

## Success criteria

The system will be judged a success if, and only if, the following statements are demonstrably true: the application launches and navigates between all screens; products can be created, read, updated and deleted with correct validation messages; binary and linear search return correct results; all four sort orders are reachable from the interface; a `REMOVE` movement can never drive a quantity below zero; the dashboard figures are derived exclusively from recorded movements; and the data survives a restart. Each of these statements is tested in Section 5.

# Wireframe and User Interface Design

## Approach to prototyping

A wireframe is a low-fidelity structural sketch: it fixes the position of the navigation, the data region and the control region of a screen, but says nothing about colour or typography. Two design rules governed the wireframes of this system. The first was **one region, one job**: every screen is a `JPanel` using `BorderLayout`, which forces exactly four zones — a title or navigation strip to the north, the primary data region in the centre, a control strip to the south and (where a secondary list is wanted) a supporting column to the east. The second rule was **everything that can grow must scroll**: tables, search results and the dashboard carousel are each placed inside a `JScrollPane`, so a wireframe never has to assume a maximum data size.

The application occupies a single top-level window, `MainFrame`, sized 1200 × 750 pixels. Screens are not separate windows; they are panels swapped by a `CardLayout`, which keeps the frame and title constant while the content changes, so the wireframe of the *window* is identical for every screen and only the centre panel differs. The wireframes below therefore describe the centre panel of that common window plus the modal dialogs that float above it. Because no fabricated images are permitted in this report, each wireframe is given first as a **textual layout specification** derived from the component tree in the source, and then as a placeholder in which the genuine prototype drawing must be inserted.

## Screen 1 — Home screen

The home screen is the entry card, shown automatically when `MainFrame` constructs. Its north zone holds a 26-point bold title; its centre zone holds a centred welcome label whose text `refresh()` rewrites with a live product count; its south zone holds a titled "Summary Statistics" border with three equal-width cards (Total Products, Total Stock Value, Low Stock Items). Its west zone holds a vertical `GridLayout(6,1)` navigation column of six buttons: *Admin Dashboard*, *Manage Products*, *Add Product*, *Record Stock Movement*, *Low-Stock Reorder Queue* and *Search & Sort*. *Add Product* and *Record Stock Movement* open modal dialogs; the other four call `frame.showCard(...)`.

[SCREENSHOT PLACEHOLDER — Figure 1: Home screen wireframe / prototype sketch]

[Insert genuine screenshot here]

[Explanation of what the screenshot should demonstrate: the structural sketch of the Home screen: header across the top, welcome sentence in the centre, three summary cards along the bottom and the six-button navigation column on the left, matching `HomeScreen.java`. A hand-drawn or design-tool sketch; not a screenshot of the running program.]

## Screen 2 — Admin Dashboard

The dashboard is the information-densest screen and the one the brief allocates the highest marks to. Its north zone carries the title and an italic note disclosing that five sample products are preloaded on first run; immediately below sits a four-column "Key Statistics" row (Total Products, Total Stock Value, Low Stock Items, Recently Added). The centre splits longitudinally: the left column holds a horizontally scrolling **Recently Added Products carousel** (170 pixels tall, one 190 × 140 card per queued product showing name, SKU, category, quantity, value and restock date) with a **Recent Stock Movements table** of the last fifteen movements beneath it; the east column holds two stacked KPI cards, "This Week" and "This Month", each with Units Added, Units Removed and Movement Count. The south zone holds a single *Refresh Data* button.

[SCREENSHOT PLACEHOLDER — Figure 2: Admin Dashboard wireframe / prototype sketch]

[Insert genuine screenshot here]

[Explanation of what the screenshot should demonstrate: the planned dashboard hierarchy: statistics strip, horizontal carousel band, movements table, two KPI cards on the right and refresh button, so it can be compared with the genuine dashboard capture.]

## Screen 3 — Product records (CRUD)

The product list is the workhorse screen. The centre is a single `JTable` with ten columns — ID, Product Name, SKU, Category, Qty, Reorder Lvl, Unit Price, Total Value, Restock Date and Low Stock — inside a scroll pane with `AUTO_RESIZE_OFF` so wide content scrolls horizontally rather than being squeezed. The south control strip holds five buttons in a left-aligned flow: *Add Product*, *Edit Selected*, *Delete Selected*, *Refresh* and *Dashboard*. The first two selection-based buttons refuse to act, with a message box, when no row is selected; deletion additionally requires confirmation because it removes the product *and all of its movements*.

[SCREENSHOT PLACEHOLDER — Figure 3: Product records screen wireframe / prototype sketch]

[Insert genuine screenshot here]

[Explanation of what the screenshot should demonstrate: the ten-column product table region with the five-button control strip beneath it and the Low Stock flag column.]

## Screens 4 and 5 — Add / Edit product and stock movement dialogs

Both product dialogs are modal `JDialog`s of 520 × 480 pixels that block the parent frame until dismissed, which guarantees that a partially-entered record can never be observed by the model. The body is a `GridLayout(0,2)` form of nine label/field pairs in a fixed order: Product ID (read-only in the edit dialog, because the identifier is immutable), Product Name, Description, SKU, Category (a `JComboBox` populated from `manager.getCategories()`), Unit Price, Quantity, Reorder Level and Restock Date. Mandatory fields are marked with an asterisk in the label itself, and the constraints are written into the label — "Unit Price \* (>=0)", "Restock Date \* (YYYY-MM-DD)". The south strip holds *Cancel* and *Save*.

The stock movement dialog is smaller, 520 × 360, and contains five rows: Product (a combo box rebuilt from the live catalogue), Movement Type (a combo box over the `StockMovement.Type` enumeration), Quantity, Date and Reason. Its quantity field is pre-filled with `1` and its date with today's ISO date.

[SCREENSHOT PLACEHOLDER — Figure 4: Add / Edit product dialog wireframe / prototype sketch]

[Insert genuine screenshot here]

[Explanation of what the screenshot should demonstrate: the nine-row labelled form grid, the asterisked mandatory fields, the category drop-down and the Cancel/Save pair.]

[SCREENSHOT PLACEHOLDER — Figure 5: Record Stock Movement dialog wireframe / prototype sketch]

[Insert genuine screenshot here]

[Explanation of what the screenshot should demonstrate: the five-row movement form with the ADD/REMOVE/ADJUST type selector, the control that exposes the insufficient-stock validation discussed in Section 7.]

## Screen 6 — Search & Sort

The search and sort screen is the screen that was redesigned twice during development (Section 7.2). Its final wireframe has three stacked rows inside the centre region: **row one** holds three bordered search panels laid out with a wrapping `FlowLayout` — *Binary Search — Product Name*, *Binary Search — Restock Date* and *Linear Search — Partial Match*; **row two** holds the *Sort Products* panel with a 2 × 2 grid of buttons, `Value ▲`, `Value ▼`, `Date ▲`, `Date ▼`; **row three** is the results table with columns ID, Product Name, SKU, Category, Qty, Total Value and Restock Date. Each search panel carries an italic complexity note ("O(log n)" for the binary panels, "O(n)" for the linear panel), which serves as an in-application statement of the algorithm being used. The whole of rows one and two are placed inside a vertically-scrolling pane of preferred height 230 pixels, so the sort buttons remain reachable even on a short window.

[SCREENSHOT PLACEHOLDER — Figure 6: Search & Sort screen wireframe / prototype sketch]

[Insert genuine screenshot here]

[Explanation of what the screenshot should demonstrate: the three search panels wrapping in the top row, the separate sort panel with four buttons, and the results table beneath - the layout the two redesign commits achieved.]

## Screen 7 — Low-Stock Reorder Queue

The reorder queue is a single-table screen with a title, an explanatory note ("Products with quantity <= reorderLevel are queued here in the order they were detected"), an eight-column table (Position, ID, Product Name, SKU, Category, Qty, Reorder Lvl, Restock Date) and two buttons, *Refresh* and *Dashboard*. The Position column exists to make the FIFO ordering of the underlying `LinkedList` visible to the user rather than merely asserted in the code.

[SCREENSHOT PLACEHOLDER — Figure 7: Low-Stock Reorder Queue wireframe / prototype sketch]

[Insert genuine screenshot here]

[Explanation of what the screenshot should demonstrate: the queue table with an explicit position column, so the FIFO ordering of low-stock products can be seen rather than assumed.]

## Screen 8 — Running application

Finally, the wireframes must be shown alongside the real thing. Figure 8 is where the genuine, unedited capture of the running application belongs — the proof that the wireframes were honoured.

[SCREENSHOT PLACEHOLDER — Figure 8: Genuine screenshot of the running application (Home screen)]

[Insert genuine screenshot here]

[Explanation of what the screenshot should demonstrate: the application actually running, showing the Home screen with its welcome text, summary statistics and navigation buttons, so Figure 1 and Figure 8 can be compared directly.]

## Deliberate omissions

Three screens that the brief mentions only as examples are **not** present, and the omission is a design decision rather than an oversight. There is no **login screen**, because the brief's requirement list asks for validation of *record* input rather than for authentication, and a login form in a single-user offline application would be decorative rather than protective. There is no separate **reports screen**, because reporting is delivered by the dashboard's KPI cards and movements table, which are computed from genuine data rather than from a print layout. There is no separate **category management screen**: categories are auto-created when a product that references a new category is saved, and although `InventoryController.addCategory(String)` and `removeCategory(String)` exist and are exercised at model level, no button currently exposes them — this is recorded as a limitation in Section 7.7. *\[If the module leader expects an authentication screen, this decision must be discussed and confirmed before submission.\]*

# Java Classes and Methods Explanation

## Architectural overview

The system is organised into four packages under the root package `com.inventory`, and the package boundaries are the architectural boundaries: `model` holds the data entities and the class that owns the collections, `controller` holds a single coordinating class, `view` holds the Swing windows, panels and dialogs, and `util` holds four stateless helper classes for validation, exception translation, date formatting and file persistence. `com.inventory.Main` is the entry point and `com.inventory.test` holds the executable test harness. The complete source tree is 21 Java files totalling 2,411 lines.

The Model-View-Controller pattern is implemented strictly. The **model** (`InventoryManager` plus the entities) knows nothing about Swing: it imports `java.util` and `java.io` only, which is what allows `TestDriver` to exercise the entire business logic without opening a window. The **view** classes never touch a collection directly; each calls `controller.*` and receives an unmodifiable copy through `getAllProducts()`, `getReorderQueue()` and `getMovements()`. The **controller** is the only class that performs validation and the only class both layers depend on. Data flows back through a small observer mechanism: `MainFrame` declares a `Refreshable` interface, every screen implements it, `registerRefreshable(...)` collects the panels at construction, and `refreshViews()` walks the list calling `refresh()` after any successful mutation — the mechanism that makes the dashboard "real-time" in the sense the brief requires.

**Table 2** lists every class in the system with its one-line responsibility.

| Class | Package | Kind | Responsibility |
|:---|:---|:---|:---|
| `Main` | `com.inventory` | Entry point | Bootstraps the MVC triple on the Swing event-dispatch thread |
| `InventoryManager` | `model` | Model / aggregate root | Owns all six collections; CRUD, search, sort, KPI, serialisation |
| `Product` | `model` | Entity | Immutable identity plus mutable attributes and a derived stock value |
| `ProductCategory` | `model` | Value object | Case-insensitive category name with duplicate prevention |
| `StockMovement` | `model` | Entity (immutable) | Append-only record of one ADD, REMOVE or ADJUST event |
| `InventoryManager.KpiSummary` | `model` | DTO | Four public counters returned by KPI queries |
| `InventoryController` | `controller` | Controller | Validation, CRUD orchestration, search/sort/KPI delegation |
| `MainFrame` | `view` | `JFrame` | CardLayout navigation, refresh registry, shared controller reference |
| `HomeScreen` | `view` | `JPanel` | Welcome text, three summary statistics, six navigation buttons |
| `DashboardScreen` | `view` | `JPanel` | Statistics strip, carousel, movements table, weekly/monthly KPI cards |
| `ProductListScreen` | `view` | `JPanel` | Ten-column product table and Add/Edit/Delete/Refresh controls |
| `SearchScreen` | `view` | `JPanel` | Three search panels, four sort buttons, results table |
| `SortScreen` | `view` | `JPanel` | Combo-box sort by field and order (secondary sorting surface) |
| `ReorderQueueScreen` | `view` | `JPanel` | Position-ordered view of the FIFO low-stock queue |
| `AddProductForm` | `view` | `JDialog` | Nine-field validated product creation form |
| `EditProductForm` | `view` | `JDialog` | Nine-field validated product update form, ID locked |
| `StockMovementForm` | `view` | `JDialog` | Five-row ADD/REMOVE/ADJUST recording form |
| `ValidationUtil` | `util` | Static helper | All field-level validation rules and `ValidationException` |
| `ExceptionUtil` | `util` | Static helper | Numeric parsing and `IOException` message translation |
| `PersistenceManager` | `util` | Service | Wraps serialisation and converts low-level errors to `PersistenceException` |
| `DateUtil` | `util` | Static helper | ISO input parsing and `dd MMM yyyy` display formatting |

**Table 2** — Complete class inventory derived from `src/com/inventory/`.

## UML class diagram

Figure 9 is the UML class diagram of the system. It was produced from `report/CLASS_DIAGRAM.puml`, which was written by reading every source file rather than by reverse-engineering a proposal; each attribute, operation and association in it corresponds to a line of the current code base. Render it with any PlantUML processor (`java -jar plantuml.jar report/CLASS_DIAGRAM.puml`) and insert the resulting image below.

[SCREENSHOT PLACEHOLDER — Figure 9: UML class diagram rendered from report/CLASS_DIAGRAM.puml]

[Insert genuine screenshot here]

[Explanation of what the screenshot should demonstrate: the twenty-one classes grouped into four packages, the composition of `InventoryManager` over the six collections, the associations from `Product` to `ProductCategory` and `StockMovement`, and the `Refreshable` realisation by the six screens.]

The relationships, stated formally: `Product` *composes* exactly one `ProductCategory` and *is associated with* zero or more `StockMovement` records; `InventoryManager` *aggregates* the product list, the category list and the movement list; `InventoryController` *is associated with* one `InventoryManager` and one `PersistenceManager`; `MainFrame` *holds* one controller and *navigates between* the six screen panels; the three dialogs *depend on* the controller; and `Main` *creates* the manager, the controller and the frame.

## Model classes

### Product

**Purpose.** `Product` is the domain entity — the equivalent of the brief's *Expense* record — and the single most-visited class in the system.

**Attributes.** Ten fields: `final String id` (the immutable unique key, which is also the basis of `equals` and `hashCode`), `productName`, `description`, `sku`, `ProductCategory category`, `double unitPrice`, `int quantity`, `int reorderLevel`, `LocalDate restockDate`, and `double totalStockValue`. The last field is *derived*: it is never assigned by a caller and exists as a cached value so that sorting and display do not recompute it a million times.

**Methods and logic.** The constructor takes nine arguments and immediately calls `recomputeTotalStockValue()`. Both mutators that can change the derived value call it again, which is the design's central defence against stale data:

```java
public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; recomputeTotalStockValue(); }
public void setQuantity(int quantity) { this.quantity = quantity; recomputeTotalStockValue(); }

/** Recompute the derived total stock value (amount equivalent). */
private void recomputeTotalStockValue() {
    this.totalStockValue = unitPrice * quantity;
}
```

`isLowStock()` encodes the business rule for replenishment in one line, using "at or below" so that a product exactly at its reorder level is already queued:

```java
public boolean isLowStock() {
    return quantity <= reorderLevel;
}
```

`equals` and `hashCode` are overridden to use only `id`, which is what allows `LinkedList.remove(p)`, `recentlyAdded.remove(p)` and `List.indexOf` to work on value identity rather than object identity. `toString()` produces a human-readable summary used by the stock-movement combo box, and `toCsvLine()` / `fromCsvLine(String)` provide a pipe-delimited text representation. **These two CSV methods are present but are not called anywhere in the running application**; persistence is implemented with serialisation (Section 4.3), so they are retained as dead code and are noted honestly in Section 7.7.

### ProductCategory

**Purpose.** A small value object standing in for the brief's *Category*.

**Attributes.** One field, `String name`, normalised to an empty string for `null` input and trimmed on assignment.

**Methods and logic.** `equals` compares names **case-insensitively** and `hashCode` lower-cases the name before hashing, so "Electronics" and "electronics" are the same category. This override is the enforcement point for the brief's "no duplicate categories" requirement: `InventoryManager.addCategory` loops over the existing list and returns `false` the moment `c.equals(category)` is true.

### StockMovement

**Purpose.** An append-only record of one genuine change in stock, and the sole source of the dashboard's KPI figures.

**Attributes.** Six `final` fields: `movementId`, `productId`, `Type type`, `int quantityChanged`, `LocalDate date` and `String reason`. The nested enumeration `Type { ADD, REMOVE, ADJUST }` makes the movement type a compile-time-safe value rather than a string that can be misspelt.

**Methods and logic.** The constructor applies `Math.abs(quantityChanged)`, so a movement always reports the magnitude of the change regardless of how the caller computed it. `equals`/`hashCode` are keyed on `movementId`. There are no setters at all: once written, a movement cannot be altered, which is what makes the movement log an audit trail.

### InventoryManager

**Purpose.** The aggregate root. It owns every collection, implements every business operation, and is `Serializable`.

**Attributes — the six collections and why each was chosen.**

```java
private final List<Product> products = new ArrayList<>();
private final LinkedList<Product> reorderQueue = new LinkedList<>();
private final Queue<Product> recentlyAdded = new LinkedList<>();
private final Stack<Product> adjustmentHistory = new Stack<>();
private final List<ProductCategory> categories = new ArrayList<>();
private final List<StockMovement> movements = new ArrayList<>();
```

`products` is an `ArrayList` because the catalogue is the master sequence: it is appended to, indexed positionally by the table views, and copied and sorted for searching — the random-access contract of `ArrayList` (`O(1)` `get`) is exactly what the binary-search copy needs. `reorderQueue` is a `LinkedList` used as a **FIFO queue** — `addLast` on the way in, `remove` on the way out — so that the products that fell into low stock earliest appear first in the replenishment list. `recentlyAdded` is declared as `Queue<Product>` and backed by a `LinkedList`, and it is bounded: `offer` appends and `poll` evicts once `MAX_RECENTLY_ADDED` (10) is exceeded, which is a genuine ring-buffer discipline. `adjustmentHistory` is a `Stack<Product>` — a LIFO structure — into which `updateProduct` pushes every saved revision, giving an undo-style history of the most recent edit first. `categories` and `movements` are `ArrayList`s because they are appended and iterated, never indexed randomly for search.

**Key methods and their logic.**

`addProduct` performs duplicate-ID prevention by linear scan, then synchronises the three derived structures — the category set, the reorder queue and the recently-added queue — in one place:

```java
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
```

`deleteProduct` uses an explicit `Iterator` — the only safe way to remove from a list during iteration — and then purges the product from every other structure, including all of its movements, so no orphan records survive.

`recordMovement` is the most important method in the system and is reproduced here in full because its guard clause is the corrective action for the defect analysed in Section 7.3:

```java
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
```

The ordering is the point: the guard executes **before** the movement is appended and **before** the quantity is written, so a rejected request leaves the system exactly as it found it. `ADJUST` sets an absolute quantity rather than applying a delta, which is what a physical stock count does.

The queue is maintained by a single private routine that is invoked from add, update, move and delete, so the queue can never drift out of step with the catalogue:

```java
private void updateReorderQueue(Product p) {
    reorderQueue.remove(p);
    if (p.isLowStock()) {
        reorderQueue.addLast(p);
    }
}
```

`sort` delegates to `List.sort` with a comparator built from an enumeration, then reverses that comparator for descending order — one implementation, four sort orders:

```java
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
```

The `thenComparing(productName)` tie-breaker matters: two products with the same restock date are still placed in a deterministic, repeatable order.

The **binary search by name** sorts a private copy of the catalogue case-insensitively first, then runs the classical halving loop with an explicit lowercase key comparison:

```java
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
```

Sorting a copy rather than mutating the catalogue is a deliberate correctness choice: a search must never change the order in which the user is viewing their data. The same pattern is used for `binarySearchByDate`, which sorts by date and then name. Because plain binary search returns only *one* of several equal keys, the companion method `findAllByDate` locates a seed match by binary search and then expands left and right while the dates still match, which is how duplicate dates are handled correctly.

**Linear search** is the partial-match counterpart, scanning the whole catalogue and testing three fields:

```java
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
```

**KPI computation.** `computeKpi(start, end)` walks the movement log once, discards movements outside the inclusive date range, and accumulates `unitsAdded`, `unitsRemoved` and `movementCount`; a `HashSet<String>` of product identifiers yields `productsAdded`. `computeWeeklyKpi(weekStart)` spans seven days and `computeMonthlyKpi(year, month)` spans the first to the last day of the month. There is no revenue, no sales and no forecast anywhere in this code: the figures are counts of events that were actually recorded.

**Persistence inside the model.** `saveToFile` writes three objects — the product list, the category list and the movement list — through an `ObjectOutputStream`; `loadFromFile` reads them back, replaces the live collections, and calls `rebuildDerivedCollections()` to re-derive the reorder queue and to refill the recently-added queue from the ten most recent restock dates.

### KpiSummary, SortField and SortOrder

`KpiSummary` is a plain data-transfer object with four public `int` fields, returned by every KPI query. `SortField { TOTAL_STOCK_VALUE, RESTOCK_DATE }` and `SortOrder { ASC, DESC }` are nested enumerations that make the `sort` signature self-documenting and prevent boolean-parameter ambiguity at every call site.

## Controller class

### InventoryController

**Purpose.** The single mediator between the model and the Swing views. It is the only class that both layers depend on.

**Attributes.** Two `final` fields: `manager` (the model) and `persistence` (a `PersistenceManager` bound to `data/inventory.dat`).

**Methods and logic.** `initialize()` is the start-up routine and demonstrates defensive design: it attempts `persistence.load(manager)`; if that throws `PersistenceException` — because the file is absent on first run, or because it is corrupt — it falls back to `manager.loadSampleData()` instead of terminating, and it also loads sample data whenever the catalogue comes back empty. `save()` is a one-line delegate that rethrows `PersistenceException` to the caller.

`addProduct(...)` is a nine-argument method that accepts **strings** from the view and performs the entire validation pipeline before it creates anything:

```java
ValidationUtil.validateProductName(productName);
ValidationUtil.validateSku(sku);
ValidationUtil.validateUnitPrice(unitPriceStr);
ValidationUtil.validateQuantity(quantityStr);
ValidationUtil.validateReorderLevel(reorderLevelStr);
LocalDate date = ValidationUtil.validateDate(dateStr);
ValidationUtil.validateUniqueId(id, manager);
```

Only after all seven checks pass does it parse the values and construct the object. Note the careful construction logic: the product is created with **quantity zero**, and the initial quantity is then applied by an `ADD` movement:

```java
// Create product with quantity 0; the initial stock is applied through
// recordMovement(ADD) so stock is counted exactly once (no double counting).
Product p = new Product(id, productName.trim(), description.trim(), sku.trim(),
        category, unitPrice, 0, reorderLevel, date);
boolean ok = manager.addProduct(p);
if (ok) {
    recordMovement("MV-" + id, id, StockMovement.Type.ADD, quantity, date, "Initial stock added");
}
```

This is a subtle but important design decision: it guarantees that the sum of `ADD` movements minus the sum of `REMOVE` movements always equals the quantity on the shelf, so the KPI cards and the product table can never disagree.

`updateProduct(...)` runs the same validation pipeline (minus the unique-ID check, because the ID cannot change), looks the product up first to produce a precise "Product not found" message, and then hands a freshly constructed replacement object to `manager.updateProduct`, which pushes it onto the adjustment-history stack. The remaining controller methods — `deleteProduct`, `findProduct`, `getAllProducts`, `productCount`, `totalStockValue`, `lowStockCount`, `recordMovement`, `getReorderQueue`, `getMovements`, `getRecentlyAdded`, `binarySearchByName`, `binarySearchByDate`, `linearSearch`, `searchByDate`, `sort`, `getSortedCopy`, `computeWeeklyKpi` and `computeMonthlyKpi` — are thin, single-purpose delegates. Thinness here is intentional: it means the views have exactly one dependency to test against, and the model remains independently testable. A nested class `ControllerException` is declared but never thrown; it is retained as documented dead code.

## View classes

### MainFrame

**Purpose.** The root `JFrame` and the application's navigation shell.

**Attributes.** The controller, a `CardLayout`, a `JPanel` hosting that layout, a `List<Refreshable>` registry, and eight public `String` constants naming the cards (`HOME`, `DASHBOARD`, `PRODUCT_LIST`, `ADD_PRODUCT`, `EDIT_PRODUCT`, `SEARCH`, `SORT`, `REORDER`).

**Logic.** The constructor sets the title, the `EXIT_ON_CLOSE` policy, the 1200 × 750 size, centres the window, gives the card panel a 10-pixel empty border, constructs the six screens, registers them as cards and as refreshables, and then calls `showCard(HOME)`. Two methods carry the design:

```java
public void refreshViews() {
    for (Refreshable r : refreshables) {
        r.refresh();
    }
}

public void showCard(String name) {
    cardLayout.show(cardPanel, name);
    refreshViews();
}
```

`refreshViews()` is the observer broadcast: any screen that has just changed the model calls it, and every screen repaints from the model. `showCard` refreshes on navigation as well, so no screen can ever display stale data. The nested `interface Refreshable { void refresh(); }` is the contract that makes this possible.

### HomeScreen, DashboardScreen, ProductListScreen, SearchScreen, SortScreen, ReorderQueueScreen

Each is a `JPanel implements MainFrame.Refreshable` with a `BorderLayout` and a titled or empty border. **HomeScreen** holds the three summary labels and six navigation buttons; its `refresh()` rewrites the welcome sentence with the live count. **DashboardScreen** is the largest view (222 lines): a private `stat(label, value)` factory builds the four statistic cards and returns the *value* label for later update; the carousel is a `BoxLayout.X_AXIS` panel in a horizontal scroll pane; a `DefaultTableModel` holds the last fifteen movements; and `refresh()` recomputes the weekly KPI from the locale's first day of week and the monthly KPI from the current year and month, then writes all six numbers to their labels. **ProductListScreen** fills a ten-column table and implements `editSelected()` and `deleteSelected()`, both of which refuse to act when no row is selected, deletion asking for confirmation with a message naming the product and stating that its movements will also go. **SearchScreen** owns three text fields, three private panel factories, the `sortPanel()` factory with its four buttons, and `showResult(List<Product>, String)`, which repopulates the result table and sets the italic status line; every `applySort` call routes to `controller.sort(...)`, so no sorting logic is duplicated in the view. **SortScreen** offers the same four orders through two combo boxes plus a "Refresh (Original Order)" button whose label is misleading, because `getAllProducts()` returns the catalogue in its *current* order rather than insertion order — recorded as a usability defect in Section 7.7. **ReorderQueueScreen** renders the queue with an explicit 1-based Position column and, when the queue is empty, inserts a single "No low-stock items" placeholder row.

### AddProductForm, EditProductForm, StockMovementForm

All three extend `JDialog`, are constructed with `super(frame, title, true)` (modal), are sized to their content and positioned relative to the parent frame. They share an identical structure: a `GridLayout(0,2,8,8)` body of label/field pairs, and a south button strip with *Cancel* (which simply calls `dispose()`) and *Save*. All three follow the same exception discipline:

```java
} catch (ValidationUtil.ValidationException e) {
    JOptionPane.showMessageDialog(this, "Validation error: " + e.getMessage(),
            "Invalid Input", JOptionPane.ERROR_MESSAGE);
} catch (Exception e) {
    JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
            "Error", JOptionPane.ERROR_MESSAGE);
}
```

`AddProductForm.save()` validates all seven fields plus the unique ID, calls `controller.addProduct(...)`, and on success calls `controller.save()` to persist, shows "Product added successfully.", calls `frame.refreshViews()` and disposes. `EditProductForm` differs in three ways: the ID field is set non-editable, no unique-ID check is performed, and a persistence failure is caught separately so the user is told "Saved but failed to persist" rather than losing the edit silently. `StockMovementForm` adds its own rule on top of `ValidationUtil.validateQuantity`: quantity must be strictly greater than zero, because a movement of zero is meaningless. It generates a unique movement identifier of the form `MOV-<productId>-<epochMillis>` and rebuilds its own product combo box after every successful save.

## Utility classes

**ValidationUtil** is the enforcement point for the brief's validation rules and contains eight static methods, each of which throws the nested checked `ValidationUtil.ValidationException` with a message written for a non-programmer. `validateDate` is the most interesting:

```java
public static LocalDate validateDate(String dateStr) throws ValidationException {
    if (dateStr == null || dateStr.trim().isEmpty()) {
        throw new ValidationException("Restock date cannot be empty. Enter a date (YYYY-MM-DD).");
    }
    try {
        LocalDate date = LocalDate.parse(dateStr.trim(), DateTimeFormatter.ISO_DATE);
        LocalDate min = LocalDate.of(2000, 1, 1);
        LocalDate max = LocalDate.now().plusYears(1);
        if (date.isBefore(min) || date.isAfter(max)) {
            throw new ValidationException("Date out of range. Enter a date between 2000-01-01 and " +
                    max + ".");
        }
        return date;
    } catch (DateTimeParseException e) {
        throw new ValidationException("Invalid date format. Use YYYY-MM-DD (e.g. 2026-11-10).");
    }
}
```

The method therefore handles the *empty*, the *malformed* and the *plausible-but-absurd* cases separately, each with its own message — exactly what the brief means by "if characters are entered in the year field, the system should notify the user". `validateProductName` rejects blanks and names longer than 100 characters; `validateUnitPrice`, `validateQuantity` and `validateReorderLevel` reject empty, non-numeric and negative input; `validateCategory` rejects blank and duplicate names case-insensitively; `validateUniqueId` rejects an identifier already in use.

**ExceptionUtil** converts `NumberFormatException` into a `ValidationException` carrying an example value ("Enter a numeric value (e.g. 15.99)") and translates any `IOException` into a sentence beginning "File operation failed:". Its `parseDouble`/`parseInt` helpers are invoked by `TestDriver` (test T17) rather than by the dialogs.

**PersistenceManager** is the file gateway. `load` treats a missing file as normal first-run behaviour and returns silently; `save` and `load` both convert `IOException` and `ClassNotFoundException` into the checked `PersistenceManager.PersistenceException`, which `InventoryController.initialize()` catches in order to fall back to sample data instead of crashing.

**DateUtil** centralises the two date formats used by the UI: `DateTimeFormatter.ISO_DATE` for text fields and `dd MMM yyyy` for display labels.

### Main

`Main.main` runs entirely inside `SwingUtilities.invokeLater`, which is the correct way to construct Swing components — they must be created on the event-dispatch thread. It sets the cross-platform look and feel inside a try/catch that silently keeps the default if that fails, constructs the `InventoryManager`, the `InventoryController` bound to `data/inventory.dat`, and the `MainFrame`, calls `controller.initialize()` *after* the frame exists so that the first `refresh()` sees loaded data, and finally makes the frame visible.

## Algorithmic complexity of the principal operations

All figures below are derived by inspection of the code; no empirical benchmark was executed for this coursework, and benchmarking is therefore recommended as future work in Section 8.

| Operation | Structure | Complexity | Note |
|:---|:---|:---|:---|
| `findProduct(id)` | `ArrayList` scan | `O(n)` | Called before every update and delete |
| `addProduct` duplicate check | `ArrayList` scan | `O(n)` | Runs once per insertion |
| `binarySearchByName` | sorted copy + halving | `O(n log n)` overall | `O(log n)` search after `O(n log n)` sort of a copy |
| `binarySearchByDate` | sorted copy + halving | `O(n log n)` overall | Same pattern |
| `findAllByDate` | binary search + neighbour expansion | `O(n log n) + O(k)` | `indexOf` is `O(n)`; `ArrayList.add(0, …)` shifts, so worst case `O(k·n)` |
| `linearSearch` | full scan, 3 fields | `O(n·m)` | `m` = average field length; `String.contains` is `O(m)` |
| `sort(...)` | `List.sort` (TimSort) | `O(n log n)` | `O(n)` extra space; stable |
| `computeKpi` | movement scan | `O(t)` | `t` = number of movements in range |
| `updateReorderQueue` | `LinkedList.remove` | `O(q)` | `q` = current queue length |
| `saveToFile` / `loadFromFile` | serialisation | `O(n + t)` | Linear in records written |
| `refreshViews()` | registry walk | `O(s)` | `s` = six screens, each of which re-reads the model |

**Table 3** — Asymptotic cost of the principal operations (derived from code inspection).

# Test Cases

## Testing strategy

Testing was split into two deliberately separated streams, because an automated result that a machine printed is evidence of a different kind from an observation a person made while clicking through a window.

**Stream A — automated backend tests.** `src/com/inventory/test/TestDriver.java` is a plain-Java harness (no JUnit dependency, because the project ships with no external library) that constructs a real `InventoryManager` and a real `InventoryController`, performs a sequence of operations and asserts a boolean after each one through a `check(id, description, condition)` helper that prints `[PASS]` or `[FAIL]` and increments one of two counters; at the end it prints the totals and calls `System.exit(1)` if anything failed, so it can be scripted. The harness deletes its scratch data file (`test_inventory.dat`) before and after the run, leaving no residue. **The harness was compiled and executed again while preparing this report; the output was 33 PASSED, 0 FAILED.** Each of the 33 assertions is listed in Table 4.

**Stream B — manual graphical-interface tests.** Dialogs, buttons, tables, message boxes and window navigation cannot be asserted by `TestDriver`, because it never creates a window. Those behaviours were therefore covered by the checklist in `evidence/MANUAL_TEST_CHECKLIST.md`, which instructs the tester to mark an item only after personally observing it. The results in Table 5 are those reported by the student's own manual testing records. *They are not machine-verified and should be re-confirmed immediately before submission; where a row could not be re-observed, the status cell must be changed rather than assumed.*

Both streams are necessary because the brief asks for functional, validation and exception-handling testing: the first is covered mainly by Stream A, the third entirely by Stream A, and the second by both — a validation rule can be proven to throw the right exception programmatically, but only looking at the screen proves that it *displays* the right message.

## Stream A — automated test results

**Table 4** — Automated test cases executed by `com.inventory.test.TestDriver` (result: **33 PASSED, 0 FAILED**).

| Test Case ID | Test Description | Input Data | Expected Output | Actual Output | Status |
|:---|:---|:---|:---|:---|:---|
| T1 | Add product and count | T001 "Wireless Mouse", price 15.99, qty 40, reorder 10, date 2026-10-25 | `addProduct` true; `productCount()==1` | true; 1 | Pass |
| T2 | Read product by ID | id T001 | Product with name "Wireless Mouse" | Non-null; name matches | Pass |
| T3 | Total stock value | price 15.99, qty 40 | 639.60 (±0.001) | 639.60 | Pass |
| T4 | Update product | T001 → name "Wireless Mouse Pro", price 19.99, qty 50 | All three fields updated | All updated | Pass |
| T5 | Low-stock detection + queue | T002 qty 5, reorder 5 | `lowStockCount()==1`; queue holds T002 | 1; T002 queued | Pass |
| T6 | Delete product | id T002 | Removed; count 1; queue empty | As expected | Pass |
| T7 | Binary search by name (sorted) | "24-inch Monitor" | Product T004 | T004 | Pass |
| T7b | Binary search — not found | "Nonexistent" | `null` | `null` | Pass |
| T8 | Binary search by date incl. duplicates | 2026-11-05 (shared by two products) | 2 products | 2 | Pass |
| T9 | Linear search partial match (name/SKU) | "cable" | Exactly the SKU-3 product | 1 result, SKU-3 | Pass |
| T9b | Linear search partial match (description) | "mouse" | At least one product | ≥1 | Pass |
| T10 | Search by date (exact) | 2026-11-05 | 2 products | 2 | Pass |
| T11 | Sort ascending by total stock value | Unsorted catalogue | Values non-decreasing | Non-decreasing | Pass |
| T12 | Sort descending by restock date | Unsorted catalogue | Dates non-increasing | Non-increasing | Pass |
| T13 | Empty product name rejected | name "   " | `ValidationException` | Thrown | Pass |
| T14 | Negative unit price rejected | price "-5.00" | `ValidationException` | Thrown | Pass |
| T15 | Invalid date rejected | date "not-a-date" | `ValidationException` | Thrown | Pass |
| T16 | Duplicate category prevented | `addCategory("Electronics")` twice | One "Electronics" only | Count 1 | Pass |
| T17 | `NumberFormatException` wrapped | `ExceptionUtil.parseDouble("abc","price")` | Friendly `ValidationException` | Thrown | Pass |
| T18 | Persistence save & load | Save to `test_inventory.dat`, reload | Same count; T001 present | Preserved | Pass |
| T19 | Recently-added queue | After reload | Queue non-empty | Non-empty | Pass |
| T20 | Adjustment-history stack | After an update | LIFO stack available | Non-null | Pass |
| T21 | Empty dataset — product count | New `InventoryManager` | `productCount()==0` | 0 | Pass |
| T21b | Empty dataset — binary search | `binarySearchByName("x")` | `null` | `null` | Pass |
| T21c | Empty dataset — linear search | `linearSearch("x")` | Empty list | Empty list | Pass |
| T21d | Empty dataset — total value | `totalStockValue()` | 0.0 (±0.001) | 0.0 | Pass |
| T22 | Boundary: qty 0, price 0, reorder 0 | All zeros | `isLowStock()` true; value 0.0 | true; 0.0 | Pass |
| T23 | KPIs from genuine movements | ADD 10, REMOVE 3 on T001; week from 2026-11-16 | added 10, removed 3, count 2 | 10, 3, 2 | Pass |
| T24 | Persistence after movements | Save, reload | Products and ≥2 movements preserved | Preserved | Pass |
| T25 | REMOVE less than available | T007 qty 20, REMOVE 7 | Qty 13; movement MV-T25 recorded | 13; recorded | Pass |
| T26 | REMOVE exactly available | T007 qty 13, REMOVE 13 | Qty 0; movement MV-T26 recorded | 0; recorded | Pass |
| T27 | REMOVE more than available rejected | T007 qty 0, REMOVE 1 | `IllegalArgumentException` "Insufficient stock"; qty unchanged 0 | Thrown; 0 | Pass |
| T28 | Rejected movement not written | Inspect movements for MV-T27 | Movement absent | Absent | Pass |

Notes on execution. T25–T28 were added together with the corrective change described in Section 7.3 and are the tests that prove the defect is closed. T21, T21b, T21c and T21d are the empty-dataset group required by good boundary practice: every algorithm must be correct on a zero-length input, which is precisely where a halving loop with `high = size - 1 = -1` can go wrong. T22 pins the boundary definition of low stock at `quantity == reorderLevel`, so a future change to `<` instead of `<=` would be caught immediately.

[SCREENSHOT PLACEHOLDER — Figure 10: TestDriver console output showing all 33 PASS lines and the "33 PASSED, 0 FAILED" summary]

[Insert genuine screenshot here]

[Explanation of what the screenshot should demonstrate: a console showing the real run of `TestDriver`: the header, all 33 `[PASS]` lines and the final `RESULTS: 33 PASSED, 0 FAILED` banner.]` lines with their identifiers, and the final `RESULTS: 33 PASSED, 0 FAILED` banner.]

**Test-category coverage.** Functional testing: T1–T12, T18–T20, T23–T26 (CRUD, search, sort, persistence, queues, movements). Validation testing: T13–T16, T22, T27. Exception-handling testing: T15, T17, T27. Boundary and empty-input testing: T21–T22, T26.

## Stream B — manually executed graphical-interface tests

**Table 5** — Manual GUI tests (performed by the student; not machine-verified).

| Test Case ID | Test Description | Input Data | Expected Output | Actual Output | Status |
|:---|:---|:---|:---|:---|:---|
| M1 | Application launch and navigation | Start `com.inventory.Main`; press every Home navigation button | Home screen appears; each button opens the correct screen without error | Home appears; navigation opens Dashboard, Manage Products, Reorder Queue and Search & Sort | Pass (manual) |
| M2 | Admin dashboard | Open Dashboard with sample data loaded | Statistics strip, carousel, movements table and KPI cards populated | All regions populated | Pass (manual) |
| M3 | Product CRUD through the UI | Add, edit then delete a product via the dialogs | Success messages; table and dashboard update | Success messages shown; table and dashboard update | Pass (manual) |
| M4 | Binary search by product name | Exact product name in the Search screen | Matching product returned in the results table | Result table shows the match | Pass (manual) |
| M5 | Binary search by date | A restock date present in the data | All products with that date returned | Multiple rows returned for a shared date | Pass (manual) |
| M6 | Linear search partial matching | Partial keyword | Case-insensitive substring matches across name/description/SKU | Matches listed | Pass (manual) |
| M7 | Four sorting options | Value ▲, Value ▼, Date ▲, Date ▼ | Table reorders correctly in all four cases | All four orders observed | Pass (manual) |
| M8 | Persistence after application restart | Close the application completely, then reopen | Previously added products and movements still present | Data restored from `data/inventory.dat` | Pass (manual) |
| M9 | Empty product name rejected | Save with a blank name | Error dialog: "Product name cannot be empty. …" | Message displayed, record not created | Pass (manual) |
| M10 | Negative unit price rejected | price = "-5.00" | Error dialog: "Unit price cannot be negative. …" | Message displayed | Pass (manual) |
| M11 | Negative quantity rejected | quantity = "-3" | Error dialog: "Quantity cannot be negative. …" | Message displayed | Pass (manual) |
| M12 | Invalid date rejected | date = "not-a-date" | Error dialog: "Invalid date format. Use YYYY-MM-DD …" | Message displayed | Pass (manual) |
| M13 | Duplicate product ID rejected | Save with an existing ID | "Product ID '…' already exists. Use a different ID." | Message displayed; no duplicate row | Pass (manual) |
| M14 | Excessive stock removal rejected | REMOVE quantity greater than stock on hand | Error dialog quoting available vs requested quantity; quantity unchanged | Message displayed; quantity unchanged | Pass (manual) |
| M15 | Valid stock removal | REMOVE 7 units of a product holding 20 | Quantity falls to 13; movement appears in the table | 13; movement listed | Pass (manual) |
| M16 | Exact stock removal | REMOVE the entire remaining quantity | Quantity becomes 0; product flagged low stock and queued | 0; flagged and queued | Pass (manual) |

**Table 5** distinguishes manual evidence from automated evidence in its status column deliberately: "Pass (manual)" means a human observed the behaviour on a specific occasion, and it should be re-observed before submission. Two of these rows have a particularly close relationship with Stream A: M14, M15 and M16 are the interface-level counterparts of T27, T25 and T26 respectively, which is why the report can claim the insufficient-stock rule is verified at *both* levels.

## Defects found during testing and their disposition

The test programme found three genuine defects. The first two were graphical-interface problems — the search and sort panels clipping (Section 7.2) — and were found by inspecting the running window rather than by `TestDriver`, which cannot see a layout. The third was the insufficient-stock validation gap (Section 7.3), found by code review of `recordMovement`, and closed by adding T25–T28. A fourth, smaller issue was discovered while preparing this report: `TEST_LOG.md`, `evidence/README.md` and `evidence/MANUAL_TEST_CHECKLIST.md` still state "29 PASSED", because they were written before T25–T28 existed. The current, re-executed truth is 33, and those three documentation files should be refreshed before submission — this is listed in the open-items list of `report/REPORT_VERIFICATION.md`.

## Limitations of the test suite

Three limitations must be stated plainly. First, `TestDriver` does not use a testing framework, so it has no isolation, no fixtures and no reporting beyond console text; a move to JUnit 5 with parameterised cases would be the natural next step. Second, no concurrency test exists, which is defensible for a single-user application but means thread-safety is unproven. Third, and most importantly for the marks available, **no performance measurement was made**: the complexity column of Table 3 is a theoretical analysis of the source, not a measurement of the running program. Report timing or memory benchmarks only after they have actually been collected.

# Coursework Development

## Development process

The system was built incrementally and each increment was committed, which produced an auditable history rather than a single end-of-project dump. The repository contains nine commits between 3 December 2026 and 5 December 2026. The first commit established the complete working system — model, controller, view, utilities, test harness, build file, README and class diagram — as a single coherent baseline of 2,888 lines across 26 files. Each subsequent commit corresponds to a specific correction: the mandatory corrections required by the brief, the stock-movement recording interface, the evidence and compliance documentation, three successive fixes to the search-and-sort screen, and finally the insufficient-stock validation fix. Reproducing that history is straightforward, and it is itself evidence that development was iterative rather than retrospective.

**Table 6** — Development milestones recorded in the Git history.

| Commit | Date | Milestone | Files changed |
|:---|:---|:---|:---|
| `9a931f6` | 2026-12-03 | Milestone 1 — complete initial system (model, controller, views, utilities, tests, build, docs) | 26 files, +2,888 |
| `4c9ddba` | 2026-12-05 | Milestone 2 — mandatory corrections and requirement verification | 5 files, +51 / −2 |
| `9f2c617` | 2026-12-05 | Requirement-to-implementation checklist finalised | 1 file, +5 / −5 |
| `6350249` | 2026-12-05 | Milestone 3 — stock-movement recording UI (`StockMovementForm`) | 3 files, +143 / −4 |
| `91f2995` | 2026-12-05 | Milestone 4 — evidence documentation and compliance audit | 5 files, +187 / −10 |
| `12ad575` | 2026-12-05 | Milestone 5 — sorting reachable from the Search & Sort GUI | 2 files, +39 / −4 |
| `22d57e3` | 2026-12-05 | Milestone 6 — fix for search/sort panel clipping | 1 file, +1 / −1 |
| `fffbd8f` | 2026-12-05 | Milestone 7 — search-and-sort screen layout redesign | 1 file, +46 / −20 |
| `405c300` | 2026-12-05 | Milestone 8 — reject REMOVE movements beyond available stock (tests T25–T28) | 3 files, +48 / −2 |

[SCREENSHOT PLACEHOLDER — Figure 11: Git commit history for the repository, showing the nine milestones]

[Insert genuine screenshot here]

[Explanation of what the screenshot should demonstrate: the output of `git log --oneline` or the GitHub commits page showing the nine milestone commits in order and the remote URL named on the cover page.]

## Tools used

Each tool below is listed with the purpose it served, how it was actually used, and the evidence that it was used. Where an item of evidence still has to be captured by the student, that is stated rather than implied.

**Table 7** — Tool, usage and evidence.

| Tool | Purpose | How it was used | Evidence |
|:---|:---|:---|:---|
| **OpenJDK 25.0.4** (`javac`, `java`) | Compile and run the application and the test harness | Every source file was compiled with `javac -d build/classes -sourcepath src`; the application and `TestDriver` were run with `java -cp build/classes`. The JVM actually in use on this machine is the Android Studio JetBrains Runtime (`jbr\bin`), which reports `openjdk 25.0.4 2026-07-21`. | See Figure 12 below |
| **Apache Ant** (`build.xml`) | Standardised, repeatable build with named targets | The project declares targets `init`, `compile`, `run`, `jar` and `clean`, with `main.class=com.inventory.Main` and output to `build/classes` and `build/jar/RetailInventorySystem.jar`. **The `ant` executable is not installed on this machine, so the documented `javac`/`java` route (README option B) was used instead; `ant compile` and `ant run` should be executed on a machine that has Ant before submission.** | `build.xml` itself; an `ant compile` transcript is still to be captured |
| **Git and GitHub** | Version control and public submission of the dynamic system | A local repository with nine milestone commits, remote `origin` set to `https://github.com/prasbin/Retail-inventory-system`, and normal pushes without force. | Figure 11; `git remote -v` transcript |
| **PlantUML** | Producing the UML class diagram from a text description | `report/CLASS_DIAGRAM.puml` was written directly from the source tree and can be rendered by any PlantUML processor. | `report/CLASS_DIAGRAM.puml`, Figure 9 |
| **Java Swing / AWT** | The entire graphical interface | `JFrame`, `JPanel`, `JDialog`, `JTable`, `JComboBox`, `JTextField`, `JOptionPane`, `CardLayout`, `BorderLayout`, `GridLayout`, `BoxLayout`, `FlowLayout` and `JScrollPane` are all used in anger across the ten view classes. | Source tree; Screens 1–8 |
| **Markdown, Pandoc and Typst** | Producing this report as a paginated PDF | The report is written in Markdown, converted through Pandoc to Typst, and compiled to PDF with page numbers, a table of contents and numbered headings. | `report/COURSEWORK_REPORT.pdf` |
| **Python 3.12** | Verification of this report | A script counts the words between the Introduction and the Conclusion, excluding code blocks, and the result is recorded in `report/REPORT_VERIFICATION.md`. | `report/REPORT_VERIFICATION.md` |

Two points about tooling deserve to be stated honestly. First, **no third-party library is used anywhere in the application**: there is no database driver, no logging framework and no unit-test framework. Everything the program does is built on the Java standard library, which is a constraint that makes the data-structure choices visible rather than hidden behind an abstraction. Second, no dedicated diagramming or prototyping tool is recorded as having been used for the wireframes; the wireframes in Section 3 are described textually from the implemented component tree, and the corresponding prototype drawings must be supplied by the student. *\[If you used a specific tool — draw.io, Lucidchart, Figma, pen and paper — name it here and attach the file, because the brief asks for the prototype designs alongside the wireframes.\]*

[SCREENSHOT PLACEHOLDER — Figure 12: Compilation and execution evidence (`java -version`, `javac` and a successful run)]

[Insert genuine screenshot here]

[Explanation of what the screenshot should demonstrate: a terminal showing the JDK version, a clean `javac` invocation with no errors, and the application starting - the build half of the tool-usage requirement.]

## Algorithms: implementation decisions

### Binary search

Binary search was chosen for the two "find an exact record" requirements — by product name and by restock date — because it is the canonical `O(log n)` algorithm over ordered data and because the brief names it explicitly. The implementation in `InventoryManager.binarySearchByName` follows the classical `low`/`high`/`mid` loop with `mid = (low + high) / 2`, an early exit on equality and a strict narrowing of the search window (`high = mid - 1` or `low = mid + 1`) that guarantees termination even on a one-element list.

The most important design decision is that **the method sorts a private copy of the catalogue before searching**. Binary search is only correct on sorted input, and a search that silently reordered the user's table would be a bug from the user's point of view even though the search result was correct. Sorting a copy costs `O(n log n)` on every call, so the *effective* cost of a binary search in this system is `O(n log n)`, not `O(log n)` — a point that is made explicitly in Table 3 and again in Section 7.4 rather than glossed over. If the catalogue were held permanently sorted, or if an index were maintained, the true `O(log n)` cost would be recovered; that is recommended in Section 8.

A second, subtler decision concerns duplicates. A textbook binary search returns *one* of several equal keys, which is wrong for dates: a shop may well restock five products on the same day. `findAllByDate` therefore performs a binary search to find one seed match and then expands left and right while the restock date still matches, returning the full run of equal keys. The tests T8 and T10 exist specifically to prove this behaviour.

Finally, the name comparison is made case-insensitively at two levels — the comparator uses `String.CASE_INSENSITIVE_ORDER` and the loop lower-cases both the key and the mid value — so that "wireless mouse" finds "Wireless Mouse". This trades a small amount of comparison cost for a large amount of user forgiveness.

### Linear search

Linear search was chosen for the "partial match" requirement, because a substring search has no ordered structure to exploit: `String.contains` cannot be accelerated by halving. `linearSearch` scans every product and tests three fields — name, description and SKU — with a lower-cased `contains`. Its cost is `O(n·m)`. The empty-query case is special-cased to return the whole catalogue, which is the intuitive behaviour for a user who has typed nothing yet, and it also protects the loop from meaningless work. The brief's requirement that search should work across "title, description and date" is satisfied in the retail mapping by name, description and SKU for linear search, and by name and restock date for binary search.

### Sorting

Sorting is required in both directions on two fields — total stock value and restock date — which yields four sort orders. Rather than writing four algorithms, the implementation builds **one comparator per field** with `Comparator.comparingDouble` or `Comparator.comparing(...).thenComparing(...)`, then applies `Comparator.reversed()` when descending, and passes the result to `List.sort`. Java's `List.sort` uses TimSort, a stable, hybrid merge sort with `O(n log n)` worst-case time and `O(n)` auxiliary space (Sedgewick and Wayne, 2011), which is the most applicable available algorithm: stability guarantees that products sharing a sort key retain a deterministic relative order, and no comparison sort can beat `O(n log n)` in the general case (Cormen *et al.*, 2009).

The tie-breaker on restock date (`thenComparing(Product::getProductName)`) is what makes the "Date" sorts deterministic. The controller offers both an in-place `sort(...)` — which reorders the master list and is what the GUI buttons call — and a non-mutating `getSortedCopy(...)`, which is available for callers that need to sort without disturbing the current view. Two independent sort surfaces exist in the interface: the four buttons on the Search & Sort screen and the two combo boxes on the dedicated Sort screen; both route to the same model method, so there is exactly one implementation of the sorting logic in the whole system.

# Critical Analysis

## Overview

This section evaluates the system as an artefact rather than describing it, covering the two significant defects encountered, a SWOT evaluation, performance, persistence reliability, usability and the limitations that remain. Each claim is labelled by how it was established: **verified by execution**, **verified by inspection** or **requires confirmation**.

## Key issue 1: search and sort controls were clipped and unreachable

**Symptom.** In the original layout the four control panels of the search screen — Binary Search by Name, Binary Search by Date, Linear Search and Sort Products — were placed in a single `JPanel(new GridLayout(1, 4, 12, 0))`. `GridLayout(1,4)` divides the available width into exactly four equal columns regardless of how much text each panel contains. Each panel holds a titled border, a label, a text field and a button, so on a 1200-pixel window each column received roughly 290 pixels while the panels' preferred sizes were larger; Swing's response to a component that will not fit its cell is to clip it. The visible consequence was truncated labels and controls that had to be guessed at, with the sorting controls — last in the row — worst affected.

**Root cause.** The layout assumed that four heterogeneous panels could share a fixed number of equal columns. `GridLayout` is the wrong tool whenever children have different preferred widths and the window can be resized: it cannot wrap, cannot scroll, and cannot give more space to a wider child.

**Corrective action, first pass (commit `22d57e3`).** The container was changed in a single line from `GridLayout(1, 4, 12, 0)` to `FlowLayout(FlowLayout.LEFT, 12, 12)`. `FlowLayout` respects each child's preferred size and wraps surplus children onto a new row, so the panels stopped being clipped at any window width — a one-line change demonstrating that layout defects are structural rather than cosmetic.

**Corrective action, second pass (commit `fffbd8f`).** Layout was still fragile at short window heights: a wrapped `FlowLayout` could push the Sort Products panel below the visible area with no way to reach it, because the centre region was occupied by the results table. The screen was restructured into three explicit rows — a top controls block holding row one (the three search panels in a wrapping `FlowLayout`) and row two (the sort panel on its own line, in a 2 × 2 `GridLayout`), the whole inside a vertically scrolling `JScrollPane` of preferred height 230 pixels; then row three, the results table, with its own scroll pane; and the status label at the bottom. Two refinements accompanied the redesign: the results table's auto-resize mode changed from `AUTO_RESIZE_ALL_COLUMNS` to `AUTO_RESIZE_OFF`, so wide content scrolls horizontally instead of being squeezed, and the unicode triangles in the button labels were replaced with escape sequences (`\u25B2`, `\u25BC`) to eliminate source-encoding ambiguity.

The lesson generalises: **a control the user cannot reach is equivalent to a control that does not exist**, and no amount of backend correctness compensates for it. It also explains why `TestDriver` could not find this defect — the harness has no window, so a clipped panel is invisible to it. Layout must be verified by eye.

[SCREENSHOT PLACEHOLDER — Figure 13: Search & Sort screen before the redesign — clipped panels]

[Insert genuine screenshot here]

[Explanation of what the screenshot should demonstrate: the original `GridLayout(1,4)` arrangement with four panels squeezed into equal columns, showing truncated borders, cut-off labels and the sort buttons partly out of view.]

[SCREENSHOT PLACEHOLDER — Figure 14: Search & Sort screen after the redesign — all controls visible]

[Insert genuine screenshot here]

[Explanation of what the screenshot should demonstrate: the final three-row layout at the same window size as Figure 13: three legible search panels, the Sort Products panel on its own row with all four buttons, and the results table beneath.]

## Key issue 2: a REMOVE movement could drive stock negative

**Symptom and root cause.** Before commit `405c300`, the `REMOVE` branch of `InventoryManager.recordMovement` read:

```java
case REMOVE:
    p.setQuantity(Math.max(0, p.getQuantity() - quantity));
    break;
```

`Math.max(0, …)` is a **silent clamp**. If a user requested the removal of 30 units from a product holding 12, the subtraction produced −18, `Math.max` replaced it with 0, and the method returned `true` as though the operation had succeeded. Two facts made this genuinely harmful rather than merely untidy. First, the `StockMovement` record for the removal had **already been appended** before the switch executed, so the movement log asserted that 30 units had left the shelf when only 12 had. Second, because every dashboard KPI is computed from that movement log, the weekly and monthly "Units Removed" figures were inflated by the entire phantom quantity, and the audit trail for the product was permanently wrong. The system was therefore reporting data it had not recorded — the exact failure mode the brief's requirement for validation and meaningful error messages is designed to prevent.

**Corrective implementation.** The fix adds a guard clause at the top of `recordMovement`, *before* the movement object is constructed and *before* any quantity is written:

```java
// Reject REMOVE movements that exceed available stock BEFORE recording
// the movement or changing any quantity. Never clamp silently.
if (type == StockMovement.Type.REMOVE && quantity > p.getQuantity()) {
    throw new IllegalArgumentException(
        "Insufficient stock for '" + p.getProductName() + "': only " +
        p.getQuantity() + " unit(s) available, but " + quantity + " requested.");
}
```

The subtraction then becomes the plain `p.getQuantity() - quantity`, safe because the guard has already proved it non-negative. Four properties of this fix are worth naming. It is **fail-fast**: the error is raised at the point of the fault with a message that names the product and both quantities. It is **atomic**: nothing at all changes on the rejecting path, so the catalogue, the queue and the log remain consistent. It is **non-silent**: an `IllegalArgumentException`, not a quiet correction to zero. And it is **visible at the interface**: `StockMovementForm.save()` wraps its body in `catch (Exception e)`, so the message reaches the user in an error dialog rather than reaching the console.

**Verification.** Four tests were added in the same commit: T25 (remove less than available → quantity 13 and the movement is recorded), T26 (remove exactly the available quantity → 0), T27 (remove more than available → rejected with an "Insufficient stock" message and the quantity unchanged at 0) and T28 (the rejected movement id does not appear in the movement history). The suite was re-executed while preparing this report and produced 33 PASSED, 0 FAILED. The interface-level counterparts are manual tests M14–M16.

[SCREENSHOT PLACEHOLDER — Figure 15: Excessive stock removal rejected with a specific message]

[Insert genuine screenshot here]

[Explanation of what the screenshot should demonstrate: the error dialog from a REMOVE larger than the stock on hand, quoting the product name, units available and units requested.]

## Search and sorting performance

No benchmark was executed for this coursework, and none is claimed; only the asymptotic behaviour derived from the source (Table 3) and its practical implications can be stated rigorously.

The binary-search methods are, in isolation, `O(log n)` — for 1,000 products a halving search performs about ten comparisons — but each call first sorts a private copy of the catalogue at `O(n log n)`, roughly 10,000 comparisons at the same size. The honest characterisation is therefore that **the current implementation searches in `O(n log n)` overall**, and the `O(log n)` note on the screen refers to the halving phase only. This documentation-versus-behaviour gap should be closed either by maintaining a sorted index or by wording the note as "O(log n) after an O(n log n) sort".

Linear search is `O(n·m)` and cannot do better for substring matching without an index such as a suffix tree, none of which is warranted at this scale. Sorting is `O(n log n)` with `O(n)` auxiliary space using TimSort, which is optimal for comparison-based sorting (Cormen *et al.*, 2009).

Scale is the honest context. The application targets a catalogue of tens to hundreds of records, where the difference between `O(n)`, `O(n log n)` and `O(n log n)` with a constant factor is imperceptible and perceived latency is dominated by Swing painting rather than by algorithm choice. The algorithms matter pedagogically and would matter at 100,000 records; they do not matter much at 100. **Recommendation:** if performance claims are to be made in a viva, measure them first — time `linearSearch` and `binarySearchByName` over generated catalogues of 10², 10³, 10⁴ and 10⁵ records and only then state a conclusion. Until that measurement exists, the correct statement is "theoretical complexity only; benchmarking is future work".

## SWOT evaluation

**Strengths (internal, positive).** The architecture is genuinely layered — the model has no Swing dependency, which is why the whole business logic can be tested headlessly — and validation is centralised in one class rather than smeared across the dialogs, so each rule exists in exactly one place. The data structures are not decorative: `ArrayList`, `LinkedList`, `Queue` and `Stack` each do a job visible in the running program. Every dashboard figure derives from recorded movements, the test harness is reproducible and passes 33 of 33, and the Git history documents nine honest increments including three bug fixes.

**Weaknesses (internal, negative).** Persistence is a single serialisation file with no backup or versioning, and its corruption fallback silently *replaces* a user's catalogue with demonstration data — safe but lossy. The binary-search copy-sort makes the on-screen `O(log n)` claim technically misleading. Two navigation defects remain in the interface as written (Section 7.7), three documentation files still report the superseded figure of 29 passing tests, and dead code (`Product.toCsvLine`/`fromCsvLine`, `StockMovement.toCsvLine`/`fromCsvLine`, `ExceptionUtil.parseInt`, `InventoryController.ControllerException`, `getSortedCopy`) remains in the tree. There is no authentication, no concurrency control and no automated GUI test.

**Opportunities (external, positive).** The catalogue is small and the algorithms well understood, so a persistent index recovering true `O(log n)` search is a contained change. The movement log is already an append-only event stream — exactly the substrate needed for demand forecasting, lead-time calculation or a simple economic-order-quantity suggestion — and could be extended with a supplier reference to turn the bare queue into reorder suggestions. Moving from serialisation to SQLite would add query capability without changing the model's public interface, and the Swing presentation could be replaced by a web front end without touching the model at all: the practical dividend of the MVC separation.

**Threats (external, negative).** Java Swing is mature but quiet technology, and an assessor may perceive an old-fashioned interface. A commercial or cloud package will always out-feature this system on integration, hardware support and multi-user access (Richards, 2018). Serialised data is format-coupled to the compiled classes: changing a field without bumping `serialVersionUID` can render an existing `inventory.dat` unreadable, after which `loadFromFile` falls back to sample data and silently discards the user's records. Finally, the coursework's regulations treat generative-AI-produced submissions as contract cheating; this report documents work that exists in the repository, and every technical claim in it was checked against that repository.

## Persistence reliability

Persistence was verified by execution: tests T18 and T24 prove that a save/load round trip preserves products and movements. Beyond the test result, four reliability characteristics deserve comment. **Atomicity is absent** — `saveToFile` writes the file in place, so a crash during writing can truncate it; writing to a temporary file and renaming it would remove that risk. **The failure mode is silent substitution** — a corrupt file is caught, reported to the console, and replaced by five sample products, so the user sees a populated dashboard that is *not* their data. A dialog saying "your data file could not be read; it has been moved aside" would be materially better. **Derived state is not persisted**: `reorderQueue`, `recentlyAdded` and `adjustmentHistory` are deliberately not written to disk; the first two are rebuilt correctly on load by `rebuildDerivedCollections()`, but the adjustment history is lost across restarts, so the LIFO stack is a session-scoped structure only. **The file is excluded from version control** by `.gitignore` (`*.dat`), which is correct hygiene but means the repository contains no sample data file and a fresh clone starts with the five demonstration products.

[SCREENSHOT PLACEHOLDER — Figure 16: Data restored after closing and reopening the application]

[Insert genuine screenshot here]

[Explanation of what the screenshot should demonstrate: the same products and movement records present after a full application restart, proving persistence rather than an in-session update.]

## UI design and usability

The interface is consistent by construction: one window size, one navigation mechanism, one title colour (`new Color(20, 60, 120)`), one border vocabulary, one message-box style. Buttons carry their function in their own text, mandatory fields are marked with an asterisk and their constraint written into the label, every error is a specific sentence rather than "invalid input", tables sit in scroll panes, and every screen implements `refresh()` so a change made in one place is visible everywhere immediately.

Inspection of the source nevertheless identifies four usability issues that should be corrected or explicitly acknowledged before submission, each recorded here with the evidence needed to confirm it:

1. **The "Add Product" button on the Product Records screen does nothing.** `ProductListScreen` wires it to `frame.showCard(MainFrame.ADD_PRODUCT)`, but `MainFrame` only calls `addCard(...)` for `HOME`, `DASHBOARD`, `PRODUCT_LIST`, `SEARCH`, `SORT` and `REORDER`; `CardLayout.show` ignores an unknown name, so the click has no visible effect. The Add Product *dialog* remains reachable from the Home screen button, which calls `new AddProductForm(...)` directly. *Verified by inspection; confirm by running.*
2. **The dedicated Sort screen is never shown.** `MainFrame` registers the `SORT` card, but no button navigates to it; HomeScreen's "Search & Sort" opens the `SEARCH` card. Sorting stays fully available on that screen, so no functionality is lost, but `SortScreen` is unreachable code. *Verified by inspection; confirm by running.*
3. **A second component added to `BorderLayout.NORTH` replaces the first.** In `DashboardScreen` the stats panel is added to `NORTH` after the title block, and in `ReorderQueueScreen` the note is added after the title; `BorderLayout` keeps only the most recent child for a region, so in each case the earlier label is not displayed. *Verified by inspection; confirm by running.*
4. **Character encoding and presentation details.** `ReorderQueueScreen` contains replacement characters in a string literal, and its note label displays the literal text `&lt;=` rather than `<=`, because HTML entities are only interpreted inside `<html>` text. The currency symbol throughout is `$` while the target market is a UK/Nepali retail context, where `£` or `NPR` would be expected. *Verified by inspection.*

There is also a labelling issue: SortScreen's "Refresh (Original Order)" button actually shows the catalogue in its *current* order, because `getAllProducts()` returns the live list and insertion order is not recoverable after a sort.

## Comparison with existing inventory-management approaches

Compared with the **paper stock book**, the system removes transcription arithmetic, adds search, adds low-stock alerting and adds an audit trail — the four most valuable improvements available at zero running cost. Compared with a **spreadsheet**, it trades flexibility for integrity: a spreadsheet will accept a negative quantity and will not notice a duplicate product code, whereas this system rejects both at the point of entry, and a spreadsheet's stored totals are literal values that go stale, whereas `totalStockValue` is recomputed on every mutation. Compared with a **commercial warehouse management system**, it is far weaker on integration — no barcode capture, no purchase orders, no multi-site transfer, no supplier record, no role-based access (Richards, 2018) — but it is free, offline, auditable and transparent, and every rule it applies is visible in a few hundred lines of readable Java rather than in a vendor's black box. Compared with a **custom web application**, the desktop Swing choice removes deployment and hosting complexity and keeps the whole system inside the standard library, at the cost of a single-machine, single-user limitation.

The honest summary is that the system occupies a defensible middle position: it is materially more trustworthy than the informal methods it replaces, and materially less capable than a purchased system, and its value lies in demonstrating that the trustworthiness comes from applying ordinary data-structure and object-oriented discipline rather than from expensive technology.

## Remaining limitations

The limitations that remain, stated so that none is discovered by the assessor first, are: no authentication or authorisation; single-user operation with no file locking; serialisation-only persistence with no backup and a lossy corruption fallback; no category-management interface although the model supports it; two dead navigation paths and two labels that do not describe their own behaviour; an adjustment history lost across restarts; dead CSV methods; an on-screen complexity note that overstates the end-to-end cost of binary search; no automated GUI test; no performance measurement; no currency localisation; and three documentation files quoting the superseded "29 passed" result. Each is cheap to fix and each appears again with a recommended action in Section 8.

[SCREENSHOT PLACEHOLDER — Figure 17: Validation error dialog for an empty product name]

[Insert genuine screenshot here]

[Explanation of what the screenshot should demonstrate: the specific validation message produced by `ValidationUtil.validateProductName` - invalid input rejected with guidance, not a stack trace.]

[SCREENSHOT PLACEHOLDER — Figure 18: Dashboard KPIs and movement table updated after recording a movement]

[Insert genuine screenshot here]

[Explanation of what the screenshot should demonstrate: the weekly/monthly Units Added, Units Removed and Movement Count figures and the movements table reflecting a movement just recorded, proving the dashboard uses genuine real-time data.]

# Conclusion and Future Recommendations

## Summary of key findings

This report has described, explained and evaluated a working Retail Inventory & Stock Management System built in Java with Swing under the Model-View-Controller architecture required by CS5003NI. The system comprises 21 Java source files and 2,411 lines of code organised into `model`, `controller`, `view`, `util` and `test` packages, with an Apache Ant build file, a public GitHub repository, an executable test harness and a body of evidence documentation.

The findings can be stated in six propositions. **First**, the architectural requirement is genuinely met rather than merely claimed: the model has no dependency on Swing, the views never touch a collection directly, and all coordination, validation and exception translation is concentrated in `InventoryController`, which is why the entire business logic could be tested without opening a window. **Second**, all four mandated collection types are used for real reasons — `ArrayList` as the randomly-accessible master catalogue, `LinkedList` as the FIFO low-stock reorder queue, `Queue` as the bounded recently-added carousel capped at ten entries, and `Stack` as the LIFO adjustment history — and each use is visible in the running program rather than asserted in a comment. **Third**, the algorithmic requirements are met: binary search by product name and by restock date (with correct duplicate-date expansion), case-insensitive linear partial search across name, description and SKU, and `O(n log n)` sorting in both directions on two fields, all reachable from the interface. **Fourth**, validation and exception handling are centralised and specific: empty names, empty SKUs, negative prices, negative quantities, negative reorder levels, malformed dates, dates outside the permitted range, duplicate categories and duplicate identifiers each produce their own sentence, and file errors are converted into a checked exception that the start-up code handles by falling back to sample data instead of terminating. **Fifth**, the dashboard is computed exclusively from recorded `StockMovement` records, so its weekly and monthly KPIs describe events that actually happened rather than estimated sales. **Sixth**, two real defects were found and fixed during development — the clipped search-and-sort controls and, more seriously, a silent `Math.max` clamp that allowed a stock removal to exceed the quantity on hand while still recording the movement and inflating the KPI figures — and the second was closed with four dedicated regression tests, T25 to T28.

The test evidence, re-executed while this report was prepared, is **33 automated assertions passed and 0 failed**, supported by sixteen manually observed graphical-interface tests covering launch, navigation, dashboard display, product CRUD, both binary searches, linear search, all four sort orders, persistence across restart, six validation messages and the three stock-removal behaviours. Every claim about the system in this report has been checked against the source tree at commit `405c300`, and no feature has been described that does not exist in that tree.

> **\[PERSONAL REFLECTION REQUIRED\]** *The paragraph below is the most important paragraph in this section for your marks, and it must be yours. Write about what you personally learned — for example, whether MVC made the code easier to change than the procedural style you used earlier in the module, what you found difficult about generics, comparators or the `CardLayout`, and how your understanding of Big-O notation changed once you had to defend your own choice of algorithm. Do not copy the prompt; replace it with your own experience.*

## Reflection on the development process

Three lessons recur in the material documented above. The first is that **separation of layers pays for itself quickly**: because `InventoryManager` never imports Swing, the defects that mattered most were found by a headless test harness, and the defects that harness could not see were found by looking at the window — two complementary techniques that together covered more ground than either alone. The second is that **validation belongs before mutation, not after**: the insufficient-stock defect existed precisely because the quantity was adjusted first and checked never; moving the check to the top of `recordMovement` made the method atomic, and the same principle now applies to every other write path in the system. The third is that **layout is a first-class design problem in a GUI**: a `GridLayout` chosen for convenience made controls unreachable, and no amount of backend correctness can compensate for a button the user cannot press.

## Recommendations for future development

The recommendations below are ordered by the ratio of value to effort. Items marked *correction* should be completed before submission, because they are defects in the delivered artefact rather than new features.

| # | Recommendation | Type | Rationale |
|:--|:---|:---|:---|
| R1 | Update `TEST_LOG.md`, `evidence/README.md` and `evidence/MANUAL_TEST_CHECKLIST.md` to report **33** passing tests rather than the superseded 29 | Correction | Three documents currently contradict the executable evidence. |
| R2 | Capture every figure listed in `report/SCREENSHOT_INDEX.md` and replace the placeholders | Correction | The brief requires screenshots of the tools and of the system in use. |
| R3 | Wire the Product Records "Add Product" button to open `AddProductForm` (or remove the button), and either expose the dedicated Sort screen or delete it | Correction | Two navigation paths are dead as written. |
| R4 | Fix the two `BorderLayout.NORTH` double-additions in `DashboardScreen` and `ReorderQueueScreen` so the titles display | Correction | A region accepts only one child; the first is silently discarded. |
| R5 | Correct the literal `&lt;=`, the replacement characters in `ReorderQueueScreen` and the `Refresh (Original Order)` label; consider `£` or `NPR` instead of `$` | Correction | Presentation accuracy and market appropriateness. |
| R6 | Capture the missing personal-reflection, prototype and tool-evidence content flagged in this report | Correction | Required by Task B and impossible to synthesise on your behalf. |
| R7 | Maintain a permanently sorted index, or store the catalogue sorted, to make binary search genuinely `O(log n)` end to end | Enhancement | Removes the gap between the on-screen claim and the actual cost. |
| R8 | Write to a temporary file and rename it atomically, and warn the user explicitly when a data file is corrupt instead of silently loading sample data | Enhancement | Removes the single biggest persistence risk. |
| R9 | Persist the adjustment history, or drop the `Stack` from the public API so it is not presented as a durable feature | Enhancement | The LIFO history currently survives only for one session. |
| R10 | Replace serialisation with SQLite (via JDBC) or add a CSV export path, activating the existing `toCsvLine`/`fromCsvLine` methods | Enhancement | Removes format coupling and gives inspectable, portable data. |
| R11 | Add a category-management dialog that calls the already-existing `addCategory` / `removeCategory` controller methods | Enhancement | Closes the gap between model capability and interface capability. |
| R12 | Migrate the test harness to JUnit 5 with parameterised cases and add headless GUI tests (e.g. AssertJ Swing) | Enhancement | Extends automated coverage to the layer that currently needs human eyes. |
| R13 | Measure search and sort performance over catalogues of 10²–10⁵ records and report real figures | Enhancement | Converts the theoretical analysis in Table 3 into evidence. |
| R14 | Add stock-on-order, supplier details and a suggested reorder quantity so the queue becomes an actionable purchase-order draft | Enhancement | Uses the existing movement history to move from *alerting* to *recommending*. |
| R15 | Add password protection or role-based access if the system is ever used by more than one person | Extension | Removes the most obvious gap relative to commercial systems. |

Beyond these, the most interesting direction is analytical rather than functional. The system already stores an append-only log of every stock event with a date and a quantity. From that single structure it is possible to compute average daily demand per product, derive a reorder point that accounts for lead time rather than a fixed integer, and flag products whose stock-out risk is rising — all of which would turn the current *descriptive* dashboard into a *predictive* one without changing the architecture. That is the natural next milestone, and it is achievable precisely because the data model was chosen correctly at the start.

## Closing statement

The coursework set out to demonstrate that a small, ordinary retail problem — knowing what is on the shelf, what is running out and what it is worth — can be solved correctly by applying the module's core material: appropriate data structures, binary and linear search, comparison-based sorting, object-oriented decomposition, disciplined validation, exception handling and file persistence. The evidence presented in this report shows that it has been solved, that the solution has been tested honestly at both the automated and the manual level, that two genuine defects were found and fixed with regression tests, and that the remaining weaknesses have been identified and scheduled rather than hidden. The system is not a commercial warehouse management platform and does not pretend to be one; it is a correct, readable, well-tested demonstration that the techniques taught in CS5003NI work when they are applied to a real problem.

# References

*Referencing style: Harvard, entries in alphabetical order by the first author's surname, as required by the coursework brief. Every entry below was checked against the publisher, the official documentation site or a library record while this report was being prepared; no source has been cited from memory alone.*

Apache Software Foundation (n.d.) *Apache Ant Manual*. Available at: https://ant.apache.org/ (Accessed: 5 December 2026).

Bloch, J. (2018) *Effective Java*. 3rd edn. Hoboken: Addison-Wesley.

Chacon, P. and Straub, B. (2014) *Pro Git*. 2nd edn. Apress. Available at: https://git-scm.com/book/en/v2 (Accessed: 5 December 2026).

Cormen, T.H., Leiserson, C.E., Rivest, R.L. and Stein, C. (2009) *Introduction to Algorithms*. 3rd edn. Cambridge, MA: MIT Press.

Fowler, M. (2018) *Refactoring: Improving the Design of Existing Code*. 2nd edn. Hoboken: Addison-Wesley.

Gamma, E., Helm, R., Johnson, R. and Vlissides, J. (1994) *Design Patterns: Elements of Reusable Object-Oriented Software*. Reading, MA: Addison-Wesley.

Horstmann, C.S. (2022) *Core Java, Volume I: Fundamentals*. 12th edn. Hoboken: Pearson.

Knuth, D.E. (1998) *The Art of Computer Programming, Volume 3: Sorting and Searching*. 2nd edn. Reading, MA: Addison-Wesley.

London Metropolitan University (2026) *CS5003NI — Data Structures and Specialist Programming: Individual Coursework Brief, Academic Year 2026/2027*. Unpublished assignment brief, Islington College.

Martin, R.C. (2008) *Clean Code: A Handbook of Agile Software Craftsmanship*. Upper Saddle River: Pearson.

Oracle (n.d.) *Java SE 25 & JDK 25 API Specification*. Available at: https://docs.oracle.com/en/java/javase/25/docs/api/ (Accessed: 5 December 2026).

Oracle (n.d.) *Trail: Creating a GUI with JFC/Swing*. Available at: https://docs.oracle.com/javase/tutorial/uiswing/ (Accessed: 5 December 2026).

Richards, G. (2018) *Warehouse Management: A Complete Guide to Improving Efficiency and Minimizing Costs in the Modern Warehouse*. 3rd edn. London: Kogan Page.

Sedgewick, R. and Wayne, K. (2011) *Algorithms*. 4th edn. Boston: Addison-Wesley.

Sommerville, I. (2016) *Software Engineering*. 10th edn. Harlow: Pearson.

**Note on in-text citation.** Where this report states a technical fact about Java, the Java API documentation (Oracle, n.d.-a) or the Swing tutorial (Oracle, n.d.-b) is the authority; where it states a fact about the complexity of an algorithm, Cormen *et al.* (2009), Sedgewick and Wayne (2011) or Knuth (1998) is the authority; where it states a fact about the system itself, the fact was verified directly against the source code at commit `405c300` and no external source is needed. Statements about commercial warehouse practice draw on Richards (2018), and general software-engineering framing draws on Sommerville (2016). *\[If your module leader requires a different referencing convention, apply it consistently across this list and the in-text citations before submission.\]*

# Appendices

The appendices hold supporting material that would interrupt the argument of the main report: the screenshot index, the complete automated test transcript, the class-diagram source, the build instructions, the version-control history and the requirement-to-implementation mapping. The coursework brief allows additional diagrams and code listings in the appendices.

## Appendix A — Screenshot index

A consolidated index of every figure in this report, its figure number, the file in which the genuine image must be placed, and precisely what that image must prove, is given in **`report/SCREENSHOT_INDEX.md`**. Twenty figures are referenced: eight wireframes or prototype sketches (Figures 1–8), the UML class diagram (Figure 9), the automated test output (Figure 10), version-control evidence (Figure 11), build and execution evidence (Figure 12), the search-and-sort defect before and after its correction (Figures 13–14), the insufficient-stock rejection (Figure 15), data restored after a restart (Figure 16), a validation error dialog (Figure 17) and the dashboard after a recorded movement (Figure 18).

**No image in this report has been generated, simulated or fabricated.** Every figure is a placeholder with a three-part marker: what the figure is, where the genuine image goes, and what the image must demonstrate.

## Appendix B — Complete automated test transcript

The following is the full, unedited output of `java -cp build/classes com.inventory.test.TestDriver` as executed while this report was being prepared (JDK 25.0.4). The harness deletes its scratch file before and after the run.

```text
============================================================
 TEST EXECUTION LOG - Retail Inventory & Stock Management
============================================================

[PASS] T1       Add product + count
[PASS] T2       Read product by ID
[PASS] T3       Total stock value = unitPrice*qty
[PASS] T4       Update product
[PASS] T5       Low-stock detection + reorder queue
[PASS] T6       Delete product
[PASS] T7       Binary Search by name (sorted)
[PASS] T7b      Binary Search name not found
[PASS] T8       Binary Search by date incl duplicates
[PASS] T9       Linear Search partial (SKU/name)
[PASS] T9b      Linear Search partial description
[PASS] T10      Search by date
[PASS] T11      Sort ascending by total stock value
[PASS] T12      Sort descending by restock date
[PASS] T13      Validation: empty name rejected
[PASS] T14      Validation: negative price rejected
[PASS] T15      Validation: invalid date rejected
[PASS] T16      Validation: duplicate category prevented
[PASS] T17      NumberFormatException handled (wrapped)
[PASS] T18      Persistence save/load
[PASS] T19      Recently Added Queue non-empty
[PASS] T20      Adjustment-history Stack used
[PASS] T21      Empty dataset productCount == 0
[PASS] T21b     Empty dataset binarySearch name null
[PASS] T21c     Empty dataset linearSearch empty
[PASS] T21d     Empty dataset totalValue == 0
[PASS] T22      Boundary: qty 0, price 0, reorder 0
[PASS] T23      KPI units added/removed genuine
[PASS] T24      Persistence after movements
[PASS] T25      Remove less than available: quantity decreases, movement recorded
[PASS] T26      Remove exactly available: quantity becomes 0, movement recorded
[PASS] T27      Remove more than available: rejected with insufficient-stock message
[PASS] T28      Rejected movement not in movement history

============================================================
 RESULTS: 33 PASSED, 0 FAILED
============================================================
```

**Reading of this transcript.** Thirty-three assertions executed, thirty-three satisfied, none failed; because `TestDriver` exits with status 1 when `fail > 0`, the empty failure count is not a formatting artefact. The identifiers are not contiguous (`T7b`, `T9b`, `T21b–T21d`) because sub-cases were appended to an existing group rather than renumbered, which preserves the correspondence with the earlier test log.

## Appendix C — UML class diagram source

The PlantUML source for Figure 9 is maintained at **`report/CLASS_DIAGRAM.puml`** (a copy also exists at `evidence/classdiagram.puml` for compatibility with the original evidence layout). It was written by reading every class in `src/com/inventory/` and transcribing its attributes, operations and associations; it is therefore a description of the code as built, not a description of an intended design.

To render it:

```text
java -jar plantuml.jar report/CLASS_DIAGRAM.puml
```

or open the file with the PlantUML extension in Visual Studio Code, or paste it into an online PlantUML renderer. The output should be inserted in place of the Figure 9 placeholder in Section 4.

## Appendix D — Build, run and test instructions

```text
cd RetailInventorySystem

# Option A - Apache Ant (when the ant executable is installed)
ant compile        # compiles all sources into build/classes
ant run            # compiles and launches the application
ant jar            # packages build/jar/RetailInventorySystem.jar
ant clean          # removes build output

# Option B - javac / java directly (used on this machine; JDK 25)
javac -d build/classes -sourcepath src src/com/inventory/Main.java
java  -cp build/classes com.inventory.Main

# Automated tests
javac -d build/classes -sourcepath src src/com/inventory/test/TestDriver.java
java  -cp build/classes com.inventory.test.TestDriver
```

Persisted data is written to `data/inventory.dat` at run time and is excluded from version control by `.gitignore` (`*.dat`), so a fresh clone begins with the five labelled demonstration products.

## Appendix E — Version-control history

```text
405c300 2026-12-05  Milestone 8: Bug fix - prevent REMOVE stock movement beyond available quantity
fffbd8f 2026-12-05  Milestone 7: Critical UI fix - Search & Sort screen layout redesign
22d57e3 2026-12-05  Milestone 6: Bug fix - Search & Sort panel clipping/layout
12ad575 2026-12-05  Milestone 5: Bug fix - sorting accessible through Search & Sort GUI
91f2995 2026-12-05  Milestone 4: Evidence documentation and compliance audit (Stage 4)
6350249 2026-12-05  Milestone 3: Add Stock Movement recording UI (Stage 3)
9f2c617 2026-12-05  Finalize requirement-to-implementation checklist verification status
4c9ddba 2026-12-05  Milestone 2: Incorporate final mandatory corrections and verify all requirements
9a931f6 2026-12-03  Milestone 1: Complete Retail Inventory & Stock Management System
```

Remote: `origin = https://github.com/prasbin/Retail-inventory-system` (branch `master`). Local HEAD and remote HEAD were both `405c30055a3450e1d479c61c6b7c2b5fe674541e` when this report was prepared — that is the commit of the application source this report describes — and the report itself was then added as the next commit (`8c8fa03`). No force-push has ever been used, and the application source tree is unchanged between the two commits.

## Appendix F — Requirement-to-implementation mapping

The full mapping, including the verification status of each requirement, is maintained in **`REQUIREMENTS_CHECKLIST.md`** at the repository root. In summary: binary search by name and by date with duplicate handling (verified by T7/T7b/T8/T10); `reorderLevel` and automatic low-stock detection (T5/T22); the `LinkedList` reorder queue maintained on every quantity change (T5/T6); dashboard refresh after CRUD and after stock movements; the stock-movement recording interface for `ADD`, `REMOVE` and `ADJUST`; rejection of a `REMOVE` beyond available stock (T25–T28); weekly and monthly KPIs from genuine movements (T23); the horizontal recently-added carousel; five preloaded sample products with their associated movements, labelled as demonstration data; all seven validation rules (T13–T16 and the manual set); sorting reachable from the Search & Sort interface (T11/T12); verification of the Git repository, remote and push; preservation of the MVC package structure; and preservation of the Ant build structure.

## Appendix G — Source file inventory

```text
src/com/inventory/Main.java                             28 lines
src/com/inventory/controller/InventoryController.java  174 lines
src/com/inventory/model/InventoryManager.java          396 lines
src/com/inventory/model/Product.java                   100 lines
src/com/inventory/model/ProductCategory.java            30 lines
src/com/inventory/model/StockMovement.java              61 lines
src/com/inventory/test/TestDriver.java                 222 lines
src/com/inventory/util/DateUtil.java                    20 lines
src/com/inventory/util/ExceptionUtil.java               45 lines
src/com/inventory/util/PersistenceManager.java          40 lines
src/com/inventory/util/ValidationUtil.java             108 lines
src/com/inventory/view/AddProductForm.java             102 lines
src/com/inventory/view/DashboardScreen.java            222 lines
src/com/inventory/view/EditProductForm.java            105 lines
src/com/inventory/view/HomeScreen.java                  85 lines
src/com/inventory/view/MainFrame.java                   74 lines
src/com/inventory/view/ProductListScreen.java          111 lines
src/com/inventory/view/ReorderQueueScreen.java          73 lines
src/com/inventory/view/SearchScreen.java               210 lines
src/com/inventory/view/SortScreen.java                  91 lines
src/com/inventory/view/StockMovementForm.java          114 lines
                                                    ----------
                                            Total     2411 lines (21 files)
```

*End of report.*










