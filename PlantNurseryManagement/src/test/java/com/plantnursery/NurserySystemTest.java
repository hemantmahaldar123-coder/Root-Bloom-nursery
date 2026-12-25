package com.plantnursery;

import com.plantnursery.config.DBConnection;
import com.plantnursery.dao.OrderDAO;
import com.plantnursery.dao.PlantDAO;
import com.plantnursery.model.Admin;
import com.plantnursery.model.CartItem;
import com.plantnursery.model.Customer;
import com.plantnursery.model.DashboardStats;
import com.plantnursery.model.Order;
import com.plantnursery.model.Plant;
import com.plantnursery.service.AuthService;
import com.plantnursery.service.NurseryService;
import com.plantnursery.utils.PasswordUtils;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * End-to-end JUnit 5 integration tests against live MySQL plant_nursery_db.
 */
public class NurserySystemTest {

    @Test
    void testDatabaseConnectivity() {
        assertTrue(DBConnection.testConnection(), "MySQL plant_nursery_db should be reachable");
    }

    @Test
    void testPasswordHashingAndVerification() {
        String hash = PasswordUtils.hashPassword("SecretBotanical99");
        assertTrue(hash.contains(":"));
        assertTrue(PasswordUtils.verifyPassword("SecretBotanical99", hash));
        assertFalse(PasswordUtils.verifyPassword("WrongPass", hash));
    }

    @Test
    void testSeededCustomerAndAdminAuthentication() throws Exception {
        AuthService auth = new AuthService();
        Customer c = auth.loginCustomer("ananya@example.com", "customer123");
        assertNotNull(c);
        assertEquals("Ananya Verma", c.getName());

        Admin a = auth.loginAdmin("admin@rootandbloom.com", "admin123");
        assertNotNull(a);
        assertEquals("admin@rootandbloom.com", a.getEmail());

        assertThrows(IllegalArgumentException.class,
                () -> auth.loginCustomer("ananya@example.com", "wrongpassword"));
    }

    @Test
    void testDuplicateEmailRegistrationPrevented() {
        AuthService auth = new AuthService();
        assertThrows(IllegalArgumentException.class, () ->
                auth.registerCustomer("Dup User", "ananya@example.com", "9876543210",
                        "pass123", "pass123", "12 Park St", "Pune", "411001"));
    }

    @Test
    void testPlantSearchFilterAndSort() throws Exception {
        PlantDAO dao = new PlantDAO();
        List<Plant> featured = dao.findFeatured(4);
        assertEquals(4, featured.size());

        List<Plant> snakes = dao.searchAndFilter("Snake", null, null, null, true, "PRICE_ASC", true);
        assertFalse(snakes.isEmpty());
        assertEquals("Snake Plant", snakes.get(0).getName());

        List<Plant> asc = dao.searchAndFilter(null, null, new BigDecimal("150"), new BigDecimal("350"), true, "PRICE_ASC", true);
        assertFalse(asc.isEmpty());
        for (int i = 1; i < asc.size(); i++) {
            assertTrue(asc.get(i - 1).getPrice().compareTo(asc.get(i).getPrice()) <= 0);
        }
    }

    @Test
    void testTransactionalOrderPlacementAndCancellationRestore() throws Exception {
        PlantDAO plantDAO = new PlantDAO();
        OrderDAO orderDAO = new OrderDAO();
        AuthService auth = new AuthService();

        Customer cust = auth.loginCustomer("ananya@example.com", "customer123");
        Plant snake = plantDAO.searchAndFilter("Snake Plant", null, null, null, true, "DEFAULT", true).get(0);
        int stockBefore = snake.getStockQuantity();
        assertTrue(stockBefore >= 2);

        // 1. Place order for 2 units
        Order placed = orderDAO.placeOrderTransactional(
                cust.getCustomerId(), "42 Test Lane", "Bengaluru", "560038",
                "9876543210", "Online Payment - Demo Mode", "Unit test order",
                List.of(new CartItem(snake, 2))
        );
        assertNotNull(placed);
        assertEquals("Placed", placed.getOrderStatus());
        assertEquals("Paid", placed.getPaymentStatus());

        Plant afterOrder = plantDAO.findById(snake.getPlantId());
        assertEquals(stockBefore - 2, afterOrder.getStockQuantity());

        // 2. Insufficient stock should throw & roll back cleanly
        assertThrows(SQLException.class, () -> orderDAO.placeOrderTransactional(
                cust.getCustomerId(), "42 Test Lane", "Bengaluru", "560038",
                "9876543210", "Cash on Delivery", null,
                List.of(new CartItem(afterOrder, stockBefore + 500))
        ));
        assertEquals(stockBefore - 2, plantDAO.findById(snake.getPlantId()).getStockQuantity());

        // 3. Valid status transition Placed -> Confirmed
        orderDAO.updateOrderStatusTransactional(placed.getOrderId(), "Confirmed", "test-admin");
        // Invalid transition Confirmed -> Delivered (skipping Packed & Shipped) must fail
        assertThrows(IllegalStateException.class, () ->
                orderDAO.updateOrderStatusTransactional(placed.getOrderId(), "Delivered", "test-admin"));

        // 4. Cancel order -> restores stock
        orderDAO.updateOrderStatusTransactional(placed.getOrderId(), "Cancelled", "test-admin");
        assertEquals(stockBefore, plantDAO.findById(snake.getPlantId()).getStockQuantity());

        // 5. Duplicate cancellation must be blocked (no double stock restoration!)
        assertThrows(IllegalStateException.class, () ->
                orderDAO.updateOrderStatusTransactional(placed.getOrderId(), "Cancelled", "test-admin"));
        assertEquals(stockBefore, plantDAO.findById(snake.getPlantId()).getStockQuantity());

        // Cleanup test order & stock log so seed state stays clean
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM orders WHERE order_id = ?")) {
            ps.setInt(1, placed.getOrderId());
            ps.executeUpdate();
        }
    }

    @Test
    void testDashboardStatsAndReports() throws Exception {
        NurseryService service = new NurseryService();
        DashboardStats stats = service.getDashboardStats();
        assertTrue(stats.getTotalPlants() >= 20);
        assertTrue(stats.getTotalCustomers() >= 5);
        assertTrue(stats.getTotalOrders() >= 8);
        assertTrue(stats.getTotalRevenue().compareTo(BigDecimal.ZERO) > 0);
        assertFalse(stats.getMonthlySales().isEmpty());
        assertFalse(stats.getOrderStatusCounts().isEmpty());
    }
}
