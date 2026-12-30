package com.pcia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.pcia.model.Milestone;
import com.pcia.util.DBConnection;

public class MilestoneDAO {

    public boolean create(Milestone m) {
        String sql = "INSERT INTO milestones (project_id, milestone_name, description, target_date, status) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, m.getProjectId());
                ps.setString(2, m.getMilestoneName());
                ps.setString(3, m.getDescription());
                if (m.getTargetDate() != null) ps.setDate(4, m.getTargetDate()); else ps.setNull(4, Types.DATE);
                ps.setString(5, m.getStatus() != null ? m.getStatus() : "PENDING");
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Milestone> findByCompany(int companyId) {
        List<Milestone> list = new ArrayList<>();
        String sql = "SELECT m.*, p.project_name FROM milestones m "
                   + "JOIN projects p ON m.project_id = p.project_id "
                   + "WHERE p.company_id = ? ORDER BY m.target_date ASC, m.milestone_id DESC";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return list;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, companyId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) list.add(mapMilestone(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Milestone> findByProjectAndCompany(int projectId, int companyId) {
        List<Milestone> list = new ArrayList<>();
        String sql = "SELECT m.*, p.project_name FROM milestones m "
                   + "JOIN projects p ON m.project_id = p.project_id "
                   + "WHERE p.company_id = ? AND m.project_id = ? ORDER BY m.target_date ASC";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return list;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, companyId);
                ps.setInt(2, projectId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) list.add(mapMilestone(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateStatus(int milestoneId, int companyId, String status) {
        String sql = "UPDATE milestones m JOIN projects p ON m.project_id = p.project_id "
                   + "SET m.status = ? WHERE m.milestone_id = ? AND p.company_id = ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, status);
                ps.setInt(2, milestoneId);
                ps.setInt(3, companyId);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Milestone mapMilestone(ResultSet rs) throws SQLException {
        Milestone m = new Milestone();
        m.setMilestoneId(rs.getInt("milestone_id"));
        m.setProjectId(rs.getInt("project_id"));
        m.setMilestoneName(rs.getString("milestone_name"));
        m.setDescription(rs.getString("description"));
        m.setTargetDate(rs.getDate("target_date"));
        m.setStatus(rs.getString("status"));
        m.setProjectName(rs.getString("project_name"));
        return m;
    }
}
