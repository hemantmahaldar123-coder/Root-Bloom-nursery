package com.plantnursery.view.customer;

import com.plantnursery.model.Customer;
import com.plantnursery.utils.SessionManager;
import com.plantnursery.view.common.BotanicalIcon;
import com.plantnursery.view.common.RoundedButton;
import com.plantnursery.view.common.RoundedPanel;
import com.plantnursery.view.common.Theme;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Customer navigation header matching the Root & Bloom landing-page reference.
 */
public class HeaderBar extends JPanel {

    private final Map<String, JButton> navButtons = new LinkedHashMap<>();
    private final JLabel cartBadgeLabel = new JLabel("0");
    private final JButton profileBtn;
    private String activeRoute = "HOME";

    public HeaderBar(Consumer<String> onNavigate, Consumer<String> onSearch,
                     Runnable onOpenCart, Runnable onOpenAuth,
                     Runnable onOpenAdminAuth, Runnable onOpenOrders, Runnable onLogout) {
        setBackground(Theme.WARM_IVORY);
        setLayout(new BorderLayout(12, 0));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER_NATURAL),
                new EmptyBorder(10, 32, 10, 32)
        ));

        // Left: Leaf logo + Root & Bloom / Nursery + subtitle + vertical divider
        JPanel leftWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftWrap.setOpaque(false);

        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        brandPanel.setOpaque(false);
        brandPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        brandPanel.add(new JLabel(new BotanicalIcon(BotanicalIcon.Type.LEAF_LOGO, 30, Theme.PRIMARY_GREEN)));

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel brandTitle1 = new JLabel("Root & Bloom");
        brandTitle1.setFont(Theme.SERIF_BRAND.deriveFont(18f));
        brandTitle1.setForeground(Theme.FOREST_GREEN);
        JLabel brandTitle2 = new JLabel("Nursery");
        brandTitle2.setFont(Theme.SERIF_BRAND.deriveFont(15.5f));
        brandTitle2.setForeground(Theme.FOREST_GREEN);
        JLabel brandSub = new JLabel("Plant Nursery Management System");
        brandSub.setFont(Theme.SANS_SMALL.deriveFont(9.5f));
        brandSub.setForeground(Theme.TEXT_MUTED);
        brandText.add(brandTitle1);
        brandText.add(brandTitle2);
        brandText.add(brandSub);
        brandPanel.add(brandText);
        brandPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                onNavigate.accept("HOME");
            }
        });
        leftWrap.add(brandPanel);

        JPanel divider = new JPanel();
        divider.setBackground(Theme.BORDER_NATURAL);
        divider.setPreferredSize(new Dimension(1, 30));
        leftWrap.add(divider);

        // Center: Navigation links
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 6));
        navPanel.setOpaque(false);
        addNavItem(navPanel, "HOME", "Home", onNavigate);
        addNavItem(navPanel, "SHOP", "Shop Plants", onNavigate);
        addNavItem(navPanel, "CATEGORIES", "Categories", onNavigate);
        addNavItem(navPanel, "CARE", "Plant Care", onNavigate);
        addNavItem(navPanel, "ABOUT", "About", onNavigate);

        // Right: Search bar + Profile + Cart
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        rightPanel.setOpaque(false);

        RoundedPanel searchWrap = new RoundedPanel(20, Theme.WHITE, Theme.BORDER_NATURAL, false);
        searchWrap.setLayout(new BorderLayout(6, 0));
        searchWrap.setPreferredSize(new Dimension(220, 36));
        searchWrap.setBorder(new EmptyBorder(4, 12, 4, 10));
        searchWrap.add(new JLabel(new BotanicalIcon(BotanicalIcon.Type.SEARCH, 15, Theme.TEXT_MUTED)), BorderLayout.WEST);

        JTextField searchField = new JTextField();
        searchField.putClientProperty("JTextField.placeholderText", "Search plants, categories...");
        searchField.setBorder(null);
        searchField.setOpaque(false);
        searchField.setFont(Theme.SANS_SMALL);
        searchField.addActionListener(e -> onSearch.accept(searchField.getText()));
        searchWrap.add(searchField, BorderLayout.CENTER);
        rightPanel.add(searchWrap);

        // Profile icon button
        profileBtn = new JButton(new BotanicalIcon(BotanicalIcon.Type.USER, 17, Theme.FOREST_GREEN));
        profileBtn.setPreferredSize(new Dimension(38, 38));
        profileBtn.setBackground(Theme.WHITE);
        profileBtn.setFocusPainted(false);
        profileBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        profileBtn.setBorder(BorderFactory.createLineBorder(Theme.BORDER_NATURAL, 1, true));
        profileBtn.addActionListener(e -> {
            JPopupMenu menu = new JPopupMenu();
            Customer c = SessionManager.getInstance().getCurrentCustomer();
            if (c != null) {
                JMenuItem who = new JMenuItem("Signed in: " + c.getName());
                who.setEnabled(false);
                menu.add(who);
                menu.addSeparator();
                JMenuItem orders = new JMenuItem("My Orders & Tracking");
                orders.addActionListener(ev -> onOpenOrders.run());
                menu.add(orders);
                JMenuItem logout = new JMenuItem("Sign Out");
                logout.addActionListener(ev -> onLogout.run());
                menu.add(logout);
            } else {
                JMenuItem signIn = new JMenuItem("Customer Sign In / Register");
                signIn.addActionListener(ev -> onOpenAuth.run());
                menu.add(signIn);
            }
            menu.addSeparator();
            JMenuItem adminPortal = new JMenuItem("Admin / Nursery Manager Login");
            adminPortal.addActionListener(ev -> onOpenAdminAuth.run());
            menu.add(adminPortal);
            menu.show(profileBtn, 0, profileBtn.getHeight() + 4);
        });
        rightPanel.add(profileBtn);

        // Dark green cart button with orange/amber badge matching reference
        RoundedButton cartBtn = RoundedButton.primary("");
        cartBtn.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 7));
        cartBtn.setPreferredSize(new Dimension(64, 38));
        cartBtn.add(new JLabel(new BotanicalIcon(BotanicalIcon.Type.CART, 17, Theme.WHITE)));

        cartBadgeLabel.setOpaque(true);
        cartBadgeLabel.setBackground(Theme.BADGE_ORANGE);
        cartBadgeLabel.setForeground(Theme.WHITE);
        cartBadgeLabel.setFont(Theme.SANS_LABEL);
        cartBadgeLabel.setBorder(new EmptyBorder(1, 5, 1, 5));
        cartBtn.add(cartBadgeLabel);
        cartBtn.addActionListener(e -> onOpenCart.run());
        rightPanel.add(cartBtn);

        add(leftWrap, BorderLayout.WEST);
        add(navPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);

        setActiveRoute("HOME");
        refreshSessionState();
        SessionManager.getInstance().addSessionListener(this::refreshSessionState);
    }

    private void addNavItem(JPanel parent, String route, String label, Consumer<String> onNavigate) {
        JButton btn = new JButton(label) {
            @Override
            protected void paintComponent(Graphics g) {
                if (route.equals(activeRoute)) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(Theme.PALE_SAGE);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                    g2.dispose();
                }
                super.paintComponent(g);
            }
        };
        btn.setFont(Theme.SANS_SMALL_BOLD.deriveFont(13f));
        btn.setForeground(Theme.TEXT_CHARCOAL);
        btn.setBorder(new EmptyBorder(7, 12, 7, 12));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> onNavigate.accept(route));
        navButtons.put(route, btn);
        parent.add(btn);
    }

    public void setActiveRoute(String route) {
        this.activeRoute = route;
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean isActive = entry.getKey().equals(route);
            entry.getValue().setForeground(isActive ? Theme.FOREST_GREEN : Theme.TEXT_CHARCOAL);
            entry.getValue().repaint();
        }
    }

    public void refreshSessionState() {
        int qty = SessionManager.getInstance().getCartTotalQuantity();
        cartBadgeLabel.setText(String.valueOf(qty));
        Customer c = SessionManager.getInstance().getCurrentCustomer();
        profileBtn.setToolTipText(c != null ? "Signed in as " + c.getName() : "Account / Sign In");
    }
}
