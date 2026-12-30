package com.pcia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.pcia.model.Project;
import com.pcia.util.DBConnection;

public class ProjectDAO {

    public int create(Project p) {
        String sql = "INSERT INTO projects (company_id, project_name, description, start_date, end_date, budget, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return -1;
            try (PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, p.getCompanyId());
                ps.setString(2, p.getProjectName());
                ps.setString(3, p.getDescription());
                if (p.getStartDate() != null) ps.setDate(4, p.getStartDate()); else ps.setNull(4, Types.DATE);
                if (p.getEndDate() != null) ps.setDate(5, p.getEndDate()); else ps.setNull(5, Types.DATE);
                if (p.getBudget() != null) ps.setBigDecimal(6, p.getBudget()); else ps.setNull(6, Types.DECIMAL);
                ps.setString(7, p.getStatus() != null ? p.getStatus() : "PLANNING");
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

    public List<Project> findByCompany(int companyId) {
        List<Project> list = new ArrayList<>();
        String sql = "SELECT p.project_id, p.company_id, p.project_name, p.description, "
                   + "p.start_date, p.end_date, p.budget, p.status, p.created_at, "
                   + "COUNT(t.task_id) AS total_tasks, "
                   + "SUM(CASE WHEN t.status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed_tasks "
                   + "FROM projects p "
                   + "LEFT JOIN tasks t ON p.project_id = t.project_id "
                   + "WHERE p.company_id = ? "
                   + "GROUP BY p.project_id "
                   + "ORDER BY p.created_at DESC";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return list;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, companyId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(mapProject(rs));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public Project findByIdAndCompany(int projectId, int companyId) {
        String sql = "SELECT p.project_id, p.company_id, p.project_name, p.description, "
                   + "p.start_date, p.end_date, p.budget, p.status, p.created_at, "
                   + "COUNT(t.task_id) AS total_tasks, "
                   + "SUM(CASE WHEN t.status = 'COMPLETED' THEN 1 ELSE 0 END) AS completed_tasks "
                   + "FROM projects p "
                   + "LEFT JOIN tasks t ON p.project_id = t.project_id "
                   + "WHERE p.project_id = ? AND p.company_id = ? "
                   + "GROUP BY p.project_id";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return null;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, projectId);
                ps.setInt(2, companyId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) return mapProject(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean update(Project p) {
        String sql = "UPDATE projects SET project_name = ?, description = ?, start_date = ?, "
                   + "end_date = ?, budget = ?, status = ? "
                   + "WHERE project_id = ? AND company_id = ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, p.getProjectName());
                ps.setString(2, p.getDescription());
                if (p.getStartDate() != null) ps.setDate(3, p.getStartDate()); else ps.setNull(3, Types.DATE);
                if (p.getEndDate() != null) ps.setDate(4, p.getEndDate()); else ps.setNull(4, Types.DATE);
                if (p.getBudget() != null) ps.setBigDecimal(5, p.getBudget()); else ps.setNull(5, Types.DECIMAL);
                ps.setString(6, p.getStatus());
                ps.setInt(7, p.getProjectId());
                ps.setInt(8, p.getCompanyId());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean assignMember(int projectId, int userId, String assignedRole) {
        String check = "SELECT member_id FROM project_members WHERE project_id = ? AND user_id = ?";
        String insert = "INSERT INTO project_members (project_id, user_id, assigned_role) VALUES (?, ?, ?)";
        String update = "UPDATE project_members SET assigned_role = ? WHERE project_id = ? AND user_id = ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(check)) {
                ps.setInt(1, projectId);
                ps.setInt(2, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        try (PreparedStatement up = con.prepareStatement(update)) {
                            up.setString(1, assignedRole);
                            up.setInt(2, projectId);
                            up.setInt(3, userId);
                            return up.executeUpdate() > 0;
                        }
                    }
                }
            }
            try (PreparedStatement ins = con.prepareStatement(insert)) {
                ins.setInt(1, projectId);
                ins.setInt(2, userId);
                ins.setString(3, assignedRole);
                return ins.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<String[]> findMembers(int projectId, int companyId) {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT u.user_id, u.full_name, u.email, u.role, pm.assigned_role "
                   + "FROM project_members pm "
                   + "JOIN projects p ON pm.project_id = p.project_id "
                   + "JOIN users u ON pm.user_id = u.user_id "
                   + "WHERE pm.project_id = ? AND p.company_id = ? "
                   + "ORDER BY u.full_name";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return list;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, projectId);
                ps.setInt(2, companyId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        list.add(new String[]{
                            String.valueOf(rs.getInt("user_id")),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("role"),
                            rs.getString("assigned_role")
                        });
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private Project mapProject(ResultSet rs) throws SQLException {
        Project p = new Project();
        p.setProjectId(rs.getInt("project_id"));
        p.setCompanyId(rs.getInt("company_id"));
        p.setProjectName(rs.getString("project_name"));
        p.setDescription(rs.getString("description"));
        p.setStartDate(rs.getDate("start_date"));
        p.setEndDate(rs.getDate("end_date"));
        p.setBudget(rs.getBigDecimal("budget"));
        p.setStatus(rs.getString("status"));
        p.setCreatedAt(rs.getTimestamp("created_at"));
        int total = rs.getInt("total_tasks");
        int completed = rs.getInt("completed_tasks");
        p.setTotalTasks(total);
        p.setCompletedTasks(completed);
        p.setProgressPercent(total > 0 ? Math.round((completed * 100.0f) / total) : 0);
        return p;
    }
}
