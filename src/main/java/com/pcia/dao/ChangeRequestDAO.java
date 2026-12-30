package com.pcia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.pcia.model.ChangeRequest;
import com.pcia.util.DBConnection;

public class ChangeRequestDAO {

    public int create(ChangeRequest cr, int linkedTaskId) {
        String sql = "INSERT INTO change_requests (project_id, requested_by, title, description, reason, priority, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, 'PENDING')";
        String linkSql = "INSERT INTO change_request_tasks (change_id, task_id) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return -1;
            con.setAutoCommit(false);
            int changeId = -1;
            try (PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, cr.getProjectId());
                ps.setInt(2, cr.getRequestedBy());
                ps.setString(3, cr.getTitle());
                ps.setString(4, cr.getDescription());
                ps.setString(5, cr.getReason());
                ps.setString(6, cr.getPriority() != null ? cr.getPriority() : "MEDIUM");
                if (ps.executeUpdate() > 0) {
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) changeId = rs.getInt(1);
                    }
                }
            }
            if (changeId > 0 && linkedTaskId > 0) {
                try (PreparedStatement lps = con.prepareStatement(linkSql)) {
                    lps.setInt(1, changeId);
                    lps.setInt(2, linkedTaskId);
                    lps.executeUpdate();
                }
            }
            con.commit();
            return changeId;
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public List<ChangeRequest> findByCompany(int companyId) {
        List<ChangeRequest> list = new ArrayList<>();
        String sql = "SELECT cr.*, p.project_name, u.full_name AS requested_by_name "
                   + "FROM change_requests cr "
                   + "JOIN projects p ON cr.project_id = p.project_id "
                   + "LEFT JOIN users u ON cr.requested_by = u.user_id "
                   + "WHERE p.company_id = ? ORDER BY cr.requested_at DESC";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return list;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, companyId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) list.add(mapChangeRequest(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public ChangeRequest findByIdAndCompany(int changeId, int companyId) {
        String sql = "SELECT cr.*, p.project_name, u.full_name AS requested_by_name "
                   + "FROM change_requests cr "
                   + "JOIN projects p ON cr.project_id = p.project_id "
                   + "LEFT JOIN users u ON cr.requested_by = u.user_id "
                   + "WHERE cr.change_id = ? AND p.company_id = ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return null;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, changeId);
                ps.setInt(2, companyId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return mapChangeRequest(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Integer> findLinkedTaskIds(int changeId) {
        List<Integer> ids = new ArrayList<>();
        String sql = "SELECT task_id FROM change_request_tasks WHERE change_id = ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return ids;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, changeId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) ids.add(rs.getInt("task_id"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ids;
    }

    public boolean updateStatus(int changeId, int companyId, String status) {
        String sql = "UPDATE change_requests cr JOIN projects p ON cr.project_id = p.project_id "
                   + "SET cr.status = ? WHERE cr.change_id = ? AND p.company_id = ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, status);
                ps.setInt(2, changeId);
                ps.setInt(3, companyId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private ChangeRequest mapChangeRequest(ResultSet rs) throws SQLException {
        ChangeRequest cr = new ChangeRequest();
        cr.setChangeId(rs.getInt("change_id"));
        cr.setProjectId(rs.getInt("project_id"));
        cr.setRequestedBy(rs.getInt("requested_by"));
        cr.setTitle(rs.getString("title"));
        cr.setDescription(rs.getString("description"));
        cr.setReason(rs.getString("reason"));
        cr.setPriority(rs.getString("priority"));
        cr.setStatus(rs.getString("status"));
        cr.setRequestedAt(rs.getTimestamp("requested_at"));
        cr.setProjectName(rs.getString("project_name"));
        cr.setRequestedByName(rs.getString("requested_by_name"));
        return cr;
    }
}
