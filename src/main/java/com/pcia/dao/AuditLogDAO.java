package com.pcia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.pcia.model.AuditLog;
import com.pcia.util.DBConnection;

public class AuditLogDAO {

    public List<AuditLog> findRecent(int companyId, boolean isSuperAdmin, int limit) {
        List<AuditLog> list = new ArrayList<>();
        String sql = isSuperAdmin
                ? "SELECT al.*, u.full_name AS user_name FROM audit_logs al "
                  + "LEFT JOIN users u ON al.user_id = u.user_id "
                  + "ORDER BY al.created_at DESC LIMIT ?"
                : "SELECT al.*, u.full_name AS user_name FROM audit_logs al "
                  + "JOIN users u ON al.user_id = u.user_id "
                  + "WHERE u.company_id = ? ORDER BY al.created_at DESC LIMIT ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return list;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                if (isSuperAdmin) {
                    ps.setInt(1, limit);
                } else {
                    ps.setInt(1, companyId);
                    ps.setInt(2, limit);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        AuditLog log = new AuditLog();
                        log.setLogId(rs.getInt("log_id"));
                        int uid = rs.getInt("user_id");
                        log.setUserId(rs.wasNull() ? null : uid);
                        log.setUserName(rs.getString("user_name"));
                        log.setAction(rs.getString("action"));
                        log.setEntityType(rs.getString("entity_type"));
                        int eid = rs.getInt("entity_id");
                        log.setEntityId(rs.wasNull() ? null : eid);
                        log.setDetails(rs.getString("details"));
                        log.setCreatedAt(rs.getTimestamp("created_at"));
                        list.add(log);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
