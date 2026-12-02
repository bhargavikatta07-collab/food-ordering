package com.foodapp.dao;

import com.foodapp.model.User;
import com.foodapp.util.DBUtil;
import java.sql.*;

public class UserDAO {
    /** @return false when the email is already registered */
    public boolean create(String name, String email, String phone, String hash, String role) throws SQLException {
        String sql = "INSERT INTO users (name, email, phone, password_hash, role) VALUES (?,?,?,?,?)";
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name); ps.setString(2, email); ps.setString(3, phone);
            ps.setString(4, hash); ps.setString(5, role);
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException dup) {
            return false;
        }
    }

    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT id, name, email, phone, password_hash, role FROM users WHERE email = ?";
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                User u = new User();
                u.id = rs.getInt("id"); u.name = rs.getString("name"); u.email = rs.getString("email");
                u.phone = rs.getString("phone"); u.passwordHash = rs.getString("password_hash");
                u.role = rs.getString("role");
                return u;
            }
        }
    }

    public void updatePassword(int userId, String hash) throws SQLException {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE users SET password_hash = ? WHERE id = ?")) {
            ps.setString(1, hash); ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }
}