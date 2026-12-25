package com.plantnursery.dao;

import com.plantnursery.config.DBConnection;
import com.plantnursery.model.Admin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminDAO {

    public Admin findByEmail(String email) throws SQLException {
        String sql = "SELECT admin_id, name, email, password_hash, created_at FROM admins WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Admin a = new Admin();
                    a.setAdminId(rs.getInt("admin_id"));
                    a.setName(rs.getString("name"));
                    a.setEmail(rs.getString("email"));
                    a.setPasswordHash(rs.getString("password_hash"));
                    a.setCreatedAt(rs.getTimestamp("created_at"));
                    return a;
                }
                return null;
            }
        }
    }
}
