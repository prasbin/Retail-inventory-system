package com.inventory.view;

import com.inventory.controller.InventoryController;
import com.inventory.model.Product;
import com.inventory.model.ProductCategory;
import com.inventory.util.DateUtil;
import com.inventory.util.ExceptionUtil;
import com.inventory.util.ValidationUtil;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * ProductListScreen: read/display all products plus Add, Edit, Delete actions.
 */
public class ProductListScreen extends JPanel implements MainFrame.Refreshable {
    private final InventoryController controller;
    private final MainFrame frame;
    private DefaultTableModel tableModel;
    private JTable table;

    public ProductListScreen(InventoryController controller, MainFrame frame) {
        this.controller = controller;
        this.frame = frame;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Product Records (CRUD)", SwingConstants.LEFT);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(new Color(20, 60, 120));
        add(title, BorderLayout.NORTH);

        String[] cols = {"ID", "Product Name", "SKU", "Category", "Qty", "Reorder Lvl",
                "Unit Price", "Total Value", "Restock Date", "Low Stock"};
        tableModel = new DefaultTableModel(cols, 0);
        table = new JTable(tableModel);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAdd = new JButton("Add Product");
        JButton btnEdit = new JButton("Edit Selected");
        JButton btnDelete = new JButton("Delete Selected");
        JButton btnRefresh = new JButton("Refresh");
        JButton btnDashboard = new JButton("Dashboard");

        btnAdd.addActionListener(e -> frame.showCard(MainFrame.ADD_PRODUCT));
        btnEdit.addActionListener(e -> editSelected());
        btnDelete.addActionListener(e -> deleteSelected());
        btnRefresh.addActionListener(e -> refresh());
        btnDashboard.addActionListener(e -> frame.showCard(MainFrame.DASHBOARD));

        btns.add(btnAdd);
        btns.add(btnEdit);
        btns.add(btnDelete);
        btns.add(btnRefresh);
        btns.add(btnDashboard);
        add(btns, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        tableModel.setRowCount(0);
        List<Product> products = controller.getAllProducts();
        for (Product p : products) {
            tableModel.addRow(new Object[]{
                    p.getId(), p.getProductName(), p.getSku(),
                    p.getCategory().getName(), p.getQuantity(), p.getReorderLevel(),
                    String.format("$%.2f", p.getUnitPrice()),
                    String.format("$%.2f", p.getTotalStockValue()),
                    DateUtil.display(p.getRestockDate()),
                    p.isLowStock() ? "YES" : "no"
            });
        }
        // resize columns to content
        for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(110);
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a product to edit.");
            return;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        Product p = controller.findProduct(id);
        if (p == null) return;
        EditProductForm dialog = new EditProductForm(frame, controller, p);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            refresh();
            frame.refreshViews();
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a product to delete.");
            return;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete product '" + name + "' (" + id + ") and its movements?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            boolean ok = controller.deleteProduct(id);
            if (ok) {
                refresh();
                frame.refreshViews();
                JOptionPane.showMessageDialog(this, "Product deleted.");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete product.");
            }
        }
    }
}
