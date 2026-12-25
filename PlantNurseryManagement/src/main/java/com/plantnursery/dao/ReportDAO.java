package com.plantnursery.dao;

import com.plantnursery.config.DBConnection;
import com.plantnursery.model.DashboardStats;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    public DashboardStats getDashboardStats(int lowStockThreshold) throws SQLException {
        DashboardStats stats = new DashboardStats();
        try (Connection conn = DBConnection.getConnection()) {
            stats.setTotalPlants(queryInt(conn, "SELECT COUNT(*) FROM plants WHERE is_active = TRUE"));
            stats.setTotalCustomers(queryInt(conn, "SELECT COUNT(*) FROM customers"));
            stats.setTotalOrders(queryInt(conn, "SELECT COUNT(*) FROM orders"));
            stats.setPendingOrders(queryInt(conn,
                    "SELECT COUNT(*) FROM orders WHERE order_status IN ('Placed','Confirmed','Packed','Shipped')"));
            stats.setCompletedOrders(queryInt(conn,
                    "SELECT COUNT(*) FROM orders WHERE order_status = 'Delivered'"));
            stats.setCancelledOrders(queryInt(conn,
                    "SELECT COUNT(*) FROM orders WHERE order_status = 'Cancelled'"));
            stats.setTotalRevenue(queryDecimal(conn,
                    "SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE order_status <> 'Cancelled'"));

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM plants WHERE is_active = TRUE AND stock_quantity <= ?")) {
                ps.setInt(1, lowStockThreshold);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) stats.setLowStockPlants(rs.getInt(1));
                }
            }

            // Monthly sales (last 6 months)
            String monthlySql = "SELECT DATE_FORMAT(order_date, '%Y-%m') AS ym, COALESCE(SUM(total_amount), 0) AS rev " +
                                "FROM orders WHERE order_status <> 'Cancelled' " +
                                "GROUP BY ym ORDER BY ym ASC LIMIT 12";
            try (PreparedStatement ps = conn.prepareStatement(monthlySql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stats.getMonthlySales().put(rs.getString("ym"), rs.getBigDecimal("rev"));
                }
            }

            // Order status distribution
            String statusSql = "SELECT order_status, COUNT(*) AS cnt FROM orders GROUP BY order_status";
            try (PreparedStatement ps = conn.prepareStatement(statusSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stats.getOrderStatusCounts().put(rs.getString("order_status"), rs.getInt("cnt"));
                }
            }

            // Top 6 popular plants by quantity sold
            String popSql = "SELECT p.name, COALESCE(SUM(oi.quantity), 0) AS qty " +
                            "FROM order_items oi " +
                            "JOIN orders o ON oi.order_id = o.order_id " +
                            "JOIN plants p ON oi.plant_id = p.plant_id " +
                            "WHERE o.order_status <> 'Cancelled' " +
                            "GROUP BY p.plant_id, p.name ORDER BY qty DESC LIMIT 6";
            try (PreparedStatement ps = conn.prepareStatement(popSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stats.getPopularPlants().put(rs.getString("name"), rs.getInt("qty"));
                }
            }

            // Inventory by category
            String invSql = "SELECT c.category_name, COALESCE(SUM(p.stock_quantity), 0) AS total_stock " +
                            "FROM categories c LEFT JOIN plants p ON c.category_id = p.category_id AND p.is_active = TRUE " +
                            "GROUP BY c.category_id, c.category_name ORDER BY total_stock DESC";
            try (PreparedStatement ps = conn.prepareStatement(invSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    stats.getInventoryByCategory().put(rs.getString("category_name"), rs.getInt("total_stock"));
                }
            }
        }
        return stats;
    }

    public List<String[]> getDailySalesRows(LocalDate from, LocalDate to) throws SQLException {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT DATE(order_date) AS dt, COUNT(*) AS orders_cnt, " +
                     "SUM(CASE WHEN order_status = 'Delivered' THEN 1 ELSE 0 END) AS delivered_cnt, " +
                     "SUM(CASE WHEN order_status = 'Cancelled' THEN 1 ELSE 0 END) AS cancelled_cnt, " +
                     "COALESCE(SUM(CASE WHEN order_status <> 'Cancelled' THEN total_amount ELSE 0 END), 0) AS revenue " +
                     "FROM orders WHERE DATE(order_date) BETWEEN ? AND ? " +
                     "GROUP BY DATE(order_date) ORDER BY dt DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new String[]{
                            rs.getString("dt"),
                            String.valueOf(rs.getInt("orders_cnt")),
                            String.valueOf(rs.getInt("delivered_cnt")),
                            String.valueOf(rs.getInt("cancelled_cnt")),
                            rs.getBigDecimal("revenue").toPlainString()
                    });
                }
            }
        }
        return rows;
    }

    public List<String[]> getMonthlySalesRows(LocalDate from, LocalDate to) throws SQLException {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT DATE_FORMAT(order_date, '%Y-%m') AS ym, COUNT(*) AS orders_cnt, " +
                     "SUM(CASE WHEN order_status = 'Delivered' THEN 1 ELSE 0 END) AS delivered_cnt, " +
                     "SUM(CASE WHEN order_status = 'Cancelled' THEN 1 ELSE 0 END) AS cancelled_cnt, " +
                     "COALESCE(SUM(CASE WHEN order_status <> 'Cancelled' THEN total_amount ELSE 0 END), 0) AS revenue " +
                     "FROM orders WHERE DATE(order_date) BETWEEN ? AND ? " +
                     "GROUP BY ym ORDER BY ym DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new String[]{
                            rs.getString("ym"),
                            String.valueOf(rs.getInt("orders_cnt")),
                            String.valueOf(rs.getInt("delivered_cnt")),
                            String.valueOf(rs.getInt("cancelled_cnt")),
                            rs.getBigDecimal("revenue").toPlainString()
                    });
                }
            }
        }
        return rows;
    }

    public List<String[]> getPopularPlantsRows(LocalDate from, LocalDate to) throws SQLException {
        List<String[]> rows = new ArrayList<>();
        String sql = "SELECT p.name, c.category_name, COALESCE(SUM(oi.quantity), 0) AS units_sold, " +
                     "COALESCE(SUM(oi.subtotal), 0) AS total_sales " +
                     "FROM order_items oi " +
                     "JOIN orders o ON oi.order_id = o.order_id " +
                     "JOIN plants p ON oi.plant_id = p.plant_id " +
                     "JOIN categories c ON p.category_id = c.category_id " +
                     "WHERE o.order_status <> 'Cancelled' AND DATE(o.order_date) BETWEEN ? AND ? " +
                     "GROUP BY p.plant_id, p.name, c.category_name ORDER BY units_sold DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new String[]{
                            rs.getString("name"),
                            rs.getString("category_name"),
                            String.valueOf(rs.getInt("units_sold")),
                            rs.getBigDecimal("total_sales").toPlainString()
                    });
                }
            }
        }
        return rows;
    }

    private int queryInt(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private BigDecimal queryDecimal(Connection conn, String sql) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getBigDecimal(1) != null ? rs.getBigDecimal(1) : BigDecimal.ZERO;
        }
    }
}
