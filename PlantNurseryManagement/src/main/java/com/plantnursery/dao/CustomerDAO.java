package com.plantnursery.dao;

import com.plantnursery.config.DBConnection;
import com.plantnursery.model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT 1 FROM customers WHERE LOWER(email) = LOWER(?) LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public Customer register(Customer customer) throws SQLException {
        String sql = "INSERT INTO customers (name, email, phone, password_hash, address, city, pincode) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, customer.getName().trim());
            ps.setString(2, customer.getEmail().trim().toLowerCase());
            ps.setString(3, customer.getPhone().trim());
            ps.setString(4, customer.getPasswordHash());
            ps.setString(5, customer.getAddress().trim());
            ps.setString(6, customer.getCity().trim());
            ps.setString(7, customer.getPincode().trim());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    customer.setCustomerId(keys.getInt(1));
                }
            }
            return findById(customer.getCustomerId());
        }
    }

    public Customer findByEmail(String email) throws SQLException {
        String sql = "SELECT customer_id, name, email, phone, password_hash, address, city, pincode, created_at " +
                     "FROM customers WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs, true) : null;
            }
        }
    }

    public Customer findById(int customerId) throws SQLException {
        String sql = "SELECT customer_id, name, email, phone, address, city, pincode, created_at " +
                     "FROM customers WHERE customer_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs, false) : null;
            }
        }
    }

    public List<Customer> findAll(String searchQuery) throws SQLException {
        List<Customer> list = new ArrayList<>();
        boolean hasSearch = searchQuery != null && !searchQuery.trim().isEmpty();
        String sql = "SELECT customer_id, name, email, phone, address, city, pincode, created_at FROM customers " +
                     (hasSearch ? "WHERE LOWER(name) LIKE ? OR LOWER(email) LIKE ? OR phone LIKE ? OR LOWER(city) LIKE ? " : "") +
                     "ORDER BY created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (hasSearch) {
                String pattern = "%" + searchQuery.trim().toLowerCase() + "%";
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
                ps.setString(4, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs, false));
                }
            }
        }
        return list;
    }

    private Customer mapRow(ResultSet rs, boolean includePasswordHash) throws SQLException {
        Customer c = new Customer();
        c.setCustomerId(rs.getInt("customer_id"));
        c.setName(rs.getString("name"));
        c.setEmail(rs.getString("email"));
        c.setPhone(rs.getString("phone"));
        if (includePasswordHash) {
            c.setPasswordHash(rs.getString("password_hash"));
        }
        c.setAddress(rs.getString("address"));
        c.setCity(rs.getString("city"));
        c.setPincode(rs.getString("pincode"));
        c.setCreatedAt(rs.getTimestamp("created_at"));
        return c;
    }
}
