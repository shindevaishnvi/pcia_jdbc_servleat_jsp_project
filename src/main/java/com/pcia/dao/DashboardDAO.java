package com.pcia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import com.pcia.util.DBConnection;

public class DashboardDAO {

    public Map<String, Integer> getCompanyStats(int companyId) {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("totalProjects", 0);
        stats.put("activeProjects", 0);
        stats.put("totalTasks", 0);
        stats.put("pendingTasks", 0);
        stats.put("completedTasks", 0);
        stats.put("pendingChanges", 0);
        stats.put("highRisks", 0);

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return stats;

            stats.put("totalProjects", count(con,
                    "SELECT COUNT(*) FROM projects WHERE company_id = ?", companyId));
            stats.put("activeProjects", count(con,
                    "SELECT COUNT(*) FROM projects WHERE company_id = ? AND status = 'ACTIVE'", companyId));
            stats.put("totalTasks", count(con,
                    "SELECT COUNT(*) FROM tasks t JOIN projects p ON t.project_id = p.project_id WHERE p.company_id = ?", companyId));
            stats.put("pendingTasks", count(con,
                    "SELECT COUNT(*) FROM tasks t JOIN projects p ON t.project_id = p.project_id WHERE p.company_id = ? AND t.status IN ('TODO','IN_PROGRESS','PENDING','BLOCKED')", companyId));
            stats.put("completedTasks", count(con,
                    "SELECT COUNT(*) FROM tasks t JOIN projects p ON t.project_id = p.project_id WHERE p.company_id = ? AND t.status = 'COMPLETED'", companyId));
            stats.put("pendingChanges", count(con,
                    "SELECT COUNT(*) FROM change_requests cr JOIN projects p ON cr.project_id = p.project_id WHERE p.company_id = ? AND cr.status IN ('PENDING','UNDER_REVIEW')", companyId));
            stats.put("highRisks", count(con,
                    "SELECT COUNT(*) FROM risks r JOIN projects p ON r.project_id = p.project_id WHERE p.company_id = ? AND r.risk_level IN ('HIGH','CRITICAL')", companyId));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return stats;
    }

    private int count(Connection con, String sql, int param) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
