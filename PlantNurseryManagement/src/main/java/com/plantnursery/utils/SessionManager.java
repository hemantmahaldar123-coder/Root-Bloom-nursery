package com.plantnursery.utils;

import com.plantnursery.model.Admin;
import com.plantnursery.model.CartItem;
import com.plantnursery.model.Customer;
import com.plantnursery.model.Plant;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Holds active customer/admin session, shopping cart, and wishlist state.
 */
public final class SessionManager {

    private static final SessionManager INSTANCE = new SessionManager();

    private Customer currentCustomer;
    private Admin currentAdmin;
    private final Map<Integer, CartItem> cart = new LinkedHashMap<>();
    private final Set<Integer> wishlist = new LinkedHashSet<>();
    private final List<Runnable> sessionListeners = new ArrayList<>();

    private SessionManager() {}

    public static SessionManager getInstance() {
        return INSTANCE;
    }

    public Customer getCurrentCustomer() {
        return currentCustomer;
    }

    public void setCurrentCustomer(Customer customer) {
        this.currentCustomer = customer;
        notifyListeners();
    }

    public Admin getCurrentAdmin() {
        return currentAdmin;
    }

    public void setCurrentAdmin(Admin admin) {
        this.currentAdmin = admin;
        notifyListeners();
    }

    public boolean isCustomerLoggedIn() {
        return currentCustomer != null;
    }

    public boolean isAdminLoggedIn() {
        return currentAdmin != null;
    }

    public void logoutCustomer() {
        this.currentCustomer = null;
        this.cart.clear();
        this.wishlist.clear();
        notifyListeners();
    }

    public void logoutAdmin() {
        this.currentAdmin = null;
        notifyListeners();
    }

    public void addToCart(Plant plant, int qty) {
        if (plant == null || qty <= 0) return;
        CartItem existing = cart.get(plant.getPlantId());
        int currentQty = existing != null ? existing.getQuantity() : 0;
        int targetQty = currentQty + qty;
        if (targetQty > plant.getStockQuantity()) {
            throw new IllegalArgumentException("Only " + plant.getStockQuantity() + " units available for " + plant.getName() + ".");
        }
        cart.put(plant.getPlantId(), new CartItem(plant, targetQty));
        notifyListeners();
    }

    public void updateCartQuantity(int plantId, int newQuantity) {
        CartItem existing = cart.get(plantId);
        if (existing == null) return;
        if (newQuantity <= 0) {
            cart.remove(plantId);
        } else {
            if (newQuantity > existing.getPlant().getStockQuantity()) {
                throw new IllegalArgumentException("Only " + existing.getPlant().getStockQuantity() + " units available.");
            }
            existing.setQuantity(newQuantity);
        }
        notifyListeners();
    }

    public void removeFromCart(int plantId) {
        cart.remove(plantId);
        notifyListeners();
    }

    public void clearCart() {
        cart.clear();
        notifyListeners();
    }

    public List<CartItem> getCartItems() {
        return new ArrayList<>(cart.values());
    }

    public int getCartTotalQuantity() {
        int total = 0;
        for (CartItem item : cart.values()) {
            total += item.getQuantity();
        }
        return total;
    }

    public BigDecimal getCartSubtotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : cart.values()) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    public boolean isWishlisted(int plantId) {
        return wishlist.contains(plantId);
    }

    public boolean toggleWishlist(int plantId) {
        boolean added;
        if (wishlist.contains(plantId)) {
            wishlist.remove(plantId);
            added = false;
        } else {
            wishlist.add(plantId);
            added = true;
        }
        notifyListeners();
        return added;
    }

    public Set<Integer> getWishlistIds() {
        return new LinkedHashSet<>(wishlist);
    }

    public void addSessionListener(Runnable listener) {
        sessionListeners.add(listener);
    }

    private void notifyListeners() {
        for (Runnable r : sessionListeners) {
            r.run();
        }
    }
}
