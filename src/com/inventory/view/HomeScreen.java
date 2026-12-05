package com.inventory.view;

import com.inventory.controller.InventoryController;

import javax.swing.*;
import java.awt.*;

/**
 * HomeScreen: welcome message and summary statistics (coursework Home Screen requirement).
 */
public class HomeScreen extends JPanel implements MainFrame.Refreshable {
    private final InventoryController controller;
    private final MainFrame frame;
    private JLabel lblProductCount, lblTotalValue, lblLowStock, lblWelcome;

    public HomeScreen(InventoryController controller, MainFrame frame) {
        this.controller = controller;
        this.frame = frame;
        setLayout(new BorderLayout(20, 20));
        setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel header = new JLabel("Retail Inventory & Stock Management", SwingConstants.CENTER);
        header.setFont(new Font("SansSerif", Font.BOLD, 26));
        header.setForeground(new Color(20, 60, 120));

        lblWelcome = new JLabel("Welcome to the inventory management system.", SwingConstants.CENTER);
        lblWelcome.setFont(new Font("SansSerif", Font.PLAIN, 16));

        JPanel stats = new JPanel(new GridLayout(1, 3, 15, 15));
        stats.setBorder(BorderFactory.createTitledBorder("Summary Statistics"));

        lblProductCount = statValue(stats, "Total Products", "0");
        lblTotalValue = statValue(stats, "Total Stock Value", "$0.00");
        lblLowStock = statValue(stats, "Low Stock Items", "0");

        JPanel nav = new JPanel(new GridLayout(6, 1, 10, 10));
        nav.setBorder(BorderFactory.createTitledBorder("Navigation"));
        JButton btnDashboard = button("Admin Dashboard");
        JButton btnProducts = button("Manage Products");
        JButton btnAdd = button("Add Product");
        JButton btnMovement = button("Record Stock Movement");
        JButton btnReorder = button("Low-Stock Reorder Queue");
        JButton btnSearch = button("Search & Sort");
        btnDashboard.addActionListener(e -> frame.showCard(MainFrame.DASHBOARD));
        btnProducts.addActionListener(e -> frame.showCard(MainFrame.PRODUCT_LIST));
        btnAdd.addActionListener(e -> new AddProductForm(frame, controller).setVisible(true));
        btnMovement.addActionListener(e -> new StockMovementForm(frame, controller).setVisible(true));
        btnReorder.addActionListener(e -> frame.showCard(MainFrame.REORDER));
        btnSearch.addActionListener(e -> frame.showCard(MainFrame.SEARCH));
        nav.add(btnDashboard);
        nav.add(btnProducts);
        nav.add(btnAdd);
        nav.add(btnMovement);
        nav.add(btnReorder);
        nav.add(btnSearch);

        add(header, BorderLayout.NORTH);
        add(lblWelcome, BorderLayout.CENTER);
        add(stats, BorderLayout.SOUTH);

        JPanel west = new JPanel(new BorderLayout());
        west.add(nav, BorderLayout.NORTH);
        add(west, BorderLayout.WEST);
    }

    private JLabel statValue(JPanel stats, String label, String value) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 190, 200)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));
        card.setBackground(new Color(245, 248, 252));
        JLabel l = new JLabel(label, SwingConstants.LEFT);
        l.setFont(new Font("SansSerif", Font.PLAIN, 14));
        l.setForeground(Color.GRAY);
        JLabel v = new JLabel(value, SwingConstants.LEFT);
        v.setFont(new Font("SansSerif", Font.BOLD, 22));
        v.setForeground(new Color(20, 60, 120));
        card.add(l, BorderLayout.NORTH);
        card.add(v, BorderLayout.SOUTH);
        stats.add(card);
        return v;
    }

    private JButton button(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("SansSerif", Font.PLAIN, 14));
        b.setFocusPainted(false);
        return b;
    }

    @Override
    public void refresh() {
        lblProductCount.setText(String.valueOf(controller.productCount()));
        lblTotalValue.setText(String.format("$%.2f", controller.totalStockValue()));
        lblLowStock.setText(String.valueOf(controller.lowStockCount()));
        lblWelcome.setText("Welcome — manage your retail inventory. " +
                controller.productCount() + " product(s) tracked.");
    }
}
