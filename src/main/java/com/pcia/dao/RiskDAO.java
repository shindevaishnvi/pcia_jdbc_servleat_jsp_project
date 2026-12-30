package com.pcia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.pcia.model.Risk;
import com.pcia.util.DBConnection;

public class RiskDAO {

    public boolean create(Risk r) {
        String sql = "INSERT INTO risks (project_id, analysis_id, risk_title, description, "
                   + "probability, impact_score, risk_score, risk_level, mitigation_plan) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return false;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, r.getProjectId());
                if (r.getAnalysisId() != null) ps.setInt(2, r.getAnalysisId()); else ps.setNull(2, Types.INTEGER);
                ps.setString(3, r.getRiskTitle());
                ps.setString(4, r.getDescription());
                ps.setInt(5, r.getProbability());
                ps.setInt(6, r.getImpactScore());
                ps.setInt(7, r.getRiskScore());
                ps.setString(8, r.getRiskLevel());
                ps.setString(9, r.getMitigationPlan());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Risk> findByCompany(int companyId) {
        List<Risk> list = new ArrayList<>();
        String sql = "SELECT r.*, p.project_name FROM risks r "
                   + "JOIN projects p ON r.project_id = p.project_id "
                   + "WHERE p.company_id = ? ORDER BY r.risk_score DESC, r.risk_id DESC";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return list;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, companyId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Risk r = new Risk();
                        r.setRiskId(rs.getInt("risk_id"));
                        r.setProjectId(rs.getInt("project_id"));
                        int aid = rs.getInt("analysis_id");
                        r.setAnalysisId(rs.wasNull() ? null : aid);
                        r.setRiskTitle(rs.getString("risk_title"));
                        r.setDescription(rs.getString("description"));
                        r.setProbability(rs.getInt("probability"));
                        r.setImpactScore(rs.getInt("impact_score"));
                        r.setRiskScore(rs.getInt("risk_score"));
                        r.setRiskLevel(rs.getString("risk_level"));
                        r.setMitigationPlan(rs.getString("mitigation_plan"));
                        r.setProjectName(rs.getString("project_name"));
                        list.add(r);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static String classifyRiskLevel(int score) {
        if (score >= 20) return "CRITICAL";
        if (score >= 12) return "HIGH";
        if (score >= 6) return "MEDIUM";
        return "LOW";
    }
}
