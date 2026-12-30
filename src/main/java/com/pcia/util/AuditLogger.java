package com.pcia.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

public final class AuditLogger {

    private AuditLogger() {
    }

    public static void log(Integer userId, String action, String entityType,
                           Integer entityId, String details) {
        String sql = "INSERT INTO audit_logs (user_id, action, entity_type, entity_id, details) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) {
                return;
            }
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                if (userId != null) {
                    ps.setInt(1, userId);
                } else {
                    ps.setNull(1, Types.INTEGER);
                }
                ps.setString(2, action);
                ps.setString(3, entityType);
                if (entityId != null) {
                    ps.setInt(4, entityId);
                } else {
                    ps.setNull(4, Types.INTEGER);
                }
                ps.setString(5, details);
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
