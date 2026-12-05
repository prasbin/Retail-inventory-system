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
 *   - Binary Search by Product Name (data sorted by name first)
 *   - Binary Search by Restock Date (handles duplicate dates)
 *   - Linear Search partial match across Product Name, Description, SKU
 *   - Sort by Total Stock Value / Restock Date, Ascending / Descending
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

        JPanel panels = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        panels.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        panels.add(binaryNamePanel());
        panels.add(binaryDatePanel());
        panels.add(linearPanel());
        panels.add(sortPanel());

        add(panels, BorderLayout.NORTH);

        String[] cols = {"ID", "Product Name", "SKU", "Category", "Qty", "Total Value", "Restock Date"};
        resultModel = new DefaultTableModel(cols, 0);
        resultTable = new JTable(resultModel);
        resultTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        JScrollPane scroll = new JScrollPane(resultTable);
        scroll.setBorder(BorderFactory.createTitledBorder("Search Results"));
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

    /* ---------- Sort panel ---------- */
    private JPanel sortPanel() {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBorder(BorderFactory.createTitledBorder("Sort Products"));
        JPanel btns = new JPanel(new GridLayout(2, 2, 6, 6));
        JButton btnValueAsc = new JButton("Value ▲");
        JButton btnValueDesc = new JButton("Value ▼");
        JButton btnDateAsc = new JButton("Date ▲");
        JButton btnDateDesc = new JButton("Date ▼");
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
