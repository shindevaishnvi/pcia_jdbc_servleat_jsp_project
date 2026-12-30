package com.pcia.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.pcia.model.SimulationResult;
import com.pcia.util.DBConnection;

public class ScenarioDAO {

    /**
     * Saves a what-if scenario without modifying original project or task data.
     */
    public int createScenarioWithResult(int projectId, int userId, String scenarioName, String description,
                                        int taskId, BigDecimal proposedHours, Date proposedDueDate,
                                        int predictedDelayDays, BigDecimal predictedCost,
                                        BigDecimal riskScore, String resultSummary) {
        String sSql = "INSERT INTO scenarios (project_id, created_by, scenario_name, description) VALUES (?, ?, ?, ?)";
        String cSql = "INSERT INTO scenario_changes (scenario_id, task_id, proposed_hours, proposed_due_date, proposed_status) "
                    + "VALUES (?, ?, ?, ?, 'SIMULATED')";
        String rSql = "INSERT INTO simulation_results (scenario_id, predicted_delay_days, predicted_cost, risk_score, result_summary) "
                    + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return -1;
            con.setAutoCommit(false);
            int scenarioId = -1;
            try (PreparedStatement ps = con.prepareStatement(sSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, projectId);
                ps.setInt(2, userId);
                ps.setString(3, scenarioName);
                ps.setString(4, description);
                if (ps.executeUpdate() > 0) {
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) scenarioId = rs.getInt(1);
                    }
                }
            }
            if (scenarioId <= 0) {
                con.rollback();
                return -1;
            }
            if (taskId > 0) {
                try (PreparedStatement cps = con.prepareStatement(cSql)) {
                    cps.setInt(1, scenarioId);
                    cps.setInt(2, taskId);
                    cps.setBigDecimal(3, proposedHours);
                    if (proposedDueDate != null) cps.setDate(4, proposedDueDate); else cps.setNull(4, Types.DATE);
                    cps.executeUpdate();
                }
            }
            try (PreparedStatement rps = con.prepareStatement(rSql)) {
                rps.setInt(1, scenarioId);
                rps.setInt(2, predictedDelayDays);
                rps.setBigDecimal(3, predictedCost);
                rps.setBigDecimal(4, riskScore);
                rps.setString(5, resultSummary);
                rps.executeUpdate();
            }
            con.commit();
            return scenarioId;
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }

    public List<SimulationResult> findResultsByCompany(int companyId) {
        List<SimulationResult> list = new ArrayList<>();
        String sql = "SELECT sr.*, s.scenario_name, s.project_id, p.project_name "
                   + "FROM simulation_results sr "
                   + "JOIN scenarios s ON sr.scenario_id = s.scenario_id "
                   + "JOIN projects p ON s.project_id = p.project_id "
                   + "WHERE p.company_id = ? "
                   + "ORDER BY sr.simulated_at DESC";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return list;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, companyId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        SimulationResult sr = new SimulationResult();
                        sr.setResultId(rs.getInt("result_id"));
                        sr.setScenarioId(rs.getInt("scenario_id"));
                        sr.setPredictedDelayDays(rs.getInt("predicted_delay_days"));
                        sr.setPredictedCost(rs.getBigDecimal("predicted_cost"));
                        sr.setRiskScore(rs.getBigDecimal("risk_score"));
                        sr.setResultSummary(rs.getString("result_summary"));
                        sr.setSimulatedAt(rs.getTimestamp("simulated_at"));
                        sr.setScenarioName(rs.getString("scenario_name"));
                        sr.setProjectId(rs.getInt("project_id"));
                        sr.setProjectName(rs.getString("project_name"));
                        list.add(sr);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
