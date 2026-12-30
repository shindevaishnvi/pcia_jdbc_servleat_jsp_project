package com.pcia.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.pcia.algorithm.DependencyGraph;
import com.pcia.dao.ChangeRequestDAO;
import com.pcia.dao.DependencyDAO;
import com.pcia.dao.RiskDAO;
import com.pcia.dao.TaskDAO;
import com.pcia.model.ChangeRequest;
import com.pcia.model.Task;
import com.pcia.model.TaskDependency;
import com.pcia.util.DBConnection;

/**
 * Core PCIA Impact Analysis Engine.
 * Runs BFS over the project's task dependency DAG to find directly and indirectly affected tasks,
 * computes additional hours, delay days, estimated cost, risk score/level, and explainable recommendations.
 */
public class ImpactAnalysisService {

    private static final BigDecimal DEFAULT_HOURLY_RATE = new BigDecimal("750.00"); // INR/hr estimate
    private static final BigDecimal HOURS_PER_DAY = new BigDecimal("8.00");

    private final ChangeRequestDAO changeRequestDAO = new ChangeRequestDAO();
    private final TaskDAO taskDAO = new TaskDAO();
    private final DependencyDAO dependencyDAO = new DependencyDAO();

    public int runAnalysis(int changeId, int companyId, int analyzedByUserId) {
        ChangeRequest cr = changeRequestDAO.findByIdAndCompany(changeId, companyId);
        if (cr == null) {
            return -1;
        }

        List<Integer> rootTaskIds = changeRequestDAO.findLinkedTaskIds(changeId);
        List<Task> projectTasks = taskDAO.findByProjectAndCompany(cr.getProjectId(), companyId);
        List<TaskDependency> deps = dependencyDAO.findByProjectAndCompany(cr.getProjectId(), companyId);

        if (rootTaskIds.isEmpty() && !projectTasks.isEmpty()) {
            rootTaskIds.add(projectTasks.get(0).getTaskId());
        }

        DependencyGraph graph = new DependencyGraph(deps);
        Map<Integer, Integer> affectedDepths = graph.findAffectedDownstreamBFS(rootTaskIds);

        BigDecimal totalExtraHours = BigDecimal.ZERO;
        for (Map.Entry<Integer, Integer> entry : affectedDepths.entrySet()) {
            int depth = entry.getValue();
            // Direct tasks incur 8h base impact; each downstream hop tapers (4h -> 2h)
            BigDecimal hopHours = (depth == 0) ? new BigDecimal("8.00")
                    : (depth == 1) ? new BigDecimal("4.00") : new BigDecimal("2.00");
            totalExtraHours = totalExtraHours.add(hopHours);
        }

        int totalAffected = affectedDepths.size();
        int delayDays = totalExtraHours.divide(HOURS_PER_DAY, 0, RoundingMode.CEILING).intValue();
        BigDecimal estCost = totalExtraHours.multiply(DEFAULT_HOURLY_RATE).setScale(2, RoundingMode.HALF_UP);

        int probability = Math.min(5, Math.max(1, 1 + (totalAffected / 2)));
        int impactScore = Math.min(5, Math.max(1, 1 + delayDays));
        int riskScore = probability * impactScore;
        String riskLevel = RiskDAO.classifyRiskLevel(riskScore);

        String recText = String.format(
                "BFS found %d affected task(s) (depth up to %d). Estimated delay: %d day(s), cost: Rs. %s, risk: %s (%d/25). "
                + "Recommend reviewing downstream dependencies and prioritizing critical tasks before approval.",
                totalAffected,
                affectedDepths.values().stream().mapToInt(Integer::intValue).max().orElse(0),
                delayDays, estCost.toPlainString(), riskLevel, riskScore);

        String iaSql = "INSERT INTO impact_analyses (change_id, analyzed_by, total_affected_tasks, "
                     + "estimated_delay_days, estimated_cost, risk_level) VALUES (?, ?, ?, ?, ?, ?)";
        String atSql = "INSERT INTO affected_tasks (analysis_id, task_id, impact_type, additional_hours) "
                     + "VALUES (?, ?, ?, ?)";
        String recSql = "INSERT INTO recommendations (analysis_id, recommendation_text, recommendation_type, confidence_score) "
                      + "VALUES (?, ?, 'MITIGATION', ?)";
        String riskSql = "INSERT INTO risks (project_id, analysis_id, risk_title, description, "
                       + "probability, impact_score, risk_score, risk_level, mitigation_plan) "
                       + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return -1;
            con.setAutoCommit(false);

            int analysisId = -1;
            try (PreparedStatement ps = con.prepareStatement(iaSql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, changeId);
                ps.setInt(2, analyzedByUserId);
                ps.setInt(3, totalAffected);
                ps.setInt(4, delayDays);
                ps.setBigDecimal(5, estCost);
                ps.setString(6, riskLevel);
                if (ps.executeUpdate() > 0) {
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next()) analysisId = rs.getInt(1);
                    }
                }
            }
            if (analysisId <= 0) {
                con.rollback();
                return -1;
            }

            try (PreparedStatement aps = con.prepareStatement(atSql)) {
                for (Map.Entry<Integer, Integer> entry : affectedDepths.entrySet()) {
                    int depth = entry.getValue();
                    BigDecimal hopHours = (depth == 0) ? new BigDecimal("8.00")
                            : (depth == 1) ? new BigDecimal("4.00") : new BigDecimal("2.00");
                    aps.setInt(1, analysisId);
                    aps.setInt(2, entry.getKey());
                    aps.setString(3, depth == 0 ? "DIRECT" : "INDIRECT");
                    aps.setBigDecimal(4, hopHours);
                    aps.addBatch();
                }
                aps.executeBatch();
            }

            try (PreparedStatement rps = con.prepareStatement(recSql)) {
                rps.setInt(1, analysisId);
                rps.setString(2, recText);
                rps.setBigDecimal(3, new BigDecimal("85.00"));
                rps.executeUpdate();
            }

            try (PreparedStatement rkps = con.prepareStatement(riskSql)) {
                rkps.setInt(1, cr.getProjectId());
                rkps.setInt(2, analysisId);
                rkps.setString(3, "Schedule Impact: " + cr.getTitle());
                rkps.setString(4, "Auto-generated from Impact Analysis #" + analysisId);
                rkps.setInt(5, probability);
                rkps.setInt(6, impactScore);
                rkps.setInt(7, riskScore);
                rkps.setString(8, riskLevel);
                rkps.setString(9, "Allocate buffer capacity or phase rollout to contain " + delayDays + "-day slip.");
                rkps.executeUpdate();
            }

            con.commit();
            return analysisId;
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }
}
