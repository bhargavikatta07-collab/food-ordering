package com.foodapp.dao;

import com.foodapp.model.CartItem;
import com.foodapp.model.Order;
import com.foodapp.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {
    public static final List<String> STATUSES =
        List.of("Placed", "Preparing", "Out for Delivery", "Delivered");
    public static final List<String> PAYMENT_METHODS = List.of("COD", "UPI", "CARD");

    /** Delivery charge settings (db.properties): flat fee, free from a minimum food subtotal. */
    public static double deliveryCharge() { return DBUtil.num("delivery.charge", 40); }
    public static double freeDeliveryAbove() { return DBUtil.num("delivery.free.above", 500); }

    public static double deliveryFee(double subtotal) {
        if (subtotal <= 0 || subtotal >= freeDeliveryAbove()) return 0;
        return deliveryCharge();
    }
    private static double round2(double v) { return Math.round(v * 100) / 100.0; }

    /** Food subtotal of the user's cart (prices come from the database, never from the browser). */
    public double cartSubtotal(int userId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(c.quantity * m.price), 0) FROM cart_items c "
                   + "JOIN menu_items m ON m.id = c.menu_item_id WHERE c.user_id = ?";
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return round2(rs.getDouble(1)); }
        }
    }

    /**
     * Turns the user's cart into an order inside one transaction.
     * @return the new order id, or -1 if the cart is empty
     */
    public int place(int userId, String address, String paymentMethod) throws SQLException {
        try (Connection con = DBUtil.getConnection()) {
            con.setAutoCommit(false);
            try {
                List<CartItem> cart = new ArrayList<>();
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT c.menu_item_id, c.quantity, m.price FROM cart_items c "
                      + "JOIN menu_items m ON m.id = c.menu_item_id WHERE c.user_id = ? AND m.available = 1")) {
                    ps.setInt(1, userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            CartItem c = new CartItem();
                            c.menuItemId = rs.getInt(1); c.quantity = rs.getInt(2); c.price = rs.getDouble(3);
                            cart.add(c);
                        }
                    }
                }
                if (cart.isEmpty()) { con.rollback(); return -1; }

                double subtotal = 0;
                for (CartItem c : cart) subtotal += c.price * c.quantity;
                subtotal = round2(subtotal);
                double fee = deliveryFee(subtotal);
                double total = round2(subtotal + fee);
                // COD is paid at the door; UPI/Card are the demo "online" methods and are marked paid
                String payStatus = "COD".equals(paymentMethod) ? "Pending" : "Paid";

                int orderId;
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO orders (user_id, address, subtotal, delivery_fee, total, payment_method, payment_status, status) "
                      + "VALUES (?,?,?,?,?,?,?, 'Placed')", Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, userId); ps.setString(2, address);
                    ps.setDouble(3, subtotal); ps.setDouble(4, fee); ps.setDouble(5, total);
                    ps.setString(6, paymentMethod); ps.setString(7, payStatus);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) { keys.next(); orderId = keys.getInt(1); }
                }
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO order_items (order_id, menu_item_id, quantity, price) VALUES (?,?,?,?)")) {
                    for (CartItem c : cart) {
                        ps.setInt(1, orderId); ps.setInt(2, c.menuItemId);
                        ps.setInt(3, c.quantity); ps.setDouble(4, c.price);
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                try (PreparedStatement ps = con.prepareStatement("DELETE FROM cart_items WHERE user_id = ?")) {
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                }
                con.commit();
                return orderId;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** Orders of one customer (userId > 0) or of everyone (userId = 0, for the administrator). */
    public List<Order> list(int userId) throws SQLException {
        String sql = "SELECT o.id, o.user_id, u.name, o.address, o.total, o.status, o.created_at, "
                   + "o.subtotal, o.delivery_fee, o.payment_method, o.payment_status "
                   + "FROM orders o JOIN users u ON u.id = o.user_id "
                   + (userId > 0 ? "WHERE o.user_id = ? " : "") + "ORDER BY o.id DESC";
        List<Order> out = new ArrayList<>();
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (userId > 0) ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order o = new Order();
                    o.id = rs.getInt(1); o.userId = rs.getInt(2); o.customerName = rs.getString(3);
                    o.address = rs.getString(4); o.total = rs.getDouble(5); o.status = rs.getString(6);
                    o.createdAt = rs.getTimestamp(7).toString();
                    o.subtotal = rs.getDouble(8); o.deliveryFee = rs.getDouble(9);
                    o.paymentMethod = rs.getString(10); o.paymentStatus = rs.getString(11);
                    out.add(o);
                }
            }
            try (PreparedStatement ips = con.prepareStatement(
                    "SELECT m.name, i.quantity, i.price FROM order_items i "
                  + "JOIN menu_items m ON m.id = i.menu_item_id WHERE i.order_id = ?")) {
                for (Order o : out) {
                    ips.setInt(1, o.id);
                    try (ResultSet rs = ips.executeQuery()) {
                        while (rs.next()) {
                            Order.Line l = new Order.Line();
                            l.name = rs.getString(1); l.quantity = rs.getInt(2); l.price = rs.getDouble(3);
                            o.items.add(l);
                        }
                    }
                }
            }
        }
        return out;
    }

    /** Changes the delivery status; delivering a cash-on-delivery order marks it as paid. */
    public boolean updateStatus(int orderId, String status) throws SQLException {
        if (!STATUSES.contains(status)) return false;
        String sql = "UPDATE orders SET status = ?, payment_status = "
                   + "CASE WHEN ? = 'Delivered' AND payment_method = 'COD' THEN 'Paid' ELSE payment_status END "
                   + "WHERE id = ?";
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status); ps.setString(2, status); ps.setInt(3, orderId);
            return ps.executeUpdate() > 0;
        }
    }
}