package com.inventory.view;

import com.inventory.controller.InventoryController;
import com.inventory.model.Product;
import com.inventory.util.DateUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * ReorderQueueScreen: demonstrates the LinkedList reorder queue.
 *
 * Products at/below their reorderLevel are maintained in a FIFO LinkedList
 * (reorderQueue) whenever quantities change via CRUD or stock movements.
 * This screen displays the queue so a store clerk knows what to restock.
 */
public class ReorderQueueScreen extends JPanel implements MainFrame.Refreshable {
    private final InventoryController controller;
    private DefaultTableModel tableModel;
    private JTable table;

    public ReorderQueueScreen(InventoryController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Low-Stock Reorder Queue (LinkedList — FIFO)", SwingConstants.LEFT);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(new Color(20, 60, 120));
        add(title, BorderLayout.NORTH);

        JLabel note = new JLabel(
                "Products with quantity &lt;= reorderLevel are queued here in the order they were detected. "
                + "The queue updates automatically on every quantity change.", SwingConstants.LEFT);
        note.setFont(new Font("SansSerif", Font.ITALIC, 13));
        note.setForeground(Color.GRAY);
        add(note, BorderLayout.NORTH);

        String[] cols = {"Position", "ID", "Product Name", "SKU", "Category", "Qty", "Reorder Lvl", "Restock Date"};
        tableModel = new DefaultTableModel(cols, 0);
        table = new JTable(tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Reorder Queue"));
        add(scroll, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRefresh = new JButton("Refresh");
        JButton btnDashboard = new JButton("Dashboard");
        btnRefresh.addActionListener(e -> refresh());
        btnDashboard.addActionListener(e -> {
            // cast to MainFrame to navigate
            javax.swing.SwingUtilities.getWindowAncestor(this);
            // navigate via top-level frame
            java.awt.Window w = javax.swing.SwingUtilities.getWindowAncestor(this);
            if (w instanceof MainFrame) ((MainFrame) w).showCard(MainFrame.DASHBOARD);
        });
        btns.add(btnRefresh);
        btns.add(btnDashboard);
        add(btns, BorderLayout.SOUTH);

        refresh();
    }

    @Override
    public void refresh() {
        tableModel.setRowCount(0);
        List<Product> queue = controller.getReorderQueue();
        int pos = 1;
        for (Product p : queue) {
            tableModel.addRow(new Object[]{
                    pos++, p.getId(), p.getProductName(), p.getSku(),
                    p.getCategory().getName(), p.getQuantity(), p.getReorderLevel(),
                    DateUtil.display(p.getRestockDate())
            });
        }
        if (queue.isEmpty()) {
            tableModel.addRow(new Object[]{"—", "—", "No low-stock items", "—", "—", "—", "—", "—"});
        }
    }
}
