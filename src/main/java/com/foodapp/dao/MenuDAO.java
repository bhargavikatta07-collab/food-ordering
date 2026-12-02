package com.foodapp.dao;

import com.foodapp.model.MenuItem;
import com.foodapp.util.DBUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MenuDAO {
    private static final String SELECT =
        "SELECT m.id, m.name, m.category, m.price, m.description, m.image, m.available, "
      + "COALESCE(r.avg_r, 0) AS avg_r, COALESCE(r.cnt_r, 0) AS cnt_r FROM menu_items m "
      + "LEFT JOIN (SELECT menu_item_id, AVG(rating) AS avg_r, COUNT(*) AS cnt_r "
      + "FROM reviews GROUP BY menu_item_id) r ON r.menu_item_id = m.id WHERE 1=1";

    /** Customer view: available dishes only; category and search text are optional filters. */
    public List<MenuItem> find(String category, String search) throws SQLException {
        return query(true, category, search);
    }

    /** Admin view: every dish, including hidden ones. */
    public List<MenuItem> findAll() throws SQLException {
        return query(false, null, null);
    }

    private List<MenuItem> query(boolean onlyAvailable, String category, String search) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT);
        List<String> args = new ArrayList<>();
        if (onlyAvailable) sql.append(" AND m.available = 1");
        if (category != null && !category.isBlank()) { sql.append(" AND m.category = ?"); args.add(category); }
        if (search != null && !search.isBlank()) { sql.append(" AND m.name LIKE ?"); args.add("%" + search.trim() + "%"); }
        sql.append(" ORDER BY m.category, m.name");
        List<MenuItem> out = new ArrayList<>();
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < args.size(); i++) ps.setString(i + 1, args.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MenuItem m = new MenuItem();
                    m.id = rs.getInt("id"); m.name = rs.getString("name"); m.category = rs.getString("category");
                    m.price = rs.getDouble("price"); m.description = rs.getString("description");
                    m.image = rs.getString("image"); m.available = rs.getBoolean("available");
                    m.avgRating = Math.round(rs.getDouble("avg_r") * 10) / 10.0;
                    m.reviewCount = rs.getInt("cnt_r");
                    out.add(m);
                }
            }
        }
        return out;
    }

    /** Inserts a new dish (id = 0) or updates an existing one. */
    public void save(MenuItem m) throws SQLException {
        String sql = m.id > 0
            ? "UPDATE menu_items SET name=?, category=?, price=?, description=?, image=?, available=? WHERE id=?"
            : "INSERT INTO menu_items (name, category, price, description, image, available) VALUES (?,?,?,?,?,?)";
        try (Connection con = DBUtil.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, m.name); ps.setString(2, m.category); ps.setDouble(3, m.price);
            ps.setString(4, m.description); ps.setString(5, m.image); ps.setBoolean(6, m.available);
            if (m.id > 0) ps.setInt(7, m.id);
            ps.executeUpdate();
        }
    }

    /** Shows or hides a dish (dishes are hidden, never deleted, so old orders keep working). */
    public boolean setAvailable(int id, boolean available) throws SQLException {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("UPDATE menu_items SET available=? WHERE id=?")) {
            ps.setBoolean(1, available); ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }
}