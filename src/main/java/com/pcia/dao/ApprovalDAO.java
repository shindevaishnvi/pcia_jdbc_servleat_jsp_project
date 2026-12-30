package com.pcia.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.pcia.model.Approval;
import com.pcia.util.DBConnection;

public class ApprovalDAO {

    public boolean recordDecision(int changeId, int approverId, int companyId,
                                  String decision, String comments) {
        String insertSql = "INSERT INTO approvals (change_id, approver_id, decision, comments, approved_at) "
                         + "VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)";
        String updateCrSql = "UPDATE change_requests cr JOIN projects p ON cr.project_id = p.project_id "
                           + "SET cr.status = ? WHERE cr.change_id = ? AND p.company_id = ?";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return false;
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(updateCrSql)) {
                ps.setString(1, decision);
                ps.setInt(2, changeId);
                ps.setInt(3, companyId);
                if (ps.executeUpdate() == 0) {
                    con.rollback();
                    return false;
                }
            }
            try (PreparedStatement ins = con.prepareStatement(insertSql)) {
                ins.setInt(1, changeId);
                ins.setInt(2, approverId);
                ins.setString(3, decision);
                ins.setString(4, comments);
                ins.executeUpdate();
            }
            con.commit();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Approval> findHistoryByCompany(int companyId) {
        List<Approval> list = new ArrayList<>();
        String sql = "SELECT a.*, cr.title AS change_title, p.project_name, u.full_name AS approver_name "
                   + "FROM approvals a "
                   + "JOIN change_requests cr ON a.change_id = cr.change_id "
                   + "JOIN projects p ON cr.project_id = p.project_id "
                   + "LEFT JOIN users u ON a.approver_id = u.user_id "
                   + "WHERE p.company_id = ? ORDER BY a.approved_at DESC";
        try (Connection con = DBConnection.getConnection()) {
            if (con == null) return list;
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, companyId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Approval a = new Approval();
                        a.setApprovalId(rs.getInt("approval_id"));
                        a.setChangeId(rs.getInt("change_id"));
                        a.setApproverId(rs.getInt("approver_id"));
                        a.setDecision(rs.getString("decision"));
                        a.setComments(rs.getString("comments"));
                        a.setApprovedAt(rs.getTimestamp("approved_at"));
                        a.setChangeTitle(rs.getString("change_title"));
                        a.setProjectName(rs.getString("project_name"));
                        a.setApproverName(rs.getString("approver_name"));
                        list.add(a);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
