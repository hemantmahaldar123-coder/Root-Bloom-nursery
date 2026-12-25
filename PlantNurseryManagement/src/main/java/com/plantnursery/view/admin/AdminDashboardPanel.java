package com.plantnursery.view.admin;

import com.plantnursery.model.DashboardStats;
import com.plantnursery.service.NurseryService;
import com.plantnursery.view.common.RoundedButton;
import com.plantnursery.view.common.RoundedPanel;
import com.plantnursery.view.common.Theme;
import com.plantnursery.view.common.ToastNotification;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.Map;

/**
 * Botanical Admin Dashboard with live MySQL KPI cards and 4 JFreeChart analytics panels.
 */
public class AdminDashboardPanel extends JPanel {

    private final NurseryService nurseryService = new NurseryService();
    private final JPanel kpiGrid = new JPanel(new GridLayout(2, 4, 14, 14));
    private final JPanel chartsGrid = new JPanel(new GridLayout(2, 2, 16, 16));

    public AdminDashboardPanel() {
        setBackground(Theme.WARM_IVORY);
        setLayout(new BorderLayout(0, 18));
        setBorder(new EmptyBorder(22, 26, 26, 26));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Nursery Overview & Analytics");
        title.setFont(Theme.SERIF_SECTION.deriveFont(26f));
        title.setForeground(Theme.FOREST_GREEN);
        JLabel sub = new JLabel("Live operational metrics fetched directly from plant_nursery_db.");
        sub.setFont(Theme.SANS_SMALL);
        sub.setForeground(Theme.TEXT_MUTED);
        titleBox.add(title);
        titleBox.add(sub);
        header.add(titleBox, BorderLayout.WEST);

        RoundedButton refreshBtn = RoundedButton.secondary("Refresh Metrics");
        refreshBtn.setPreferredSize(new Dimension(140, 36));
        refreshBtn.addActionListener(e -> reload());
        header.add(refreshBtn, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));

        kpiGrid.setOpaque(false);
        kpiGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        body.add(kpiGrid);
        body.add(Box.createVerticalStrut(18));

        chartsGrid.setOpaque(false);
        chartsGrid.setPreferredSize(new Dimension(920, 520));
        body.add(chartsGrid);

