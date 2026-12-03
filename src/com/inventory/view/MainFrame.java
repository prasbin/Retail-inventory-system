package com.inventory.view;

import com.inventory.controller.InventoryController;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * MainFrame is the root JFrame (View layer). It uses CardLayout to switch between
 * screens and maintains a registry of refreshable panels so the dashboard and
 * product list dynamically refresh after CRUD operations and stock movements.
 */
public class MainFrame extends JFrame {

    private final InventoryController controller;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final List<Refreshable> refreshables = new ArrayList<>();

    public static final String HOME = "HOME";
    public static final String DASHBOARD = "DASHBOARD";
    public static final String PRODUCT_LIST = "PRODUCT_LIST";
    public static final String ADD_PRODUCT = "ADD_PRODUCT";
    public static final String EDIT_PRODUCT = "EDIT_PRODUCT";
    public static final String SEARCH = "SEARCH";
    public static final String SORT = "SORT";
    public static final String REORDER = "REORDER";

    public MainFrame(InventoryController controller) {
        this.controller = controller;
        setTitle("Retail Inventory & Stock Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));

        cardPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(cardPanel, BorderLayout.CENTER);

        // Instantiate screens
        HomeScreen home = new HomeScreen(controller, this);
        DashboardScreen dashboard = new DashboardScreen(controller, this);
        ProductListScreen productList = new ProductListScreen(controller, this);
        SearchScreen search = new SearchScreen(controller, this);
        SortScreen sort = new SortScreen(controller, this);
        ReorderQueueScreen reorder = new ReorderQueueScreen(controller);

        addCard(HOME, home);
        addCard(DASHBOARD, dashboard);
        addCard(PRODUCT_LIST, productList);
        addCard(SEARCH, search);
        addCard(SORT, sort);
        addCard(REORDER, reorder);

        registerRefreshable(home);
        registerRefreshable(dashboard);
        registerRefreshable(productList);
        registerRefreshable(search);
        registerRefreshable(sort);
        registerRefreshable(reorder);

        showCard(HOME);
    }

    public InventoryController getController() { return controller; }

    public void registerRefreshable(Refreshable r) {
        refreshables.add(r);
    }

    public void refreshViews() {
        for (Refreshable r : refreshables) {
            r.refresh();
        }
    }

    public void showCard(String name) {
        cardLayout.show(cardPanel, name);
        refreshViews();
    }

    public void addCard(String name, JComponent panel) {
        cardPanel.add(panel, name);
    }

    public interface Refreshable {
        void refresh();
    }
}
