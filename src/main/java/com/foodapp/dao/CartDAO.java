package com.foodapp.dao;

import com.foodapp.model.CartItem;
import com.foodapp.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CartDAO {
    public void add(int userId, int menuItemId) throws SQLException {
        String sql = "INSERT INTO cart_items (user_id, menu_item_id, quantity) VALUES (?,?,1) "
                   + "ON DUPLICATE KEY UPDATE quantity = quantity + 1";
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId); ps.setInt(2, menuItemId);
            ps.executeUpdate();
        }
    }

    /** Sets a new quantity; a quantity of 0 or less removes the item. */
    public void setQuantity(int userId, int menuItemId, int qty) throws SQLException {
        if (qty <= 0) { remove(userId, menuItemId); return; }
        String sql = "UPDATE cart_items SET quantity = ? WHERE user_id = ? AND menu_item_id = ?";
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, Math.min(qty, 50)); ps.setInt(2, userId); ps.setInt(3, menuItemId);
            ps.executeUpdate();
        }
    }

    public void remove(int userId, int menuItemId) throws SQLException {
        String sql = "DELETE FROM cart_items WHERE user_id = ? AND menu_item_id = ?";
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId); ps.setInt(2, menuItemId);
            ps.executeUpdate();
        }
    }

    public List<CartItem> list(int userId) throws SQLException {
        String sql = "SELECT c.menu_item_id, c.quantity, m.name, m.price FROM cart_items c "
                   + "JOIN menu_items m ON m.id = c.menu_item_id WHERE c.user_id = ? ORDER BY m.name";
        List<CartItem> out = new ArrayList<>();
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CartItem c = new CartItem();
                    c.menuItemId = rs.getInt("menu_item_id"); c.quantity = rs.getInt("quantity");
                    c.name = rs.getString("name"); c.price = rs.getDouble("price");
                    out.add(c);
                }
            }
        }
        return out;
    }
}
