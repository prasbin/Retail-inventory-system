package com.inventory.view;

import com.inventory.controller.InventoryController;
import com.inventory.model.InventoryManager;
import com.inventory.model.Product;
import com.inventory.util.DateUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * SearchScreen: searching and sorting functionality.
 *
 * Layout (responsive, no clipping):
 *   ROW 1 — Search panels: Binary Search (Product Name), Binary Search (Restock Date),
 *           Linear Search (Partial Match). Wraps to multiple rows on narrow windows.
 *   ROW 2 — Sort Products panel (separate row, never shares cramped space with search):
 *           2 x 2 buttons — Value ▲/▼, Date ▲/▼.
 *   ROW 3 — Results table in a scrollable JScrollPane.
 *
 * The entire top-controls section is vertically scrollable so the Sort Products panel
 * is always reachable even when the window is short or narrow.
 *
 * Sorting delegates to the existing controller/model (InventoryController.sort /
 * InventoryManager.sort) — no sorting logic is duplicated here.
 */
public class SearchScreen extends JPanel implements MainFrame.Refreshable {
    private final InventoryController controller;
    private final MainFrame frame;

    private JTextField tfNameQuery, tfDateQuery, tfLinearQuery;
    private DefaultTableModel resultModel;
    private JTable resultTable;
    private JLabel lblInfo;

    public SearchScreen(InventoryController controller, MainFrame frame) {
        this.controller = controller;
        this.frame = frame;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Search & Sort Products", SwingConstants.LEFT);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(new Color(20, 60, 120));
        add(title, BorderLayout.NORTH);

        // ---- Top controls: vertically stacked, scrollable if needed ----
        JPanel topControls = new JPanel();
        topControls.setLayout(new BoxLayout(topControls, BoxLayout.Y_AXIS));

        // ROW 1: Search panels (may wrap on narrow windows)
        JPanel searchPanelsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        searchPanelsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        searchPanelsRow.add(binaryNamePanel());
        searchPanelsRow.add(binaryDatePanel());
        searchPanelsRow.add(linearPanel());
        topControls.add(searchPanelsRow);

        // ROW 2: Sort Products panel — separate row, always fully accessible
        topControls.add(Box.createVerticalStrut(6));
        topControls.add(sortPanel());

        // Make top controls vertically scrollable if they exceed window height
        JScrollPane topScroll = new JScrollPane(topControls);
        topScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        topScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        topScroll.setPreferredSize(new Dimension(0, 230));
        topScroll.setBorder(BorderFactory.createEmptyBorder());
        add(topScroll, BorderLayout.NORTH);

        // ---- ROW 3: Results table (independently scrollable) ----
        String[] cols = {"ID", "Product Name", "SKU", "Category", "Qty", "Total Value", "Restock Date"};
        resultModel = new DefaultTableModel(cols, 0);
        resultTable = new JTable(resultModel);
        resultTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        JScrollPane scroll = new JScrollPane(resultTable);
        scroll.setBorder(BorderFactory.createTitledBorder("Search Results"));
        scroll.setPreferredSize(new Dimension(0, 260));
        add(scroll, BorderLayout.CENTER);

        lblInfo = new JLabel("", SwingConstants.LEFT);
        lblInfo.setFont(new Font("SansSerif", Font.ITALIC, 13));
        add(lblInfo, BorderLayout.SOUTH);
    }

