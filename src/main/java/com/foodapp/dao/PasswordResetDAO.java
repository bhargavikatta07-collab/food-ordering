package com.foodapp.dao;

import com.foodapp.util.DBUtil;
import java.sql.*;

/** Reset tokens are stored only as SHA-256 hashes and expire after 15 minutes. */
public class PasswordResetDAO {
    public void create(int userId, String tokenHash) throws SQLException {
        try (Connection con = DBUtil.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement("DELETE FROM password_resets WHERE user_id = ?")) {
                ps.setInt(1, userId); ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO password_resets (user_id, token_hash, expires_at) "
                  + "VALUES (?, ?, DATE_ADD(NOW(), INTERVAL 15 MINUTE))")) {
                ps.setInt(1, userId); ps.setString(2, tokenHash); ps.executeUpdate();
            }
        }
    }

    /** @return the user id for a valid, unexpired token, or -1 */
    public int findUser(String tokenHash) throws SQLException {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT user_id FROM password_resets WHERE token_hash = ? AND expires_at > NOW()")) {
            ps.setString(1, tokenHash);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getInt(1) : -1; }
        }
    }

    public void delete(String tokenHash) throws SQLException {
        try (Connection con = DBUtil.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM password_resets WHERE token_hash = ?")) {
            ps.setString(1, tokenHash); ps.executeUpdate();
        }
    }
}