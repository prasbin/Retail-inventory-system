# Manual Testing Checklist — CS5003NI Coursework

Run the app via `java -cp build/classes com.inventory.Main` (JDK 25) at the project root.

**Important:** Only mark a step [x] after you personally observe the described behavior. Automated TestDriver results (29 pass, 0 fail) cover the backend logic but do NOT replace manual GUI verification.

## A. Launch
- [ ] Application launches, shows Home screen with welcome message and summary statistics
- [ ] Five sample products (P001–P005) are preloaded with sample movements (labeled as demonstration data)

## B. Add product
- [ ] Click "Add Product" → Add New Product dialog opens
- [ ] Enter valid data (unique ID, non-empty name, SKU, category, price >= 0, qty >= 0, reorder level >= 0, valid date YYYY-MM-DD) → "Product added successfully."
- [ ] Product appears in Product List table and Dashboard stats update
- [ ] Clicking Add Product again with an existing ID → "Product ID already exists."

## C. Edit product
- [ ] Select a row in Product List → "Edit Selected" → Edit Product dialog pre-filled
- [ ] Change a field (e.g. quantity or price) → "Save Changes" → "Product updated."
- [ ] Updated values appear in Product List and Dashboard

## D. Delete product
- [ ] Select a row → "Delete Selected" → confirm dialog → "Product deleted."
- [ ] Product removed from table; its movements removed from Recent Movements table

## E. Search
- [ ] Binary Search by Product Name → enter exact name → matching product shown
- [ ] Binary Search by Product Name → enter nonexistent name → "No product named '...'"
- [ ] Binary Search by Restock Date → enter a date with multiple products → all products on that date shown (duplicate dates handled)
- [ ] Binary Search by Restock Date → enter a date with no products → "No products restocked on ..."
- [ ] Linear Search → enter a keyword → matches across name/description/SKU shown

## F. Sort
- [ ] Sort by Total Stock Value Ascending → table ordered low→high
- [ ] Sort by Total Stock Value Descending → table ordered high→low
- [ ] Sort by Restock Date Ascending/Descending → table ordered by date accordingly

## G. Record stock movements (ADD / REMOVE / ADJUST)
- [ ] Home → "Record Stock Movement" → dialog opens with product dropdown, type, qty, date, reason
- [ ] Record an ADD movement → quantity increases; movement appears in Recent Movements table
- [ ] Record a REMOVE movement → quantity decreases (not below 0); movement appears in table
- [ ] Record an ADJUST movement → quantity set to absolute value; movement appears in table

## H. Dashboard KPIs update
- [ ] After recording movements, open Dashboard → Weekly/Monthly KPI cards reflect units added, units removed, movement count from genuine movement data
- [ ] Recent Movements table shows the newly recorded movement

## I. Low-stock reorder queue
- [ ] Add/edit a product with quantity <= reorderLevel → product appears in Reorder Queue table
- [ ] Record a movement that raises quantity above reorderLevel → product leaves the queue
- [ ] Queue ordered by most-recently-changed (FIFO)

## J. Validation messages
- [ ] Empty product name → error: "Product name cannot be empty."
- [ ] Negative unit price → error: "Unit price cannot be negative."
- [ ] Negative quantity → error: "Quantity cannot be negative."
- [ ] Invalid date format → error: "Invalid date format. Use YYYY-MM-DD."
- [ ] Duplicate category → error: "Duplicate category '...' already exists."
- [ ] Duplicate product ID → "Product ID already exists."

## K. Persistence
- [ ] Close the application completely
- [ ] Reopen → previously added products and recorded movements are still present (loaded from `data/inventory.dat`)

## L. Carousel
- [ ] Dashboard → Recently Added Products horizontal carousel shows recently added product cards (name, SKU, category, qty, value, restock date)
