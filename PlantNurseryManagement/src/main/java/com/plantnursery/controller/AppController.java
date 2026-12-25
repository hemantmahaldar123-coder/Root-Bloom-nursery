package com.plantnursery.controller;

import com.plantnursery.model.Admin;
import com.plantnursery.model.Customer;
import com.plantnursery.model.Plant;
import com.plantnursery.service.NurseryService;
import com.plantnursery.utils.SessionManager;
import com.plantnursery.view.admin.AdminWorkspacePanel;
import com.plantnursery.view.auth.AuthDialog;
import com.plantnursery.view.common.Theme;
import com.plantnursery.view.common.ToastNotification;
import com.plantnursery.view.customer.CartCheckoutDialog;
import com.plantnursery.view.customer.HeaderBar;
import com.plantnursery.view.customer.HomePanel;
import com.plantnursery.view.customer.MyOrdersPanel;
import com.plantnursery.view.customer.PlantCareAndAboutPanels;
import com.plantnursery.view.customer.PlantDetailDialog;
import com.plantnursery.view.customer.ShopPanel;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.util.List;

/**
 * Main MVC application controller coordinating Customer Storefront and Admin Console.
 */
public class AppController {

    private final JFrame frame;
    private final NurseryService nurseryService = new NurseryService();
    private final CardLayout rootModeLayout = new CardLayout();
    private final JPanel rootModePanel = new JPanel(rootModeLayout);

    private final CardLayout customerRouteLayout = new CardLayout();
    private final JPanel customerRoutes = new JPanel(customerRouteLayout);

    private HeaderBar headerBar;
    private HomePanel homePanel;
    private ShopPanel shopPanel;
    private MyOrdersPanel myOrdersPanel;
    private AdminWorkspacePanel adminWorkspace;

    public AppController(JFrame frame) {
        this.frame = frame;
        buildUI();
        loadInitialData();
    }

    public JPanel getRootPanel() {
        return rootModePanel;
    }

    private void buildUI() {
        JPanel customerShell = new JPanel(new BorderLayout());
        customerShell.setBackground(Theme.WARM_IVORY);

        headerBar = new HeaderBar(
                this::navigateCustomer,
                keyword -> {
                    shopPanel.applyQuickFilter(keyword, null);
                    navigateCustomer("SHOP");
                },
                this::openCartDialog,
                () -> openAuthDialog(0),
                () -> openAuthDialog(2),
                () -> navigateCustomer("ORDERS"),
                () -> {
                    SessionManager.getInstance().logoutCustomer();
                    ToastNotification.show(frame, "Signed out successfully.", false);
                    navigateCustomer("HOME");
                }
        );
        customerShell.add(headerBar, BorderLayout.NORTH);

        homePanel = new HomePanel(
                () -> {
                    shopPanel.applyQuickFilter("", null);
                    navigateCustomer("SHOP");
                },
                categoryName -> {
                    shopPanel.applyQuickFilter("", categoryName);
                    navigateCustomer("SHOP");
                },
                this::openPlantDetails,
                this::handleAddToCart,
                this::handleToggleWishlist
        );

        shopPanel = new ShopPanel(
                this::openPlantDetails,
                this::handleAddToCart,
                this::handleToggleWishlist
        );

        myOrdersPanel = new MyOrdersPanel(this::openPlantDetails);

        customerRoutes.setBackground(Theme.WARM_IVORY);
        customerRoutes.add(wrapScroll(homePanel), "HOME");
        customerRoutes.add(wrapScroll(shopPanel), "SHOP");
        customerRoutes.add(wrapScroll(myOrdersPanel), "ORDERS");
        customerRoutes.add(wrapScroll(PlantCareAndAboutPanels.createPlantCarePanel(() -> navigateCustomer("SHOP"))), "CARE");
        customerRoutes.add(wrapScroll(PlantCareAndAboutPanels.createAboutPanel(() -> openAuthDialog(2))), "ABOUT");

        customerShell.add(customerRoutes, BorderLayout.CENTER);

        rootModePanel.add(customerShell, "CUSTOMER_MODE");
        rootModeLayout.show(rootModePanel, "CUSTOMER_MODE");
    }

    public void loadInitialData() {
        try {
            List<Plant> featured = nurseryService.getFeaturedPlants(4);
            homePanel.setFeaturedPlants(featured);
            shopPanel.reloadCatalogue();
        } catch (Exception ex) {
            ToastNotification.show(frame, "Database error: " + ex.getMessage(), true);
        }
    }

    public void navigateCustomer(String route) {
        if ("CATEGORIES".equals(route)) {
            shopPanel.applyQuickFilter("", null);
            route = "SHOP";
        }
        if ("HOME".equals(route)) {
            loadInitialData();
        } else if ("SHOP".equals(route)) {
            shopPanel.reloadCatalogue();
        } else if ("ORDERS".equals(route)) {
            myOrdersPanel.reloadOrders();
        }
        headerBar.setActiveRoute(route);
        customerRouteLayout.show(customerRoutes, route);
    }

    private void openPlantDetails(Plant plant) {
        try {
            Plant fresh = nurseryService.getPlantById(plant.getPlantId());
            if (fresh == null) fresh = plant;
            PlantDetailDialog dlg = new PlantDetailDialog(frame, fresh, () -> {
                headerBar.refreshSessionState();
                loadInitialData();
            });
            dlg.setVisible(true);
            loadInitialData();
        } catch (Exception ex) {
            ToastNotification.show(frame, ex.getMessage(), true);
        }
    }

    private void handleAddToCart(Plant plant) {
        try {
            SessionManager.getInstance().addToCart(plant, 1);
            ToastNotification.show(frame, "Added " + plant.getName() + " to cart.", false);
        } catch (Exception ex) {
            ToastNotification.show(frame, ex.getMessage(), true);
        }
    }

    private void handleToggleWishlist(Plant plant) {
        boolean added = SessionManager.getInstance().toggleWishlist(plant.getPlantId());
        ToastNotification.show(frame,
                added ? "Saved " + plant.getName() + " to wishlist." : "Removed from wishlist.", false);
    }

    private void openCartDialog() {
        CartCheckoutDialog dlg = new CartCheckoutDialog(
                frame,
                () -> openAuthDialog(0),
                placedOrder -> {
                    loadInitialData();
                    navigateCustomer("ORDERS");
                }
        );
        dlg.setVisible(true);
    }

    private void openAuthDialog(int initialTab) {
        AuthDialog dlg = new AuthDialog(
                frame,
                initialTab,
                this::onCustomerAuthenticated,
                this::onAdminAuthenticated
        );
        dlg.setVisible(true);
    }

    private void onCustomerAuthenticated(Customer c) {
        headerBar.refreshSessionState();
        ToastNotification.show(frame, "Welcome, " + c.getName() + "!", false);
    }

    private void onAdminAuthenticated(Admin admin) {
        if (adminWorkspace == null) {
            adminWorkspace = new AdminWorkspacePanel(() -> {
                SessionManager.getInstance().logoutAdmin();
                rootModeLayout.show(rootModePanel, "CUSTOMER_MODE");
                loadInitialData();
                ToastNotification.show(frame, "Logged out of Admin Console.", false);
            });
            rootModePanel.add(adminWorkspace, "ADMIN_MODE");
        }
        adminWorkspace.switchSection("DASHBOARD");
        rootModeLayout.show(rootModePanel, "ADMIN_MODE");
        ToastNotification.show(frame, "Admin session started: " + admin.getName(), false);
    }

    private JScrollPane wrapScroll(JPanel panel) {
        JScrollPane sp = new JScrollPane(panel);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        return sp;
    }
}
