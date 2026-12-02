package com.foodapp.dao;

import com.foodapp.model.Review;
import com.foodapp.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReviewDAO {
    public List<Review> list(int menuItemId) throws SQLException {
        String sql = "SELECT r.id, r.user_id, u.name, r.rating, r.comment, r.created_at FROM reviews r "
                   + "JOIN users u ON u.id = r.user_id WHERE r.menu_item_id = ? ORDER BY r.created_at DESC, r.id DESC";
        List<Review> out = new ArrayList<>();
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, menuItemId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Review r = new Review();
                    r.id = rs.getInt(1); r.userId = rs.getInt(2); r.userName = rs.getString(3);
                    r.rating = rs.getInt(4); r.comment = rs.getString(5);
                    r.createdAt = rs.getTimestamp(6).toString().substring(0, 10);
                    out.add(r);
                }
            }
        }
        return out;
    }

    /** A customer may review a dish only after ordering it. */
    public boolean hasOrdered(int userId, int menuItemId) throws SQLException {
        String sql = "SELECT 1 FROM order_items i JOIN orders o ON o.id = i.order_id "
                   + "WHERE o.user_id = ? AND i.menu_item_id = ? LIMIT 1";
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId); ps.setInt(2, menuItemId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    /** One review per customer per dish; a second submission replaces the first. */
    public void save(int userId, int menuItemId, int rating, String comment) throws SQLException {
        String sql = "INSERT INTO reviews (user_id, menu_item_id, rating, comment) VALUES (?,?,?,?) "
                   + "ON DUPLICATE KEY UPDATE rating = VALUES(rating), comment = VALUES(comment), created_at = CURRENT_TIMESTAMP";
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId); ps.setInt(2, menuItemId); ps.setInt(3, rating); ps.setString(4, comment);
            ps.executeUpdate();
        }
    }
}