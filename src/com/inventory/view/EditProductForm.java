package com.inventory.view;

import com.inventory.controller.InventoryController;
import com.inventory.model.Product;
import com.inventory.model.ProductCategory;
import com.inventory.util.DateUtil;
import com.inventory.util.ValidationUtil;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * EditProductForm: edit an existing product. Updates push to the adjustment-history Stack.
 */
public class EditProductForm extends JDialog {
    private final InventoryController controller;
    private final MainFrame frame;
    private boolean saved = false;

    private JTextField tfId, tfName, tfDesc, tfSku, tfPrice, tfQty, tfReorder, tfDate;
    private JComboBox<ProductCategory> cbCategory;

    public EditProductForm(MainFrame frame, InventoryController controller, Product product) {
        super(frame, "Edit Product", true);
        this.frame = frame;
        this.controller = controller;
        setSize(520, 480);
        setLocationRelativeTo(frame);
        setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        tfId = field(product.getId()); tfId.setEditable(false);
        tfName = field(product.getProductName());
        tfDesc = field(product.getDescription());
        tfSku = field(product.getSku());
        tfPrice = field(String.valueOf(product.getUnitPrice()));
        tfQty = field(String.valueOf(product.getQuantity()));
        tfReorder = field(String.valueOf(product.getReorderLevel()));
        tfDate = field(DateUtil.input(product.getRestockDate()));

        List<ProductCategory> cats = controller.getCategories();
        cbCategory = new JComboBox<>();
        for (ProductCategory c : cats) cbCategory.addItem(c);
        cbCategory.setSelectedItem(product.getCategory());

        form.add(new JLabel("Product ID:")); form.add(tfId);
        form.add(new JLabel("Product Name *:")); form.add(tfName);
        form.add(new JLabel("Description:")); form.add(tfDesc);
        form.add(new JLabel("SKU *:")); form.add(tfSku);
        form.add(new JLabel("Category:")); form.add(cbCategory);
        form.add(new JLabel("Unit Price * (>=0):")); form.add(tfPrice);
        form.add(new JLabel("Quantity * (>=0):")); form.add(tfQty);
        form.add(new JLabel("Reorder Level (>=0):")); form.add(tfReorder);
        form.add(new JLabel("Restock Date * (YYYY-MM-DD):")); form.add(tfDate);

        add(form, BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCancel = new JButton("Cancel");
        JButton btnSave = new JButton("Save Changes");
        btnSave.addActionListener(e -> save(product));
        btnCancel.addActionListener(e -> dispose());
        btns.add(btnCancel);
        btns.add(btnSave);
        add(btns, BorderLayout.SOUTH);
    }

    private JTextField field(String def) {
        JTextField tf = new JTextField(def);
        return tf;
    }

    public boolean isSaved() { return saved; }

    private void save(Product original) {
        try {
            String id = tfId.getText().trim();
            String name = tfName.getText().trim();
            String desc = tfDesc.getText().trim();
            String sku = tfSku.getText().trim();
            ProductCategory cat = (ProductCategory) cbCategory.getSelectedItem();
            String price = tfPrice.getText().trim();
            String qty = tfQty.getText().trim();
            String reorder = tfReorder.getText().trim();
            String date = tfDate.getText().trim();

            ValidationUtil.validateProductName(name);
            ValidationUtil.validateSku(sku);
            ValidationUtil.validateUnitPrice(price);
            ValidationUtil.validateQuantity(qty);
            ValidationUtil.validateReorderLevel(reorder);
            ValidationUtil.validateDate(date);

            boolean ok = controller.updateProduct(id, name, desc, sku, cat,
                    price, qty, reorder, date);
            if (ok) {
                saved = true;
                try {
                    controller.save();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this,
                            "Saved but failed to persist: " + ex.getMessage());
                }
                JOptionPane.showMessageDialog(this, "Product updated.");
                frame.refreshViews(); // refresh dashboard & other views after CRUD
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Update failed.");
            }
        } catch (ValidationUtil.ValidationException e) {
            JOptionPane.showMessageDialog(this, "Validation error: " + e.getMessage(),
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
