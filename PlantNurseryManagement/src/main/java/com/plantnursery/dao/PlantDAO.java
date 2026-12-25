package com.plantnursery.dao;

import com.plantnursery.config.DBConnection;
import com.plantnursery.model.Plant;
import com.plantnursery.model.StockLog;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PlantDAO {

    private static final String BASE_SELECT =
            "SELECT p.plant_id, p.category_id, c.category_name, p.name, p.description, p.price, " +
            "p.stock_quantity, p.image_path, p.watering_requirements, p.sunlight_requirements, " +
            "p.soil_requirements, p.care_instructions, p.is_active, p.created_at, p.updated_at, " +
            "COALESCE(AVG(r.rating), 0) AS avg_rating, COUNT(r.review_id) AS review_count " +
            "FROM plants p " +
            "JOIN categories c ON p.category_id = c.category_id " +
            "LEFT JOIN reviews r ON p.plant_id = r.plant_id ";

    private static final String GROUP_BY =
            "GROUP BY p.plant_id, p.category_id, c.category_name, p.name, p.description, p.price, " +
            "p.stock_quantity, p.image_path, p.watering_requirements, p.sunlight_requirements, " +
            "p.soil_requirements, p.care_instructions, p.is_active, p.created_at, p.updated_at ";

    public List<Plant> findAll(boolean activeOnly) throws SQLException {
        List<Plant> list = new ArrayList<>();
        String sql = BASE_SELECT + (activeOnly ? "WHERE p.is_active = TRUE " : "") + GROUP_BY + "ORDER BY p.plant_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Plant> findFeatured(int limit) throws SQLException {
        List<Plant> list = new ArrayList<>();
        String sql = BASE_SELECT +
                "WHERE p.is_active = TRUE " +
                GROUP_BY +
                "ORDER BY CASE WHEN p.name IN ('Snake Plant','Peace Lily','Jade Plant','Money Plant') THEN 0 ELSE 1 END, " +
                "p.plant_id ASC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Plant> searchAndFilter(String keyword, Integer categoryId, BigDecimal minPrice,
                                       BigDecimal maxPrice, boolean inStockOnly, String sortOrder,
                                       boolean activeOnly) throws SQLException {
        StringBuilder sb = new StringBuilder(BASE_SELECT);
        List<Object> params = new ArrayList<>();
        List<String> where = new ArrayList<>();

        if (activeOnly) {
            where.add("p.is_active = TRUE");
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            where.add("(LOWER(p.name) LIKE ? OR LOWER(p.description) LIKE ? OR LOWER(c.category_name) LIKE ?)");
            String pat = "%" + keyword.trim().toLowerCase() + "%";
            params.add(pat);
            params.add(pat);
            params.add(pat);
        }
        if (categoryId != null && categoryId > 0) {
            where.add("p.category_id = ?");
            params.add(categoryId);
        }
        if (minPrice != null) {
            where.add("p.price >= ?");
            params.add(minPrice);
        }
        if (maxPrice != null) {
            where.add("p.price <= ?");
            params.add(maxPrice);
        }
        if (inStockOnly) {
            where.add("p.stock_quantity > 0");
        }

        if (!where.isEmpty()) {
            sb.append("WHERE ").append(String.join(" AND ", where)).append(" ");
        }
        sb.append(GROUP_BY);

        if ("PRICE_ASC".equalsIgnoreCase(sortOrder)) {
            sb.append("ORDER BY p.price ASC, p.plant_id ASC");
        } else if ("PRICE_DESC".equalsIgnoreCase(sortOrder)) {
            sb.append("ORDER BY p.price DESC, p.plant_id ASC");
        } else if ("RATING_DESC".equalsIgnoreCase(sortOrder)) {
            sb.append("ORDER BY avg_rating DESC, review_count DESC, p.plant_id ASC");
        } else {
            sb.append("ORDER BY p.plant_id ASC");
        }

        List<Plant> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sb.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Plant findById(int plantId) throws SQLException {
        String sql = BASE_SELECT + "WHERE p.plant_id = ? " + GROUP_BY;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, plantId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    public Plant create(Plant plant, String updatedBy) throws SQLException {
        String sql = "INSERT INTO plants (category_id, name, description, price, stock_quantity, image_path, " +
                     "watering_requirements, sunlight_requirements, soil_requirements, care_instructions, is_active) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, plant.getCategoryId());
                ps.setString(2, plant.getName().trim());
                ps.setString(3, plant.getDescription());
                ps.setBigDecimal(4, plant.getPrice());
                ps.setInt(5, plant.getStockQuantity());
                ps.setString(6, plant.getImagePath());
                ps.setString(7, plant.getWateringRequirements());
                ps.setString(8, plant.getSunlightRequirements());
                ps.setString(9, plant.getSoilRequirements());
                ps.setString(10, plant.getCareInstructions());
                ps.setBoolean(11, plant.isActive());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        plant.setPlantId(keys.getInt(1));
                    }
                }
                insertStockLog(conn, plant.getPlantId(), 0, plant.getStockQuantity(),
                        "New plant added to nursery", updatedBy);
                conn.commit();
                return findById(plant.getPlantId());
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public Plant update(Plant plant) throws SQLException {
        String sql = "UPDATE plants SET category_id = ?, name = ?, description = ?, price = ?, " +
                     "image_path = ?, watering_requirements = ?, sunlight_requirements = ?, " +
                     "soil_requirements = ?, care_instructions = ?, is_active = ? WHERE plant_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, plant.getCategoryId());
            ps.setString(2, plant.getName().trim());
            ps.setString(3, plant.getDescription());
            ps.setBigDecimal(4, plant.getPrice());
            ps.setString(5, plant.getImagePath());
            ps.setString(6, plant.getWateringRequirements());
            ps.setString(7, plant.getSunlightRequirements());
            ps.setString(8, plant.getSoilRequirements());
            ps.setString(9, plant.getCareInstructions());
            ps.setBoolean(10, plant.isActive());
            ps.setInt(11, plant.getPlantId());
            ps.executeUpdate();
            return findById(plant.getPlantId());
        }
    }

    public void updateStockWithLog(int plantId, int newQuantity, String reason, String updatedBy) throws SQLException {
        if (newQuantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        }
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int prev = 0;
                try (PreparedStatement lock = conn.prepareStatement(
                        "SELECT stock_quantity FROM plants WHERE plant_id = ? FOR UPDATE")) {
                    lock.setInt(1, plantId);
                    try (ResultSet rs = lock.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Plant not found: " + plantId);
                        }
                        prev = rs.getInt("stock_quantity");
                    }
                }
                try (PreparedStatement upd = conn.prepareStatement(
                        "UPDATE plants SET stock_quantity = ? WHERE plant_id = ?")) {
                    upd.setInt(1, newQuantity);
                    upd.setInt(2, plantId);
                    upd.executeUpdate();
                }
                insertStockLog(conn, plantId, prev, newQuantity,
                        reason == null || reason.isBlank() ? "Manual inventory adjustment" : reason.trim(),
                        updatedBy);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public boolean hasOrderReferences(int plantId) throws SQLException {
        String sql = "SELECT 1 FROM order_items WHERE plant_id = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, plantId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void setActiveStatus(int plantId, boolean active) throws SQLException {
        String sql = "UPDATE plants SET is_active = ? WHERE plant_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, plantId);
            ps.executeUpdate();
        }
    }

    public void deleteHard(int plantId) throws SQLException {
        String sql = "DELETE FROM plants WHERE plant_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, plantId);
            ps.executeUpdate();
        }
    }

    public List<Plant> findLowStockPlants(int threshold) throws SQLException {
        List<Plant> list = new ArrayList<>();
        String sql = BASE_SELECT +
                "WHERE p.is_active = TRUE AND p.stock_quantity <= ? " +
                GROUP_BY +
                "ORDER BY p.stock_quantity ASC, p.name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, threshold);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<StockLog> findRecentStockLogs(int limit) throws SQLException {
        List<StockLog> list = new ArrayList<>();
        String sql = "SELECT sl.log_id, sl.plant_id, p.name AS plant_name, sl.previous_quantity, " +
                     "sl.new_quantity, sl.change_reason, sl.updated_by, sl.created_at " +
                     "FROM stock_logs sl JOIN plants p ON sl.plant_id = p.plant_id " +
                     "ORDER BY sl.created_at DESC, sl.log_id DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    StockLog log = new StockLog();
                    log.setLogId(rs.getInt("log_id"));
                    log.setPlantId(rs.getInt("plant_id"));
                    log.setPlantName(rs.getString("plant_name"));
                    log.setPreviousQuantity(rs.getInt("previous_quantity"));
                    log.setNewQuantity(rs.getInt("new_quantity"));
                    log.setChangeReason(rs.getString("change_reason"));
                    log.setUpdatedBy(rs.getString("updated_by"));
                    log.setCreatedAt(rs.getTimestamp("created_at"));
                    list.add(log);
                }
            }
        }
        return list;
    }

    public int getLowStockThreshold() throws SQLException {
        String sql = "SELECT setting_value FROM app_settings WHERE setting_key = 'low_stock_threshold'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                try {
                    return Integer.parseInt(rs.getString("setting_value").trim());
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return DBConnection.getDefaultLowStockThreshold();
    }

    public void updateLowStockThreshold(int threshold) throws SQLException {
        String sql = "INSERT INTO app_settings (setting_key, setting_value) VALUES ('low_stock_threshold', ?) " +
                     "ON DUPLICATE KEY UPDATE setting_value = VALUES(setting_value)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, String.valueOf(threshold));
            ps.executeUpdate();
        }
    }

    public static void insertStockLog(Connection conn, int plantId, int prevQty, int newQty,
                                      String reason, String updatedBy) throws SQLException {
        String sql = "INSERT INTO stock_logs (plant_id, previous_quantity, new_quantity, change_reason, updated_by) " +
                     "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, plantId);
            ps.setInt(2, prevQty);
            ps.setInt(3, newQty);
            ps.setString(4, reason);
            ps.setString(5, updatedBy);
            ps.executeUpdate();
        }
    }

    private Plant mapRow(ResultSet rs) throws SQLException {
        Plant p = new Plant();
        p.setPlantId(rs.getInt("plant_id"));
        p.setCategoryId(rs.getInt("category_id"));
        p.setCategoryName(rs.getString("category_name"));
        p.setName(rs.getString("name"));
        p.setDescription(rs.getString("description"));
        p.setPrice(rs.getBigDecimal("price"));
        p.setStockQuantity(rs.getInt("stock_quantity"));
        p.setImagePath(rs.getString("image_path"));
        p.setWateringRequirements(rs.getString("watering_requirements"));
        p.setSunlightRequirements(rs.getString("sunlight_requirements"));
        p.setSoilRequirements(rs.getString("soil_requirements"));
        p.setCareInstructions(rs.getString("care_instructions"));
        p.setActive(rs.getBoolean("is_active"));
        p.setCreatedAt(rs.getTimestamp("created_at"));
        p.setUpdatedAt(rs.getTimestamp("updated_at"));
        p.setAverageRating(Math.round(rs.getDouble("avg_rating") * 10.0) / 10.0);
        p.setReviewCount(rs.getInt("review_count"));
        return p;
    }
}
