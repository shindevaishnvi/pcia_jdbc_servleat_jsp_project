package com.pcia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.pcia.model.Task;
import com.pcia.util.DBConnection;

public class TaskDAO {

    public int create(Task t) {
        String sql = "INSERT INTO tasks (project_id, assigned_user_id, task_name, description, "
                   + "start_date, due_date, estimated_hours, actual_hours, priority, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return -1;
            try (PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, t.getProjectId());
                if (t.getAssignedUserId() != null) ps.setInt(2, t.getAssignedUserId()); else ps.setNull(2, Types.INTEGER);
                ps.setString(3, t.getTaskName());
                ps.setString(4, t.getDescription());
                if (t.getStartDate() != null) ps.setDate(5, t.getStartDate()); else ps.setNull(5, Types.DATE);
                if (t.getDueDate() != null) ps.setDate(6, t.getDueDate()); else ps.setNull(6, Types.DATE);
                if (t.getEstimatedHours() != null) ps.setBigDecimal(7, t.getEstimatedHours()); else ps.setNull(7, Types.DECIMAL);
                if (t.getActualHours() != null) ps.setBigDecimal(8, t.getActualHours()); else ps.setBigDecimal(8, java.math.BigDecimal.ZERO);
                ps.setString(9, t.getPriority() != null ? t.getPriority() : "MEDIUM");
                ps.setString(10, t.getStatus() != null ? t.getStatus() : "TODO");
                if (ps.executeUpdate() > 0) {
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public List<Task> findByCompany(int companyId) {
        String sql = "SELECT t.*, p.project_name, u.full_name AS assigned_user_name "
                   + "FROM tasks t "
                   + "JOIN projects p ON t.project_id = p.project_id "
                   + "LEFT JOIN users u ON t.assigned_user_id = u.user_id "
                   + "WHERE p.company_id = ? "
                   + "ORDER BY t.task_id DESC";
        return queryTasks(sql, companyId, null);
    }

    public List<Task> findByProjectAndCompany(int projectId, int companyId) {
        String sql = "SELECT t.*, p.project_name, u.full_name AS assigned_user_name "
                   + "FROM tasks t "
                   + "JOIN projects p ON t.project_id = p.project_id "
                   + "LEFT JOIN users u ON t.assigned_user_id = u.user_id "
                   + "WHERE p.company_id = ? AND t.project_id = ? "
                   + "ORDER BY t.task_id ASC";
        return queryTasks(sql, companyId, projectId);
    }

    public Task findByIdAndCompany(int taskId, int companyId) {
        String sql = "SELECT t.*, p.project_name, u.full_name AS assigned_user_name "
                   + "FROM tasks t "
                   + "JOIN projects p ON t.project_id = p.project_id "
                   + "LEFT JOIN users u ON t.assigned_user_id = u.user_id "
                   + "WHERE t.task_id = ? AND p.company_id = ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return null;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, taskId);
                ps.setInt(2, companyId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return mapTask(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateStatusAndHours(int taskId, int companyId, int userId,
                                        String newStatus, java.math.BigDecimal actualHours, String note) {
        Task existing = findByIdAndCompany(taskId, companyId);
        if (existing == null) return false;

        String sql = "UPDATE tasks t JOIN projects p ON t.project_id = p.project_id "
                   + "SET t.status = ?, t.actual_hours = ? "
                   + "WHERE t.task_id = ? AND p.company_id = ?";
        String logSql = "INSERT INTO task_updates (task_id, user_id, update_description, old_status, new_status) "
                      + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return false;
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, newStatus);
                ps.setBigDecimal(2, actualHours != null ? actualHours : existing.getActualHours());
                ps.setInt(3, taskId);
                ps.setInt(4, companyId);
                ps.executeUpdate();
            }
            try (PreparedStatement lps = con.prepareStatement(logSql)) {
                lps.setInt(1, taskId);
                lps.setInt(2, userId);
                lps.setString(3, note != null && !note.isEmpty() ? note : "Status updated");
                lps.setString(4, existing.getStatus());
                lps.setString(5, newStatus);
                lps.executeUpdate();
            }
            con.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteSafe(int taskId, int companyId) {
        String sql = "DELETE t FROM tasks t JOIN projects p ON t.project_id = p.project_id "
                   + "WHERE t.task_id = ? AND p.company_id = ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, taskId);
                ps.setInt(2, companyId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private List<Task> queryTasks(String sql, int companyId, Integer projectId) {
        List<Task> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return list;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, companyId);
                if (projectId != null) ps.setInt(2, projectId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) list.add(mapTask(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private Task mapTask(ResultSet rs) throws SQLException {
        Task t = new Task();
        t.setTaskId(rs.getInt("task_id"));
        t.setProjectId(rs.getInt("project_id"));
        int uid = rs.getInt("assigned_user_id");
        t.setAssignedUserId(rs.wasNull() ? null : uid);
        t.setTaskName(rs.getString("task_name"));
        t.setDescription(rs.getString("description"));
        t.setStartDate(rs.getDate("start_date"));
        t.setDueDate(rs.getDate("due_date"));
        t.setEstimatedHours(rs.getBigDecimal("estimated_hours"));
        t.setActualHours(rs.getBigDecimal("actual_hours"));
        t.setPriority(rs.getString("priority"));
        t.setStatus(rs.getString("status"));
        t.setProjectName(rs.getString("project_name"));
        t.setAssignedUserName(rs.getString("assigned_user_name"));
        return t;
    }
}
