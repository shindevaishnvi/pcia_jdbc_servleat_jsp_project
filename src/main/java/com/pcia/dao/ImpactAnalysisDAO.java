package com.pcia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.pcia.model.AffectedTask;
import com.pcia.model.ImpactAnalysis;
import com.pcia.model.Recommendation;
import com.pcia.util.DBConnection;

public class ImpactAnalysisDAO {

    public List<ImpactAnalysis> findByCompany(int companyId) {
        List<ImpactAnalysis> list = new ArrayList<>();
        String sql = "SELECT ia.*, cr.title AS change_title, p.project_name, p.project_id, "
                   + "u.full_name AS analyzed_by_name "
                   + "FROM impact_analyses ia "
                   + "JOIN change_requests cr ON ia.change_id = cr.change_id "
                   + "JOIN projects p ON cr.project_id = p.project_id "
                   + "LEFT JOIN users u ON ia.analyzed_by = u.user_id "
                   + "WHERE p.company_id = ? ORDER BY ia.analysis_date DESC";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return list;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, companyId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        ImpactAnalysis ia = new ImpactAnalysis();
                        ia.setAnalysisId(rs.getInt("analysis_id"));
                        ia.setChangeId(rs.getInt("change_id"));
                        ia.setAnalyzedBy(rs.getInt("analyzed_by"));
                        ia.setTotalAffectedTasks(rs.getInt("total_affected_tasks"));
                        ia.setEstimatedDelayDays(rs.getInt("estimated_delay_days"));
                        ia.setEstimatedCost(rs.getBigDecimal("estimated_cost"));
                        ia.setRiskLevel(rs.getString("risk_level"));
                        ia.setAnalysisDate(rs.getTimestamp("analysis_date"));
                        ia.setChangeTitle(rs.getString("change_title"));
                        ia.setProjectName(rs.getString("project_name"));
                        ia.setProjectId(rs.getInt("project_id"));
                        ia.setAnalyzedByName(rs.getString("analyzed_by_name"));
                        list.add(ia);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<AffectedTask> findAffectedTasks(int analysisId, int companyId) {
        List<AffectedTask> list = new ArrayList<>();
        String sql = "SELECT at.*, t.task_name, t.status, u.full_name AS developer_name "
                   + "FROM affected_tasks at "
                   + "JOIN impact_analyses ia ON at.analysis_id = ia.analysis_id "
                   + "JOIN change_requests cr ON ia.change_id = cr.change_id "
                   + "JOIN projects p ON cr.project_id = p.project_id "
                   + "JOIN tasks t ON at.task_id = t.task_id "
                   + "LEFT JOIN users u ON t.assigned_user_id = u.user_id "
                   + "WHERE at.analysis_id = ? AND p.company_id = ? ORDER BY at.id ASC";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return list;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, analysisId);
                ps.setInt(2, companyId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        AffectedTask at = new AffectedTask();
                        at.setId(rs.getInt("id"));
                        at.setAnalysisId(rs.getInt("analysis_id"));
                        at.setTaskId(rs.getInt("task_id"));
                        at.setImpactType(rs.getString("impact_type"));
                        at.setAdditionalHours(rs.getBigDecimal("additional_hours"));
                        at.setTaskName(rs.getString("task_name"));
                        at.setStatus(rs.getString("status"));
                        at.setDeveloperName(rs.getString("developer_name"));
                        list.add(at);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Recommendation> findRecommendationsByCompany(int companyId) {
        List<Recommendation> list = new ArrayList<>();
        String sql = "SELECT r.* FROM recommendations r "
                   + "JOIN impact_analyses ia ON r.analysis_id = ia.analysis_id "
                   + "JOIN change_requests cr ON ia.change_id = cr.change_id "
                   + "JOIN projects p ON cr.project_id = p.project_id "
                   + "WHERE p.company_id = ? ORDER BY r.created_at DESC";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return list;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, companyId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Recommendation rec = new Recommendation();
                        rec.setRecommendationId(rs.getInt("recommendation_id"));
                        rec.setAnalysisId(rs.getInt("analysis_id"));
                        rec.setRecommendationText(rs.getString("recommendation_text"));
                        rec.setRecommendationType(rs.getString("recommendation_type"));
                        rec.setConfidenceScore(rs.getBigDecimal("confidence_score"));
                        rec.setCreatedAt(rs.getTimestamp("created_at"));
                        list.add(rec);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
