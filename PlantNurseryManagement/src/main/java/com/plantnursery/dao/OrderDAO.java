package com.plantnursery.dao;

import com.plantnursery.config.DBConnection;
import com.plantnursery.model.CartItem;
import com.plantnursery.model.Order;
import com.plantnursery.model.OrderItem;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class OrderDAO {

    /**
     * Places an order atomically inside a JDBC transaction:
     * 1. Locks each plant row FOR UPDATE to prevent concurrent stock race conditions.
     * 2. Validates plant is active and stock_quantity >= requested quantity.
     * 3. Creates order, order_items, deducts stock, records stock_logs, and creates payment record.
     */
    public Order placeOrderTransactional(int customerId, String deliveryAddress, String city,
                                         String pincode, String contactNumber, String paymentMethod,
                                         String orderNotes, List<CartItem> cartItems) throws SQLException {
        if (cartItems == null || cartItems.isEmpty()) {
            throw new IllegalArgumentException("Cart cannot be empty.");
        }

        boolean isOnlineDemo = paymentMethod != null && paymentMethod.toLowerCase().contains("online");
        String paymentStatus = isOnlineDemo ? "Paid" : "Pending";
        String txRef = isOnlineDemo
                ? "RB-DEMO-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()
                : "COD-PENDING-" + System.currentTimeMillis() % 100000;

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                BigDecimal totalAmount = BigDecimal.ZERO;
                List<OrderItem> verifiedItems = new ArrayList<>();

                String lockSql = "SELECT name, price, stock_quantity, is_active FROM plants WHERE plant_id = ? FOR UPDATE";
                String deductSql = "UPDATE plants SET stock_quantity = stock_quantity - ? WHERE plant_id = ?";

                for (CartItem cartItem : cartItems) {
                    int plantId = cartItem.getPlant().getPlantId();
                    int reqQty = cartItem.getQuantity();
                    if (reqQty <= 0) {
                        throw new IllegalArgumentException("Invalid quantity for " + cartItem.getPlant().getName());
                    }

                    String plantName;
                    BigDecimal unitPrice;
                    int availableStock;
                    boolean active;

                    try (PreparedStatement lockPs = conn.prepareStatement(lockSql)) {
                        lockPs.setInt(1, plantId);
                        try (ResultSet rs = lockPs.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException("Plant no longer exists (ID: " + plantId + ")");
                            }
                            plantName = rs.getString("name");
                            unitPrice = rs.getBigDecimal("price");
                            availableStock = rs.getInt("stock_quantity");
                            active = rs.getBoolean("is_active");
                        }
                    }

                    if (!active) {
                        throw new SQLException(plantName + " is currently unavailable.");
                    }
                    if (availableStock < reqQty) {
                        throw new SQLException("Insufficient stock for " + plantName +
                                ". Available: " + availableStock + ", Requested: " + reqQty);
                    }

                    BigDecimal subtotal = unitPrice.multiply(BigDecimal.valueOf(reqQty));
                    totalAmount = totalAmount.add(subtotal);

                    OrderItem oi = new OrderItem();
                    oi.setPlantId(plantId);
                    oi.setPlantName(plantName);
                    oi.setQuantity(reqQty);
                    oi.setUnitPrice(unitPrice);
                    oi.setSubtotal(subtotal);
                    verifiedItems.add(oi);

                    try (PreparedStatement deductPs = conn.prepareStatement(deductSql)) {
                        deductPs.setInt(1, reqQty);
                        deductPs.setInt(2, plantId);
                        deductPs.executeUpdate();
                    }

                    PlantDAO.insertStockLog(conn, plantId, availableStock, availableStock - reqQty,
                            "Customer order deduction", "Customer #" + customerId);
                }

                int orderId;
                String orderSql = "INSERT INTO orders (customer_id, total_amount, delivery_address, city, pincode, " +
                                  "contact_number, payment_method, payment_status, order_status, order_notes) " +
                                  "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'Placed', ?)";
                try (PreparedStatement orderPs = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS)) {
                    orderPs.setInt(1, customerId);
                    orderPs.setBigDecimal(2, totalAmount);
                    orderPs.setString(3, deliveryAddress.trim());
                    orderPs.setString(4, city.trim());
                    orderPs.setString(5, pincode.trim());
                    orderPs.setString(6, contactNumber.trim());
                    orderPs.setString(7, paymentMethod);
                    orderPs.setString(8, paymentStatus);
                    orderPs.setString(9, orderNotes == null || orderNotes.isBlank() ? null : orderNotes.trim());
                    orderPs.executeUpdate();
                    try (ResultSet keys = orderPs.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Failed to generate order ID.");
                        }
                        orderId = keys.getInt(1);
                    }
                }

                String itemSql = "INSERT INTO order_items (order_id, plant_id, quantity, unit_price, subtotal) " +
                                 "VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement itemPs = conn.prepareStatement(itemSql)) {
                    for (OrderItem oi : verifiedItems) {
                        itemPs.setInt(1, orderId);
                        itemPs.setInt(2, oi.getPlantId());
                        itemPs.setInt(3, oi.getQuantity());
                        itemPs.setBigDecimal(4, oi.getUnitPrice());
                        itemPs.setBigDecimal(5, oi.getSubtotal());
                        itemPs.addBatch();
                    }
                    itemPs.executeBatch();
                }

                String paySql = "INSERT INTO payments (order_id, payment_method, amount, payment_status, transaction_reference) " +
                                "VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement payPs = conn.prepareStatement(paySql)) {
                    payPs.setInt(1, orderId);
                    payPs.setString(2, paymentMethod);
                    payPs.setBigDecimal(3, totalAmount);
                    payPs.setString(4, paymentStatus);
                    payPs.setString(5, txRef);
                    payPs.executeUpdate();
                }

                conn.commit();
                return findByIdForCustomer(orderId, customerId);
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<Order> findByCustomerId(int customerId) throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT o.*, c.name AS customer_name, c.email AS customer_email " +
                     "FROM orders o JOIN customers c ON o.customer_id = c.customer_id " +
                     "WHERE o.customer_id = ? ORDER BY o.order_date DESC, o.order_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order order = mapOrderRow(rs);
                    order.setItems(findOrderItems(conn, order.getOrderId()));
                    orders.add(order);
                }
            }
        }
        return orders;
    }

    public Order findByIdForCustomer(int orderId, int customerId) throws SQLException {
        String sql = "SELECT o.*, c.name AS customer_name, c.email AS customer_email " +
                     "FROM orders o JOIN customers c ON o.customer_id = c.customer_id " +
                     "WHERE o.order_id = ? AND o.customer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            ps.setInt(2, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Order order = mapOrderRow(rs);
                    order.setItems(findOrderItems(conn, orderId));
                    return order;
                }
                return null;
            }
        }
    }

    public List<Order> findAll(String statusFilter) throws SQLException {
        List<Order> orders = new ArrayList<>();
        boolean hasStatus = statusFilter != null && !statusFilter.isBlank() && !"All".equalsIgnoreCase(statusFilter);
        String sql = "SELECT o.*, c.name AS customer_name, c.email AS customer_email " +
                     "FROM orders o JOIN customers c ON o.customer_id = c.customer_id " +
                     (hasStatus ? "WHERE o.order_status = ? " : "") +
                     "ORDER BY o.order_date DESC, o.order_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (hasStatus) {
                ps.setString(1, statusFilter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order order = mapOrderRow(rs);
                    order.setItems(findOrderItems(conn, order.getOrderId()));
                    orders.add(order);
                }
            }
        }
        return orders;
    }

    public List<OrderItem> findOrderItems(int orderId) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            return findOrderItems(conn, orderId);
        }
    }

    private List<OrderItem> findOrderItems(Connection conn, int orderId) throws SQLException {
        List<OrderItem> items = new ArrayList<>();
        String sql = "SELECT oi.*, p.name AS plant_name, p.image_path " +
                     "FROM order_items oi JOIN plants p ON oi.plant_id = p.plant_id " +
                     "WHERE oi.order_id = ? ORDER BY oi.item_id ASC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setItemId(rs.getInt("item_id"));
                    item.setOrderId(rs.getInt("order_id"));
                    item.setPlantId(rs.getInt("plant_id"));
                    item.setPlantName(rs.getString("plant_name"));
                    item.setImagePath(rs.getString("image_path"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setUnitPrice(rs.getBigDecimal("unit_price"));
                    item.setSubtotal(rs.getBigDecimal("subtotal"));
                    items.add(item);
                }
            }
        }
        return items;
    }

    /**
     * Validates status transitions and updates order_status atomically.
     * Restores stock exactly once if cancelling an eligible order.
     */
    public void updateOrderStatusTransactional(int orderId, String newStatus, String updatedBy) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String currentStatus;
                String paymentStatus;
                String paymentMethod;

                try (PreparedStatement lockOrder = conn.prepareStatement(
                        "SELECT order_status, payment_status, payment_method FROM orders WHERE order_id = ? FOR UPDATE")) {
                    lockOrder.setInt(1, orderId);
                    try (ResultSet rs = lockOrder.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Order not found: #" + orderId);
                        }
                        currentStatus = rs.getString("order_status");
                        paymentStatus = rs.getString("payment_status");
                        paymentMethod = rs.getString("payment_method");
                    }
                }

                if (!isValidTransition(currentStatus, newStatus)) {
                    throw new IllegalStateException(
                            "Invalid status transition from '" + currentStatus + "' to '" + newStatus + "'.");
                }

                String nextPaymentStatus = paymentStatus;
                if ("Delivered".equals(newStatus) && "Cash on Delivery".equalsIgnoreCase(paymentMethod)) {
                    nextPaymentStatus = "Paid";
                } else if ("Cancelled".equals(newStatus)) {
                    nextPaymentStatus = "Paid".equalsIgnoreCase(paymentStatus) ? "Refunded" : "Cancelled";

                    // Restore stock for each item (safe because transition from Cancelled -> Cancelled is blocked)
                    List<OrderItem> items = findOrderItems(conn, orderId);
                    for (OrderItem item : items) {
                        int prevStock = 0;
                        try (PreparedStatement lockPlant = conn.prepareStatement(
                                "SELECT stock_quantity FROM plants WHERE plant_id = ? FOR UPDATE")) {
                            lockPlant.setInt(1, item.getPlantId());
                            try (ResultSet prs = lockPlant.executeQuery()) {
                                if (prs.next()) {
                                    prevStock = prs.getInt("stock_quantity");
                                }
                            }
                        }
                        int restored = prevStock + item.getQuantity();
                        try (PreparedStatement restorePs = conn.prepareStatement(
                                "UPDATE plants SET stock_quantity = ? WHERE plant_id = ?")) {
                            restorePs.setInt(1, restored);
                            restorePs.setInt(2, item.getPlantId());
                            restorePs.executeUpdate();
                        }
                        PlantDAO.insertStockLog(conn, item.getPlantId(), prevStock, restored,
                                "Stock restored on cancellation of Order #" + orderId, updatedBy);
                    }
                }

                try (PreparedStatement updOrder = conn.prepareStatement(
                        "UPDATE orders SET order_status = ?, payment_status = ? WHERE order_id = ?")) {
                    updOrder.setString(1, newStatus);
                    updOrder.setString(2, nextPaymentStatus);
                    updOrder.setInt(3, orderId);
                    updOrder.executeUpdate();
                }

                try (PreparedStatement updPay = conn.prepareStatement(
                        "UPDATE payments SET payment_status = ? WHERE order_id = ?")) {
                    updPay.setString(1, nextPaymentStatus);
                    updPay.setInt(2, orderId);
                    updPay.executeUpdate();
                }

                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public static boolean isValidTransition(String current, String target) {
        if (current == null || target == null || current.equals(target)) {
            return false;
        }
        return switch (current) {
            case "Placed" -> "Confirmed".equals(target) || "Cancelled".equals(target);
            case "Confirmed" -> "Packed".equals(target) || "Cancelled".equals(target);
            case "Packed" -> "Shipped".equals(target) || "Cancelled".equals(target);
            case "Shipped" -> "Delivered".equals(target);
            default -> false; // Delivered and Cancelled are terminal states
        };
    }

    private Order mapOrderRow(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setOrderId(rs.getInt("order_id"));
        o.setCustomerId(rs.getInt("customer_id"));
        o.setCustomerName(rs.getString("customer_name"));
        o.setCustomerEmail(rs.getString("customer_email"));
        o.setOrderDate(rs.getTimestamp("order_date"));
        o.setTotalAmount(rs.getBigDecimal("total_amount"));
        o.setDeliveryAddress(rs.getString("delivery_address"));
        o.setCity(rs.getString("city"));
        o.setPincode(rs.getString("pincode"));
        o.setContactNumber(rs.getString("contact_number"));
        o.setPaymentMethod(rs.getString("payment_method"));
        o.setPaymentStatus(rs.getString("payment_status"));
        o.setOrderStatus(rs.getString("order_status"));
        o.setOrderNotes(rs.getString("order_notes"));
        return o;
    }
}
