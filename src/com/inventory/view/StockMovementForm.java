package com.inventory.view;

import com.inventory.controller.InventoryController;
import com.inventory.model.InventoryManager;
import com.inventory.model.Product;
import com.inventory.model.StockMovement;
import com.inventory.util.DateUtil;
import com.inventory.util.ExceptionUtil;
import com.inventory.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * StockMovementForm: record a genuine stock movement (ADD / REMOVE / ADJUST)
 * for an existing product. Updates product quantity, the LinkedList reorder
 * queue, and the StockMovement log used for weekly/monthly KPIs.
 */
public class StockMovementForm extends JDialog {
    private final InventoryController controller;
    private final MainFrame frame;
    private boolean saved = false;

    private JComboBox<Product> cbProduct;
    private JComboBox<StockMovement.Type> cbType;
    private JTextField tfQuantity, tfDate, tfReason;

    public StockMovementForm(MainFrame frame, InventoryController controller) {
        super(frame, "Record Stock Movement", true);
        this.frame = frame;
        this.controller = controller;
        setSize(520, 360);
        setLocationRelativeTo(frame);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        cbProduct = new JComboBox<>();
        refreshProductList();

        cbType = new JComboBox<>(StockMovement.Type.values());
        tfQuantity = field("1");
        tfDate = field(DateUtil.input(LocalDate.now()));
        tfReason = field("");

        form.add(new JLabel("Product *:")); form.add(cbProduct);
        form.add(new JLabel("Movement Type *:")); form.add(cbType);
        form.add(new JLabel("Quantity * (>0):")); form.add(tfQuantity);
        form.add(new JLabel("Date * (YYYY-MM-DD):")); form.add(tfDate);
        form.add(new JLabel("Reason:")); form.add(tfReason);

        add(form, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCancel = new JButton("Cancel");
        JButton btnSave = new JButton("Record Movement");
        btnSave.addActionListener(e -> save());
        btnCancel.addActionListener(e -> dispose());
        btns.add(btnCancel);
        btns.add(btnSave);
        add(btns, BorderLayout.SOUTH);
    }

    /** Refresh the product dropdown from the current catalog. */
    public void refreshProductList() {
        cbProduct.removeAllItems();
        List<Product> products = controller.getAllProducts();
        for (Product p : products) {
            cbProduct.addItem(p);
        }
        if (products.isEmpty()) {
            cbProduct.addItem(null);
        }
    }

    private JTextField field(String def) {
        JTextField tf = new JTextField(def);
        return tf;
    }

    public boolean isSaved() { return saved; }

    private void save() {
        try {
            Product product = (Product) cbProduct.getSelectedItem();
            if (product == null) {
                throw new ValidationUtil.ValidationException("No products available. Add a product first.");
            }

            StockMovement.Type type = (StockMovement.Type) cbType.getSelectedItem();
            String qtyStr = tfQuantity.getText().trim();
            String dateStr = tfDate.getText().trim();
            String reason = tfReason.getText().trim();

            ValidationUtil.validateQuantity(qtyStr);
            int quantity = Integer.parseInt(qtyStr);
            if (quantity <= 0) {
                throw new ValidationUtil.ValidationException("Quantity must be greater than 0 for a stock movement.");
            }
            LocalDate date = ValidationUtil.validateDate(dateStr);

            String movementId = "MOV-" + product.getId() + "-" + System.currentTimeMillis();

            boolean ok = controller.recordMovement(
                    movementId, product.getId(), type, quantity, date, reason);
            if (!ok) {
                JOptionPane.showMessageDialog(this, "Failed to record movement. Product not found.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            saved = true;
            try {
                controller.save(); // persist movement + updated quantity
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Recorded but failed to persist: " + ex.getMessage());
            }
            JOptionPane.showMessageDialog(this, "Stock movement recorded.");
            frame.refreshViews(); // refresh dashboard KPIs, reorder queue, product list
            refreshProductList();
            dispose();
        } catch (ValidationUtil.ValidationException e) {
            JOptionPane.showMessageDialog(this, "Validation error: " + e.getMessage(),
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
