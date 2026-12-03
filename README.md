# Retail Inventory & Stock Management System

CS5003NI – Data Structures and Specialist Programming coursework (London Metropolitan University / Islington College).

## Project folder
`RetailInventorySystem/` (this directory)

## Build & run

Java 25 (JDK) is required. Apache ANT is referenced via `build.xml`; if the `ant` binary is not installed, compile/run with `javac`/`java` directly as shown below.

### Option A: Apache ANT (preferred)
```bash
cd RetailInventorySystem
ant compile      # compiles all sources to build/classes
ant run          # compiles and launches the application
ant jar          # packages build/jar/RetailInventorySystem.jar
ant clean        # removes build output
```

### Option B: javac / java directly (ANT binary not installed)
```bash
cd RetailInventorySystem
"C:\Program Files\Android\Android Studio\jbr\bin\javac.exe" -d build/classes -sourcepath src src/com/inventory/Main.java
"C:\Program Files\Android\Android Studio\jbr\bin\java.exe" -cp build/classes com.inventory.Main
```

## Run tests
```bash
"C:\Program Files\Android\Android Studio\jbr\bin\javac.exe" -d build/classes -sourcepath src src/com/inventory/test/TestDriver.java
"C:\Program Files\Android\Android Studio\jbr\bin\java.exe" -cp build/classes com.inventory.test.TestDriver
```

## Source-code structure
```
RetailInventorySystem/
├── build.xml                      # ANT build file
├── README.md                      # this file
├── TEST_LOG.md                    # executed test results (29 pass, 0 fail)
├── src/com/inventory/
│   ├── Main.java                  # application entry point
│   ├── model/
│   │   ├── Product.java           # domain entity (coursework Expense equivalent)
│   │   ├── ProductCategory.java   # category (coursework Category equivalent)
│   │   ├── StockMovement.java     # genuine stock movement record (KPI basis)
│   │   └── InventoryManager.java  # data manager: collections, CRUD, search, sort, KPI, persistence
│   ├── controller/
│   │   └── InventoryController.java  # MVC controller: validation, CRUD orchestration
│   ├── view/
│   │   ├── MainFrame.java         # root JFrame + CardLayout navigation + refresh
│   │   ├── HomeScreen.java        # home screen + summary statistics
│   │   ├── DashboardScreen.java   # admin dashboard, KPIs, recently-added carousel
│   │   ├── ProductListScreen.java # CRUD list + add/edit/delete
│   │   ├── AddProductForm.java    # add form with validation
│   │   ├── EditProductForm.java   # edit form (updates adjustment-history stack)
│   │   ├── SearchScreen.java      # Binary Search (name/date), Linear Search, date search
│   │   ├── SortScreen.java        # ascending/descending sort by value/date
│   │   └── ReorderQueueScreen.java# LinkedList low-stock reorder queue
│   ├── util/
│   │   ├── ValidationUtil.java    # input validation
│   │   ├── PersistenceManager.java# file read/write (serialization)
│   │   ├── DateUtil.java          # date formatting
│   │   └── ExceptionUtil.java     # NumberFormatException/IOException wrapping
│   └── test/
│       └── TestDriver.java        # executed test harness
├── data/                          # persisted inventory.dat (created at runtime)
├── evidence/                      # screenshots & class diagram (to be populated)
├── test/                          # test outputs
└── build/                         # compiled output
```

## MVC architecture
- **Model:** `InventoryManager` + domain classes (`Product`, `ProductCategory`, `StockMovement`) + `PersistenceManager`.
- **Controller:** `InventoryController` coordinates model↔view, owns validation & exceptions.
- **View:** Swing `JFrame` (`MainFrame`) + screen panels.

## Data structures used (meaningfully)
| Structure | Class | Use |
|---|---|---|
| `ArrayList<Product>` | `InventoryManager.products` | master catalog; random access for Binary Search |
| `LinkedList<Product>` | `InventoryManager.reorderQueue` | FIFO low-stock reorder queue |
| `Queue<Product>` (LinkedList-backed) | `InventoryManager.recentlyAdded` | recently-added products carousel |
| `Stack<Product>` | `InventoryManager.adjustmentHistory` | LIFO stock-adjustment / undo history |
| `ArrayList<ProductCategory>` | `InventoryManager.categories` | category catalog with duplicate prevention |
| `ArrayList<StockMovement>` | `InventoryManager.movements` | genuine movement log for weekly/monthly KPIs |

## Algorithms used
| Algorithm | Where | Complexity |
|---|---|---|
| Binary Search | `InventoryManager.binarySearchByName`, `findAllByDate` | O(log n) on sorted data |
| Linear Search | `InventoryManager.linearSearch` | O(n) partial match on name/description/SKU |
| Sort (Collections.sort) | `InventoryManager.sort` | O(n log n) by totalStockValue or restockDate |

## Validation & exception handling
- Empty product name, negative unit price/quantity, invalid date, duplicate category → clear `ValidationException` messages.
- `NumberFormatException` when parsing numeric fields → wrapped with user-friendly message.
- `IOException` for file read/write → wrapped via `PersistenceManager`.
- Invalid input never crashes the application.

## Sample/demonstration data
Five genuine preloaded products are available on first run (Wireless Mouse, USB-C Cable, A4 Notebook, Desktop Stapler, 24-inch Monitor) with associated `StockMovement` records so the dashboard shows real weekly/monthly KPIs. No sales or revenue data is fabricated.

## GitHub
A public GitHub repository is required. Configure the remote (`git remote add origin <URL>`), commit milestones, and push. Never force-push.

## Evidence
The `evidence/` directory holds genuine screenshots, the class diagram source, and build instructions (to be captured during Stage 5).
