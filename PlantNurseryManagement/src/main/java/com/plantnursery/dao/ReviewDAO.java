package com.plantnursery.dao;

import com.plantnursery.config.DBConnection;
import com.plantnursery.model.Review;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {

    public List<Review> findByPlantId(int plantId) throws SQLException {
        List<Review> list = new ArrayList<>();
        String sql = "SELECT r.*, c.name AS customer_name, p.name AS plant_name " +
                     "FROM reviews r " +
                     "JOIN customers c ON r.customer_id = c.customer_id " +
                     "JOIN plants p ON r.plant_id = p.plant_id " +
                     "WHERE r.plant_id = ? ORDER BY r.created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, plantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Review rev = new Review();
                    rev.setReviewId(rs.getInt("review_id"));
                    rev.setCustomerId(rs.getInt("customer_id"));
                    rev.setCustomerName(rs.getString("customer_name"));
                    rev.setPlantId(rs.getInt("plant_id"));
                    rev.setPlantName(rs.getString("plant_name"));
                    rev.setOrderId(rs.getInt("order_id"));
                    rev.setRating(rs.getInt("rating"));
                    rev.setReviewText(rs.getString("review_text"));
                    rev.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(rev);
                }
            }
        }
        return list;
    }

    /**
     * Checks whether a customer has already reviewed a specific plant for a specific order.
     */
    public boolean hasReviewed(int customerId, int plantId, int orderId) throws SQLException {
        String sql = "SELECT 1 FROM reviews WHERE customer_id = ? AND plant_id = ? AND order_id = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.setInt(2, plantId);
            ps.setInt(3, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    /**
     * Returns an eligible delivered orderId for (customerId, plantId) not yet reviewed, or null if none.
     */
    public Integer findEligibleDeliveredOrderId(int customerId, int plantId) throws SQLException {
        String sql = "SELECT o.order_id FROM orders o " +
                     "JOIN order_items oi ON o.order_id = oi.order_id " +
                     "WHERE o.customer_id = ? AND oi.plant_id = ? AND o.order_status = 'Delivered' " +
                     "AND NOT EXISTS (SELECT 1 FROM reviews r WHERE r.customer_id = o.customer_id " +
                     "AND r.plant_id = oi.plant_id AND r.order_id = o.order_id) " +
                     "ORDER BY o.order_date DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.setInt(2, plantId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("order_id") : null;
            }
        }
    }

    public void createReview(Review review) throws SQLException {
        // Verify order is Delivered and belongs to customer
        String verifySql = "SELECT 1 FROM orders o JOIN order_items oi ON o.order_id = oi.order_id " +
                           "WHERE o.order_id = ? AND o.customer_id = ? AND oi.plant_id = ? " +
                           "AND o.order_status = 'Delivered' LIMIT 1";
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement vps = conn.prepareStatement(verifySql)) {
                vps.setInt(1, review.getOrderId());
                vps.setInt(2, review.getCustomerId());
                vps.setInt(3, review.getPlantId());
                try (ResultSet rs = vps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalStateException("Only delivered orders can be reviewed.");
                    }
                }
            }
            String insertSql = "INSERT INTO reviews (customer_id, plant_id, order_id, rating, review_text) " +
                               "VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, review.getCustomerId());
                ps.setInt(2, review.getPlantId());
                ps.setInt(3, review.getOrderId());
                ps.setInt(4, review.getRating());
                ps.setString(5, review.getReviewText() == null ? "" : review.getReviewText().trim());
                ps.executeUpdate();
            }
        }
    }
}
