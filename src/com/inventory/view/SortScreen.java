package com.inventory.view;

import com.inventory.controller.InventoryController;
import com.inventory.model.InventoryManager;
import com.inventory.model.Product;
import com.inventory.util.DateUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * SortScreen: ascending/descending sort by Total Stock Value (amount equivalent)
 * or Restock Date. Uses merge-style sort via Collections.sort (O(n log n)).
 */
public class SortScreen extends JPanel implements MainFrame.Refreshable {
    private final InventoryController controller;
    private final MainFrame frame;

    private JComboBox<String> cbField;
    private JComboBox<String> cbOrder;
    private DefaultTableModel tableModel;
    private JTable table;
    private JLabel lblInfo;

    public SortScreen(InventoryController controller, MainFrame frame) {
        this.controller = controller;
        this.frame = frame;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Sort Products", SwingConstants.LEFT);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(new Color(20, 60, 120));
        add(title, BorderLayout.NORTH);

        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.LEFT));
        ctrl.setBorder(BorderFactory.createTitledBorder("Sort Options"));
        cbField = new JComboBox<>(new String[]{"Total Stock Value", "Restock Date"});
        cbOrder = new JComboBox<>(new String[]{"Ascending", "Descending"});
        JButton btnSort = new JButton("Apply Sort");
        JButton btnRefresh = new JButton("Refresh (Original Order)");
        btnSort.addActionListener(e -> applySort());
        btnRefresh.addActionListener(e -> refreshOriginal());
        ctrl.add(new JLabel("Sort by:")); ctrl.add(cbField);
        ctrl.add(new JLabel("Order:")); ctrl.add(cbOrder);
        ctrl.add(btnSort); ctrl.add(btnRefresh);
        add(ctrl, BorderLayout.NORTH);

        String[] cols = {"ID", "Product Name", "SKU", "Category", "Qty", "Total Value", "Restock Date"};
        tableModel = new DefaultTableModel(cols, 0);
        table = new JTable(tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Sorted Product List"));
        add(scroll, BorderLayout.CENTER);

        lblInfo = new JLabel("", SwingConstants.LEFT);
        lblInfo.setFont(new Font("SansSerif", Font.ITALIC, 13));
        add(lblInfo, BorderLayout.SOUTH);

        refreshOriginal();
    }

    private void applySort() {
        InventoryManager.SortField field;
        InventoryManager.SortOrder order;
        field = cbField.getSelectedItem().equals("Total Stock Value")
                ? InventoryManager.SortField.TOTAL_STOCK_VALUE
                : InventoryManager.SortField.RESTOCK_DATE;
        order = cbOrder.getSelectedItem().equals("Ascending")
                ? InventoryManager.SortOrder.ASC
                : InventoryManager.SortOrder.DESC;

        controller.sort(field, order);
        List<Product> sorted = controller.getAllProducts(); // now in sorted order
        fillTable(sorted);
        lblInfo.setText("Applied " + order + " sort by " + field +
                " (O(n log n)). View updated.");
        frame.refreshViews();
    }

    private void refreshOriginal() {
        List<Product> all = controller.getAllProducts();
        fillTable(all);
        lblInfo.setText("Showing all " + all.size() + " products (unsorted / insertion order).");
    }

    private void fillTable(List<Product> products) {
        tableModel.setRowCount(0);
        for (Product p : products) {
            tableModel.addRow(new Object[]{
                    p.getId(), p.getProductName(), p.getSku(),
                    p.getCategory().getName(), p.getQuantity(),
                    String.format("$%.2f", p.getTotalStockValue()),
                    DateUtil.display(p.getRestockDate())
            });
        }
    }

    @Override
    public void refresh() {
        fillTable(controller.getAllProducts());
    }
}
