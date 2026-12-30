package com.pcia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.pcia.model.TaskDependency;
import com.pcia.util.DBConnection;

public class DependencyDAO {

    public boolean addDependency(int taskId, int dependsOnTaskId) {
        String sql = "INSERT INTO task_dependencies (task_id, depends_on_task_id) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, taskId);
                ps.setInt(2, dependsOnTaskId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean deleteDependency(int dependencyId, int companyId) {
        String sql = "DELETE td FROM task_dependencies td "
                   + "JOIN tasks t ON td.task_id = t.task_id "
                   + "JOIN projects p ON t.project_id = p.project_id "
                   + "WHERE td.dependency_id = ? AND p.company_id = ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, dependencyId);
                ps.setInt(2, companyId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<TaskDependency> findByCompany(int companyId) {
        List<TaskDependency> list = new ArrayList<>();
        String sql = "SELECT td.dependency_id, td.task_id, td.depends_on_task_id, "
                   + "t1.task_name AS task_name, t2.task_name AS depends_on_task_name, "
                   + "p.project_name, p.project_id "
                   + "FROM task_dependencies td "
                   + "JOIN tasks t1 ON td.task_id = t1.task_id "
                   + "JOIN tasks t2 ON td.depends_on_task_id = t2.task_id "
                   + "JOIN projects p ON t1.project_id = p.project_id "
                   + "WHERE p.company_id = ? ORDER BY p.project_name, td.dependency_id DESC";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return list;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, companyId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) list.add(mapDependency(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<TaskDependency> findByProjectAndCompany(int projectId, int companyId) {
        List<TaskDependency> list = new ArrayList<>();
        String sql = "SELECT td.dependency_id, td.task_id, td.depends_on_task_id, "
                   + "t1.task_name AS task_name, t2.task_name AS depends_on_task_name, "
                   + "p.project_name, p.project_id "
                   + "FROM task_dependencies td "
                   + "JOIN tasks t1 ON td.task_id = t1.task_id "
                   + "JOIN tasks t2 ON td.depends_on_task_id = t2.task_id "
                   + "JOIN projects p ON t1.project_id = p.project_id "
                   + "WHERE p.company_id = ? AND p.project_id = ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return list;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, companyId);
                ps.setInt(2, projectId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) list.add(mapDependency(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    private TaskDependency mapDependency(ResultSet rs) throws SQLException {
        TaskDependency d = new TaskDependency();
        d.setDependencyId(rs.getInt("dependency_id"));
        d.setTaskId(rs.getInt("task_id"));
        d.setDependsOnTaskId(rs.getInt("depends_on_task_id"));
        d.setTaskName(rs.getString("task_name"));
        d.setDependsOnTaskName(rs.getString("depends_on_task_name"));
        d.setProjectName(rs.getString("project_name"));
        d.setProjectId(rs.getInt("project_id"));
        return d;
    }
}