        add(body, BorderLayout.CENTER);
        reload();
    }

    public void reload() {
        try {
            DashboardStats s = nurseryService.getDashboardStats();

            kpiGrid.removeAll();
            kpiGrid.add(kpiCard("Total Plants", String.valueOf(s.getTotalPlants()), "Active catalogue", Theme.FOREST_GREEN));
            kpiGrid.add(kpiCard("Total Customers", String.valueOf(s.getTotalCustomers()), "Registered buyers", Theme.PRIMARY_GREEN));
            kpiGrid.add(kpiCard("Total Orders", String.valueOf(s.getTotalOrders()), "All-time orders", Theme.FOREST_GREEN));
            kpiGrid.add(kpiCard("Pending Orders", String.valueOf(s.getPendingOrders()), "Awaiting delivery", Theme.WARN_AMBER));
            kpiGrid.add(kpiCard("Completed Orders", String.valueOf(s.getCompletedOrders()), "Delivered", Theme.PRIMARY_GREEN));
            kpiGrid.add(kpiCard("Total Revenue", "₹" + s.getTotalRevenue().stripTrailingZeros().toPlainString(), "Non-cancelled orders", Theme.FOREST_GREEN));
            kpiGrid.add(kpiCard("Low Stock Alerts", String.valueOf(s.getLowStockPlants()), "Needs restocking", s.getLowStockPlants() > 0 ? Theme.DANGER_RED : Theme.PRIMARY_GREEN));
            kpiGrid.add(kpiCard("Cancelled Orders", String.valueOf(s.getCancelledOrders()), "Restocked automatically", Theme.TEXT_MUTED));
            kpiGrid.revalidate();
            kpiGrid.repaint();

            chartsGrid.removeAll();
            chartsGrid.add(wrapChart(buildMonthlySalesChart(s.getMonthlySales())));
            chartsGrid.add(wrapChart(buildOrderStatusChart(s.getOrderStatusCounts())));
            chartsGrid.add(wrapChart(buildPopularPlantsChart(s.getPopularPlants())));
            chartsGrid.add(wrapChart(buildInventoryChart(s.getInventoryByCategory())));
            chartsGrid.revalidate();
            chartsGrid.repaint();
        } catch (Exception ex) {
            ToastNotification.show(SwingUtilities.getWindowAncestor(this),
                    "Failed to load dashboard stats: " + ex.getMessage(), true);
        }
    }

    private JPanel kpiCard(String label, String value, String sub, Color accent) {
        RoundedPanel card = new RoundedPanel(16, Theme.WHITE, Theme.BORDER_NATURAL, true);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(14, 16, 14, 16));

        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.SANS_SMALL_BOLD);
        lbl.setForeground(Theme.TEXT_MUTED);

        JLabel val = new JLabel(value);
        val.setFont(Theme.SANS_KPI);
        val.setForeground(accent);

        JLabel subLbl = new JLabel(sub);
        subLbl.setFont(Theme.SANS_SMALL.deriveFont(11f));
        subLbl.setForeground(Theme.TEXT_MUTED);

        card.add(lbl);
        card.add(Box.createVerticalStrut(4));
        card.add(val);
        card.add(Box.createVerticalStrut(2));
        card.add(subLbl);
        return card;
    }

    private JPanel wrapChart(JFreeChart chart) {
        RoundedPanel card = new RoundedPanel(16, Theme.WHITE, Theme.BORDER_NATURAL, true);
        card.setLayout(new BorderLayout());
        card.setBorder(new EmptyBorder(10, 10, 10, 10));
        ChartPanel cp = new ChartPanel(chart);
        cp.setBackground(Theme.WHITE);
        cp.setMouseWheelEnabled(false);
        card.add(cp, BorderLayout.CENTER);
        return card;
    }

    private JFreeChart buildMonthlySalesChart(Map<String, BigDecimal> data) {
        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        data.forEach((month, rev) -> ds.addValue(rev, "Revenue (₹)", month));
        JFreeChart chart = ChartFactory.createBarChart(
                "Monthly Sales Revenue", "Month", "Revenue (₹)", ds,
                PlotOrientation.VERTICAL, false, true, false);
        styleBarChart(chart, Theme.PRIMARY_GREEN);
        return chart;
    }

    private JFreeChart buildOrderStatusChart(Map<String, Integer> data) {
        DefaultPieDataset<String> ds = new DefaultPieDataset<>();
        data.forEach(ds::setValue);
        JFreeChart chart = ChartFactory.createPieChart("Order Status Distribution", ds, true, true, false);
        chart.setBackgroundPaint(Theme.WHITE);
        chart.getTitle().setFont(Theme.SERIF_SUBTITLE.deriveFont(15f));
        chart.getTitle().setPaint(Theme.FOREST_GREEN);
        @SuppressWarnings("unchecked")
        PiePlot<String> plot = (PiePlot<String>) chart.getPlot();
        plot.setBackgroundPaint(Theme.WHITE);
        plot.setOutlineVisible(false);
        plot.setSectionPaint("Delivered", Theme.PRIMARY_GREEN);
        plot.setSectionPaint("Shipped", Theme.INFO_BLUE);
        plot.setSectionPaint("Packed", Theme.LEAF_GREEN);
        plot.setSectionPaint("Confirmed", Color.decode("#2D8A4E"));
        plot.setSectionPaint("Placed", Theme.GOLD_STAR);
        plot.setSectionPaint("Cancelled", Theme.DANGER_RED);
        return chart;
    }

    private JFreeChart buildPopularPlantsChart(Map<String, Integer> data) {
        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        data.forEach((name, qty) -> ds.addValue(qty, "Units Sold", name));
        JFreeChart chart = ChartFactory.createBarChart(
                "Most Popular Plants", "Plant", "Units Sold", ds,
                PlotOrientation.HORIZONTAL, false, true, false);
        styleBarChart(chart, Theme.FOREST_GREEN);
        return chart;
    }

    private JFreeChart buildInventoryChart(Map<String, Integer> data) {
        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        data.forEach((cat, qty) -> ds.addValue(qty, "Stock", cat));
        JFreeChart chart = ChartFactory.createBarChart(
                "Inventory Overview by Category", "Category", "Stock Units", ds,
                PlotOrientation.HORIZONTAL, false, true, false);
        styleBarChart(chart, Theme.LEAF_GREEN);
        return chart;
    }

    private void styleBarChart(JFreeChart chart, Color barColor) {
        chart.setBackgroundPaint(Theme.WHITE);
        chart.getTitle().setFont(Theme.SERIF_SUBTITLE.deriveFont(15f));
        chart.getTitle().setPaint(Theme.FOREST_GREEN);
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Theme.WARM_IVORY);
        plot.setRangeGridlinePaint(Theme.BORDER_NATURAL);
        plot.setOutlineVisible(false);
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, barColor);
        renderer.setBarPainter(new StandardBarPainter());
    }
}
