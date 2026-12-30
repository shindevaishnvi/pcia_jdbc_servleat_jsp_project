package com.pcia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.pcia.model.Notification;
import com.pcia.util.DBConnection;

public class NotificationDAO {

    public void create(int userId, String message, String type) {
        String sql = "INSERT INTO notifications (user_id, message, notification_type, is_read) "
                   + "VALUES (?, ?, ?, 0)";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ps.setString(2, message);
                ps.setString(3, type);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Notification> findByUser(int userId, int limit) {
        List<Notification> list = new ArrayList<>();
        String sql = "SELECT notification_id, user_id, message, notification_type, is_read, created_at "
                   + "FROM notifications WHERE user_id = ? ORDER BY created_at DESC LIMIT ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return list;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, userId);
                ps.setInt(2, limit);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Notification n = new Notification();
                        n.setNotificationId(rs.getInt("notification_id"));
                        n.setUserId(rs.getInt("user_id"));
                        n.setMessage(rs.getString("message"));
                        n.setNotificationType(rs.getString("notification_type"));
                        n.setRead(rs.getBoolean("is_read"));
                        n.setCreatedAt(rs.getTimestamp("created_at"));
                        list.add(n);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean markRead(int notificationId, int userId) {
        String sql = "UPDATE notifications SET is_read = 1 WHERE notification_id = ? AND user_id = ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, notificationId);
                ps.setInt(2, userId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public int countUnread(int userId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = 0";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return 0;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}
