package com.plantnursery.service;

import com.plantnursery.dao.CategoryDAO;
import com.plantnursery.dao.CustomerDAO;
import com.plantnursery.dao.OrderDAO;
import com.plantnursery.dao.PlantDAO;
import com.plantnursery.dao.ReportDAO;
import com.plantnursery.dao.ReviewDAO;
import com.plantnursery.model.CartItem;
import com.plantnursery.model.Category;
import com.plantnursery.model.Customer;
import com.plantnursery.model.DashboardStats;
import com.plantnursery.model.Order;
import com.plantnursery.model.Plant;
import com.plantnursery.model.Review;
import com.plantnursery.model.StockLog;
import com.plantnursery.utils.SessionManager;
import com.plantnursery.utils.ValidationUtils;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class NurseryService {

    private final PlantDAO plantDAO = new PlantDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();
    private final ReportDAO reportDAO = new ReportDAO();

    public List<Category> getAllCategories() throws SQLException {
        return categoryDAO.findAll();
    }

    public List<Plant> getFeaturedPlants(int limit) throws SQLException {
        return plantDAO.findFeatured(limit);
    }

    public List<Plant> searchPlants(String keyword, Integer categoryId, BigDecimal minPrice,
                                    BigDecimal maxPrice, boolean inStockOnly, String sortOrder,
                                    boolean activeOnly) throws SQLException {
        return plantDAO.searchAndFilter(keyword, categoryId, minPrice, maxPrice, inStockOnly, sortOrder, activeOnly);
    }

    public Plant getPlantById(int plantId) throws SQLException {
        return plantDAO.findById(plantId);
    }

    public List<Review> getReviewsForPlant(int plantId) throws SQLException {
        return reviewDAO.findByPlantId(plantId);
    }

    public Integer findReviewableOrderId(int customerId, int plantId) throws SQLException {
        return reviewDAO.findEligibleDeliveredOrderId(customerId, plantId);
    }

    public void submitReview(int customerId, int plantId, int orderId, int rating, String text) throws SQLException {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5 stars.");
        }
        Review r = new Review();
        r.setCustomerId(customerId);
        r.setPlantId(plantId);
        r.setOrderId(orderId);
        r.setRating(rating);
        r.setReviewText(text);
        reviewDAO.createReview(r);
    }

    public Order placeCustomerOrder(Customer customer, String address, String city, String pincode,
                                    String contactNumber, String paymentMethod, String orderNotes) throws SQLException {
        if (customer == null) throw new IllegalStateException("Please sign in to place an order.");
        if (ValidationUtils.isBlank(address)) throw new IllegalArgumentException("Delivery address is required.");
        if (ValidationUtils.isBlank(city)) throw new IllegalArgumentException("City is required.");
        if (!ValidationUtils.isValidPincode(pincode)) throw new IllegalArgumentException("Please enter a valid PIN code.");
        if (!ValidationUtils.isValidPhone(contactNumber)) throw new IllegalArgumentException("Please enter a valid contact number.");
        List<CartItem> items = SessionManager.getInstance().getCartItems();
        if (items.isEmpty()) throw new IllegalArgumentException("Your shopping cart is empty.");

        Order placed = orderDAO.placeOrderTransactional(
                customer.getCustomerId(), address, city, pincode, contactNumber, paymentMethod, orderNotes, items
        );
        SessionManager.getInstance().clearCart();
        return placed;
    }

    public List<Order> getCustomerOrders(int customerId) throws SQLException {
        return orderDAO.findByCustomerId(customerId);
    }

    // --- Admin Operations ---

    public Plant savePlant(Plant plant, String adminEmail) throws SQLException {
        if (ValidationUtils.isBlank(plant.getName())) throw new IllegalArgumentException("Plant name is required.");
        if (plant.getPrice() == null || plant.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero.");
        }
        if (plant.getStockQuantity() < 0) throw new IllegalArgumentException("Stock cannot be negative.");
        if (plant.getPlantId() == 0) {
            return plantDAO.create(plant, adminEmail);
        }
        return plantDAO.update(plant);
    }

    public void updatePlantStock(int plantId, int newQty, String reason, String adminEmail) throws SQLException {
        plantDAO.updateStockWithLog(plantId, newQty, reason, adminEmail);
    }

    public boolean deactivateOrDeletePlant(int plantId) throws SQLException {
        if (plantDAO.hasOrderReferences(plantId)) {
            plantDAO.setActiveStatus(plantId, false);
            return false; // soft-deactivated to preserve historical orders
        }
        plantDAO.deleteHard(plantId);
        return true;
    }

    public void restorePlant(int plantId) throws SQLException {
        plantDAO.setActiveStatus(plantId, true);
    }

    public List<Order> getAllOrders(String statusFilter) throws SQLException {
        return orderDAO.findAll(statusFilter);
    }

    public void updateOrderStatus(int orderId, String newStatus, String adminEmail) throws SQLException {
        orderDAO.updateOrderStatusTransactional(orderId, newStatus, adminEmail);
    }

    public List<Customer> getAllCustomers(String search) throws SQLException {
        return customerDAO.findAll(search);
    }

    public List<Plant> getLowStockPlants() throws SQLException {
        return plantDAO.findLowStockPlants(plantDAO.getLowStockThreshold());
    }

    public int getLowStockThreshold() throws SQLException {
        return plantDAO.getLowStockThreshold();
    }

    public void setLowStockThreshold(int threshold) throws SQLException {
        if (threshold < 0) throw new IllegalArgumentException("Threshold must be 0 or greater.");
        plantDAO.updateLowStockThreshold(threshold);
    }

    public List<StockLog> getRecentStockLogs(int limit) throws SQLException {
        return plantDAO.findRecentStockLogs(limit);
    }

    public DashboardStats getDashboardStats() throws SQLException {
        return reportDAO.getDashboardStats(plantDAO.getLowStockThreshold());
    }

    public List<String[]> getDailySalesReport(LocalDate from, LocalDate to) throws SQLException {
        return reportDAO.getDailySalesRows(from, to);
    }

    public List<String[]> getMonthlySalesReport(LocalDate from, LocalDate to) throws SQLException {
        return reportDAO.getMonthlySalesRows(from, to);
    }

    public List<String[]> getPopularPlantsReport(LocalDate from, LocalDate to) throws SQLException {
        return reportDAO.getPopularPlantsRows(from, to);
    }
}
