package com.plantnursery.view.admin;

import com.plantnursery.view.common.BotanicalIcon;
import com.plantnursery.view.common.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Root & Bloom Botanical Admin Workspace with Sidebar Navigation.
 */
public class AdminWorkspacePanel extends JPanel {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentCards = new JPanel(cardLayout);
    private final Map<String, JButton> sideButtons = new LinkedHashMap<>();
    private String activeSection = "DASHBOARD";

    private final AdminDashboardPanel dashboardPanel = new AdminDashboardPanel();
    private final AdminPlantsPanel plantsPanel = new AdminPlantsPanel();
    private final AdminInventoryPanel inventoryPanel = new AdminInventoryPanel();
    private final AdminOrdersPanel ordersPanel = new AdminOrdersPanel();
    private final AdminCustomersAndReportsPanel.CustomersPanel customersPanel =
            new AdminCustomersAndReportsPanel.CustomersPanel();
    private final AdminCustomersAndReportsPanel.ReportsPanel reportsPanel =
            new AdminCustomersAndReportsPanel.ReportsPanel();
    private final AdminCustomersAndReportsPanel.SettingsPanel settingsPanel =
            new AdminCustomersAndReportsPanel.SettingsPanel();

    public AdminWorkspacePanel(Runnable onLogout) {
        setBackground(Theme.WARM_IVORY);
        setLayout(new BorderLayout());

        // Left Sidebar
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Theme.FOREST_GREEN);
        sidebar.setPreferredSize(new Dimension(235, 700));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(20, 14, 20, 14));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        brand.setOpaque(false);
        brand.setAlignmentX(LEFT_ALIGNMENT);
        brand.add(new JLabel(new BotanicalIcon(BotanicalIcon.Type.LEAF_LOGO, 26, Theme.LEAF_GREEN)));
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel bt = new JLabel("Root & Bloom");
        bt.setFont(Theme.SERIF_BRAND);
        bt.setForeground(Theme.WHITE);
        JLabel bs = new JLabel("Admin Console");
        bs.setFont(Theme.SANS_SMALL.deriveFont(11f));
        bs.setForeground(Theme.PALE_SAGE);
        brandText.add(bt);
        brandText.add(bs);
        brand.add(brandText);
        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(24));

        addSideButton(sidebar, "DASHBOARD", "Dashboard", BotanicalIcon.Type.DASHBOARD);
        addSideButton(sidebar, "PLANTS", "Manage Plants", BotanicalIcon.Type.PLANT_POT);
        addSideButton(sidebar, "INVENTORY", "Inventory", BotanicalIcon.Type.SOIL);
        addSideButton(sidebar, "ORDERS", "Orders", BotanicalIcon.Type.ORDERS);
        addSideButton(sidebar, "CUSTOMERS", "Customers", BotanicalIcon.Type.CUSTOMERS);
        addSideButton(sidebar, "REPORTS", "Reports", BotanicalIcon.Type.CHART);
        addSideButton(sidebar, "SETTINGS", "Settings", BotanicalIcon.Type.SETTINGS);

        sidebar.add(Box.createVerticalGlue());
        JButton logoutBtn = createSideButton("Logout", BotanicalIcon.Type.LOGOUT, false);
        logoutBtn.addActionListener(e -> onLogout.run());
        sidebar.add(logoutBtn);

        add(sidebar, BorderLayout.WEST);

        // Content Cards
        contentCards.setBackground(Theme.WARM_IVORY);
        contentCards.add(wrapScroll(dashboardPanel), "DASHBOARD");
        contentCards.add(plantsPanel, "PLANTS");
        contentCards.add(inventoryPanel, "INVENTORY");
        contentCards.add(ordersPanel, "ORDERS");
        contentCards.add(customersPanel, "CUSTOMERS");
        contentCards.add(reportsPanel, "REPORTS");
        contentCards.add(settingsPanel, "SETTINGS");
        add(contentCards, BorderLayout.CENTER);

        switchSection("DASHBOARD");
    }

    private void addSideButton(JPanel sidebar, String key, String label, BotanicalIcon.Type icon) {
        JButton btn = createSideButton(label, icon, true);
        btn.putClientProperty("sectionKey", key);
        btn.addActionListener(e -> switchSection(key));
        sideButtons.put(key, btn);
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(6));
    }

    private JButton createSideButton(String label, BotanicalIcon.Type icon, boolean trackActive) {
        JButton btn = new JButton(label, new BotanicalIcon(icon, 17, Theme.PALE_SAGE)) {
            @Override
            protected void paintComponent(Graphics g) {
                Object key = getClientProperty("sectionKey");
                if (trackActive && key != null && key.equals(activeSection)) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Theme.PRIMARY_GREEN);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                    g2.dispose();
                }
                super.paintComponent(g);
            }
        };
        btn.setHorizontalAlignment(JButton.LEFT);
        btn.setIconTextGap(12);
        btn.setFont(Theme.SANS_SMALL_BOLD.deriveFont(13f));
        btn.setForeground(Theme.WHITE);
        btn.setBorder(new EmptyBorder(10, 14, 10, 14));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public void switchSection(String key) {
        this.activeSection = key;
        cardLayout.show(contentCards, key);
        for (JButton b : sideButtons.values()) {
            b.repaint();
        }
        switch (key) {
            case "DASHBOARD" -> dashboardPanel.reload();
            case "PLANTS" -> plantsPanel.reload();
            case "INVENTORY" -> inventoryPanel.reload();
            case "ORDERS" -> ordersPanel.reload();
            case "CUSTOMERS" -> customersPanel.reload();
            case "REPORTS" -> reportsPanel.reload();
            case "SETTINGS" -> settingsPanel.reload();
        }
    }

    private JScrollPane wrapScroll(JPanel panel) {
        JScrollPane sp = new JScrollPane(panel);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }
}
