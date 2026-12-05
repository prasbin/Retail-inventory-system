package com.inventory.view;

import com.inventory.controller.InventoryController;
import com.inventory.model.InventoryManager;
import com.inventory.model.InventoryManager.KpiSummary;
import com.inventory.model.Product;
import com.inventory.model.StockMovement;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.List;
import java.util.Locale;
import java.util.Queue;

/**
 * DashboardScreen: admin dashboard with real-time data.
 * Displays total records, total stock value, low-stock count, a horizontal
 * Recently Added Products carousel (Queue), recent movements table, and
 * weekly/monthly KPIs computed from genuine StockMovement data.
 */
public class DashboardScreen extends JPanel implements MainFrame.Refreshable {
    private final InventoryController controller;
    private final MainFrame frame;

    private JLabel lblProductCount, lblTotalValue, lblLowStock, lblRecentlyCount;
    private JPanel carouselPanel;          // horizontal carousel of recently added
    private JTable movementsTable;
    private DefaultTableModel movementsModel;
    private JLabel lblWeekUnitsAdded, lblWeekUnitsRemoved, lblWeekMovements;
    private JLabel lblMonthUnitsAdded, lblMonthUnitsRemoved, lblMonthMovements;

    public DashboardScreen(InventoryController controller, MainFrame frame) {
        this.controller = controller;
        this.frame = frame;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel north = new JPanel(new BorderLayout(0, 4));
        JLabel title = new JLabel("Admin Dashboard — Real-Time Stock Overview", SwingConstants.LEFT);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(new Color(20, 60, 120));
        JLabel sampleNote = new JLabel(
                "Demonstration data: 5 sample products with associated stock movements are preloaded on first run.");
        sampleNote.setFont(new Font("SansSerif", Font.ITALIC, 12));
        sampleNote.setForeground(Color.GRAY);
        north.add(title, BorderLayout.NORTH);
        north.add(sampleNote, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        // Top stats row
        JPanel stats = new JPanel(new GridLayout(1, 4, 10, 10));
        stats.setBorder(BorderFactory.createTitledBorder("Key Statistics"));
        lblProductCount = stat("Total Products", "0");
        lblTotalValue = stat("Total Stock Value", "$0.00");
        lblLowStock = stat("Low Stock Items", "0");
        lblRecentlyCount = stat("Recently Added", "0");
        stats.add(lblProductCount);
        stats.add(lblTotalValue);
        stats.add(lblLowStock);
        stats.add(lblRecentlyCount);
        add(stats, BorderLayout.NORTH);

        // Center: carousel (top) + recent movements (bottom)
        JPanel center = new JPanel(new BorderLayout(10, 10));

        // Recently Added carousel (Queue<Product>) — visible horizontal list
        JPanel carouselWrapper = new JPanel(new BorderLayout());
        carouselWrapper.setBorder(BorderFactory.createTitledBorder(
                "Recently Added Products (Queue — FIFO carousel)"));
        carouselPanel = new JPanel();
        carouselPanel.setLayout(new BoxLayout(carouselPanel, BoxLayout.X_AXIS));
        carouselPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JScrollPane carouselScroll = new JScrollPane(carouselPanel);
        carouselScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
        carouselScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        carouselScroll.setPreferredSize(new Dimension(0, 170));
        carouselWrapper.add(carouselScroll, BorderLayout.CENTER);

        // Recent movements table
        String[] movCols = {"Date", "Type", "Product ID", "Qty", "Reason"};
        movementsModel = new DefaultTableModel(movCols, 0);
        movementsTable = new JTable(movementsModel);
        movementsTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        JScrollPane movScroll = new JScrollPane(movementsTable);
        movScroll.setBorder(BorderFactory.createTitledBorder("Recent Stock Movements"));
        movScroll.setPreferredSize(new Dimension(0, 220));

        JPanel leftCol = new JPanel(new BorderLayout(0, 10));
        leftCol.add(carouselWrapper, BorderLayout.NORTH);
        leftCol.add(movScroll, BorderLayout.CENTER);

        // Right col: KPIs
        JPanel kpiPanel = new JPanel(new GridLayout(2, 1, 0, 10));
        kpiPanel.setBorder(BorderFactory.createTitledBorder("Weekly / Monthly KPIs (genuine movements)"));

        JPanel weekly = kpiCard("This Week", new String[]{"$weekAdd", "$weekRem", "$weekMov"});
        lblWeekUnitsAdded = weeklyComp(weekly, 0);
        lblWeekUnitsRemoved = weeklyComp(weekly, 1);
        lblWeekMovements = weeklyComp(weekly, 2);

        JPanel monthly = kpiCard("This Month", new String[]{"$monthAdd", "$monthRem", "$monthMov"});
        lblMonthUnitsAdded = monthlyComp(monthly, 0);
        lblMonthUnitsRemoved = monthlyComp(monthly, 1);
        lblMonthMovements = monthlyComp(monthly, 2);

        kpiPanel.add(weekly);
        kpiPanel.add(monthly);

        center.add(leftCol, BorderLayout.CENTER);
        center.add(kpiPanel, BorderLayout.EAST);

        add(center, BorderLayout.CENTER);

        // Bottom: refresh button
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnRefresh = new JButton("Refresh Data");
        btnRefresh.addActionListener(e -> refresh());
        bottom.add(btnRefresh);
        add(bottom, BorderLayout.SOUTH);
    }

    private JLabel stat(String label, String value) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 190, 200)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        card.setBackground(new Color(245, 248, 252));
        JLabel l = new JLabel(label, SwingConstants.LEFT);
        l.setFont(new Font("SansSerif", Font.PLAIN, 13));
        l.setForeground(Color.GRAY);
        JLabel v = new JLabel(value, SwingConstants.LEFT);
        v.setFont(new Font("SansSerif", Font.BOLD, 20));
        v.setForeground(new Color(20, 60, 120));
        card.add(l, BorderLayout.NORTH);
        card.add(v, BorderLayout.SOUTH);
        return v; // return the value label for updating
    }

    // Build a KPI card with three metric rows; returns panel, caller stores specific labels
    private JPanel kpiCard(String title, String[] keys) {
        JPanel card = new JPanel(new GridLayout(3, 2, 8, 4));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(title),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        String[] labels = {"Units Added", "Units Removed", "Movement Count"};
        for (int i = 0; i < 3; i++) {
            card.add(new JLabel(labels[i], SwingConstants.LEFT));
            JLabel v = new JLabel("0", SwingConstants.LEFT);
            v.setFont(new Font("SansSerif", Font.BOLD, 15));
            card.add(v);
        }
        return card;
    }

    private JLabel weeklyComp(JPanel card, int idx) {
        return (JLabel) card.getComponent(1 + idx * 2);
    }
    private JLabel monthlyComp(JPanel card, int idx) {
        return (JLabel) card.getComponent(1 + idx * 2);
    }

    @Override
    public void refresh() {
        // Stats
        lblProductCount.setText(String.valueOf(controller.productCount()));
        lblTotalValue.setText(String.format("$%.2f", controller.totalStockValue()));
        lblLowStock.setText(String.valueOf(controller.lowStockCount()));

        // Recently Added carousel (Queue)
        carouselPanel.removeAll();
        Queue<Product> queue = controller.getRecentlyAdded();
        int shown = 0;
        for (Product p : queue) {
            carouselPanel.add(carouselCard(p));
            shown++;
        }
        lblRecentlyCount.setText(String.valueOf(shown));
        if (shown == 0) {
            carouselPanel.add(new JLabel("  No recently added products."));
        }
        carouselPanel.revalidate();
        carouselPanel.repaint();

        // Recent movements table
        movementsModel.setRowCount(0);
        List<StockMovement> movements = controller.getMovements();
        int limit = Math.min(movements.size(), 15);
        for (int i = movements.size() - limit; i < movements.size(); i++) {
            StockMovement m = movements.get(i);
            movementsModel.addRow(new Object[]{
                    m.getDate(), m.getType(), m.getProductId(),
                    m.getQuantityChanged(), m.getReason()
            });
        }

        // KPIs
        LocalDate now = java.time.LocalDate.now();
        WeekFields wf = WeekFields.of(Locale.getDefault());
        LocalDate weekStart = now.with(wf.dayOfWeek(), 1); // Monday start
        KpiSummary wk = controller.computeWeeklyKpi(weekStart);
        lblWeekUnitsAdded.setText(String.valueOf(wk.unitsAdded));
        lblWeekUnitsRemoved.setText(String.valueOf(wk.unitsRemoved));
        lblWeekMovements.setText(String.valueOf(wk.movementCount));

        KpiSummary mo = controller.computeMonthlyKpi(now.getYear(), now.getMonthValue());
        lblMonthUnitsAdded.setText(String.valueOf(mo.unitsAdded));
        lblMonthUnitsRemoved.setText(String.valueOf(mo.unitsRemoved));
        lblMonthMovements.setText(String.valueOf(mo.movementCount));
    }

    private JPanel carouselCard(Product p) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(150, 170, 190)),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(190, 140));
        card.setMaximumSize(new Dimension(210, 160));

        JLabel name = new JLabel(p.getProductName());
        name.setFont(new Font("SansSerif", Font.BOLD, 14));
        name.setForeground(new Color(20, 60, 120));
        JLabel sku = new JLabel("SKU: " + p.getSku());
        sku.setFont(new Font("SansSerif", Font.PLAIN, 11));
        sku.setForeground(Color.GRAY);
        JLabel cat = new JLabel("Category: " + p.getCategory().getName());
        cat.setFont(new Font("SansSerif", Font.PLAIN, 11));
        JLabel qty = new JLabel("Qty: " + p.getQuantity());
        JLabel val = new JLabel(String.format("Value: $%.2f", p.getTotalStockValue()));
        val.setFont(new Font("SansSerif", Font.BOLD, 13));
        val.setForeground(new Color(0, 120, 80));
        JLabel date = new JLabel("Restocked: " + com.inventory.util.DateUtil.display(p.getRestockDate()));
        date.setFont(new Font("SansSerif", Font.ITALIC, 10));
        date.setForeground(Color.GRAY);

        card.add(name);
        card.add(Box.createVerticalStrut(4));
        card.add(sku);
        card.add(cat);
        card.add(Box.createVerticalStrut(6));
        card.add(qty);
        card.add(val);
        card.add(Box.createVerticalStrut(6));
        card.add(date);
        return card;
    }
}