    /* ---------- Binary Search by Name panel ---------- */
    private JPanel binaryNamePanel() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(BorderFactory.createTitledBorder("Binary Search — Product Name"));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tfNameQuery = new JTextField(15);
        JButton btn = new JButton("Search");
        btn.addActionListener(e -> searchByName());
        top.add(new JLabel("Enter product name:"));
        top.add(tfNameQuery);
        top.add(btn);
        p.add(top, BorderLayout.NORTH);
        JLabel note = new JLabel("Requires name-sorted data (sorted internally). O(log n).");
        note.setFont(new Font("SansSerif", Font.ITALIC, 11));
        note.setForeground(Color.GRAY);
        p.add(note, BorderLayout.SOUTH);
        return p;
    }

    private void searchByName() {
        String q = tfNameQuery.getText().trim();
        if (q.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a product name.");
            return;
        }
        Product found = controller.binarySearchByName(q);
        showResult(found == null ? List.of() : List.of(found),
                found == null ? "No product named '" + q + "' (Binary Search)."
                              : "Binary Search found exact match.");
    }

    /* ---------- Binary Search by Date panel ---------- */
    private JPanel binaryDatePanel() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(BorderFactory.createTitledBorder("Binary Search — Restock Date"));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tfDateQuery = new JTextField(12);
        JButton btn = new JButton("Search");
        btn.addActionListener(e -> searchByDate());
        top.add(new JLabel("Enter date (YYYY-MM-DD):"));
        top.add(tfDateQuery);
        top.add(btn);
        p.add(top, BorderLayout.NORTH);
        JLabel note = new JLabel("Sorted by date (then name). Handles duplicate dates. O(log n).");
        note.setFont(new Font("SansSerif", Font.ITALIC, 11));
        note.setForeground(Color.GRAY);
        p.add(note, BorderLayout.SOUTH);
        return p;
    }

    private void searchByDate() {
        String s = tfDateQuery.getText().trim();
        if (s.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a date.");
            return;
        }
        try {
            LocalDate d = LocalDate.parse(s, java.time.format.DateTimeFormatter.ISO_DATE);
            List<Product> found = controller.binarySearchByDate(d);
            showResult(found, found.isEmpty()
                    ? "No products restocked on " + d + " (Binary Search)."
                    : "Binary Search found " + found.size() + " product(s) on " + d + ".");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Invalid date. Use YYYY-MM-DD.");
        }
    }

    /* ---------- Linear Search panel ---------- */
    private JPanel linearPanel() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(BorderFactory.createTitledBorder("Linear Search — Partial Match"));
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        tfLinearQuery = new JTextField(15);
        JButton btn = new JButton("Search");
        btn.addActionListener(e -> linearSearch());
        top.add(new JLabel("Enter keyword (name / description / SKU):"));
        top.add(tfLinearQuery);
        top.add(btn);
        p.add(top, BorderLayout.NORTH);
        JLabel note = new JLabel("Case-insensitive contains match across name, description, SKU. O(n).");
        note.setFont(new Font("SansSerif", Font.ITALIC, 11));
        note.setForeground(Color.GRAY);
        p.add(note, BorderLayout.SOUTH);
        return p;
    }

    private void linearSearch() {
        String q = tfLinearQuery.getText().trim();
        List<Product> found = controller.linearSearch(q);
        showResult(found, "Linear Search found " + found.size() +
                " matching product(s) for '" + q + "'.");
    }

    /* ---------- Sort Products panel (separate row, 2 x 2 buttons) ---------- */
    private JPanel sortPanel() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(BorderFactory.createTitledBorder("Sort Products"));
        JPanel btns = new JPanel(new GridLayout(2, 2, 6, 6));
        btns.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton btnValueAsc = new JButton("Value \u25B2");
        JButton btnValueDesc = new JButton("Value \u25BC");
        JButton btnDateAsc = new JButton("Date \u25B2");
        JButton btnDateDesc = new JButton("Date \u25BC");
        btnValueAsc.addActionListener(e -> applySort(InventoryManager.SortField.TOTAL_STOCK_VALUE, InventoryManager.SortOrder.ASC, "Total Stock Value — Ascending"));
        btnValueDesc.addActionListener(e -> applySort(InventoryManager.SortField.TOTAL_STOCK_VALUE, InventoryManager.SortOrder.DESC, "Total Stock Value — Descending"));
        btnDateAsc.addActionListener(e -> applySort(InventoryManager.SortField.RESTOCK_DATE, InventoryManager.SortOrder.ASC, "Restock Date — Ascending"));
        btnDateDesc.addActionListener(e -> applySort(InventoryManager.SortField.RESTOCK_DATE, InventoryManager.SortOrder.DESC, "Restock Date — Descending"));
        btns.add(btnValueAsc);
        btns.add(btnValueDesc);
        btns.add(btnDateAsc);
        btns.add(btnDateDesc);
        p.add(btns, BorderLayout.CENTER);
        JLabel note = new JLabel("Sorts all products via controller (O(n log n)). Results shown below.");
        note.setFont(new Font("SansSerif", Font.ITALIC, 11));
        note.setForeground(Color.GRAY);
        p.add(note, BorderLayout.SOUTH);
        return p;
    }

    private void applySort(InventoryManager.SortField field, InventoryManager.SortOrder order, String label) {
        controller.sort(field, order);
        List<Product> sorted = controller.getAllProducts();
        showResult(sorted, "Applied " + label + " (" + sorted.size() + " product(s)).");
    }

    private void showResult(List<Product> products, String info) {
        resultModel.setRowCount(0);
        for (Product p : products) {
            resultModel.addRow(new Object[]{
                    p.getId(), p.getProductName(), p.getSku(),
                    p.getCategory().getName(), p.getQuantity(),
                    String.format("$%.2f", p.getTotalStockValue()),
                    DateUtil.display(p.getRestockDate())
            });
        }
        lblInfo.setText(info);
        frame.refreshViews();
    }

    @Override
    public void refresh() {
        // no-op; results driven by user action
    }
}
