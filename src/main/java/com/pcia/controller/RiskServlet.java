package com.pcia.controller;

import java.io.IOException;

import com.pcia.dao.ProjectDAO;
import com.pcia.dao.RiskDAO;
import com.pcia.model.Risk;
import com.pcia.model.User;
import com.pcia.util.AuditLogger;
import com.pcia.util.CSRFUtil;
import com.pcia.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/risks")
public class RiskServlet extends HttpServlet {

    private final RiskDAO riskDAO = new RiskDAO();
    private final ProjectDAO projectDAO = new ProjectDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        int companyId = currentUser.getCompanyId();

        request.setAttribute("risks", riskDAO.findByCompany(companyId));
        request.setAttribute("projects", projectDAO.findByCompany(companyId));
        request.getRequestDispatcher("/risk-analysis.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!CSRFUtil.isValid(request)) {
            response.sendRedirect(request.getContextPath() + "/risks?error=csrf");
            return;
        }
        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        int companyId = currentUser.getCompanyId();

        int projectId = ValidationUtil.parseInt(request.getParameter("projectId"), -1);
        String title = ValidationUtil.trim(request.getParameter("riskTitle"));
        int probability = Math.min(5, Math.max(1, ValidationUtil.parseInt(request.getParameter("probability"), 3)));
        int impactScore = Math.min(5, Math.max(1, ValidationUtil.parseInt(request.getParameter("impactScore"), 3)));
        int riskScore = probability * impactScore;

        if (projectDAO.findByIdAndCompany(projectId, companyId) == null || ValidationUtil.isBlank(title)) {
            response.sendRedirect(request.getContextPath() + "/risks?error=invalid");
            return;
        }

        Risk r = new Risk();
        r.setProjectId(projectId);
        r.setRiskTitle(title);
        r.setDescription(ValidationUtil.trim(request.getParameter("description")));
        r.setProbability(probability);
        r.setImpactScore(impactScore);
        r.setRiskScore(riskScore);
        r.setRiskLevel(RiskDAO.classifyRiskLevel(riskScore));
        r.setMitigationPlan(ValidationUtil.trim(request.getParameter("mitigationPlan")));

        if (riskDAO.create(r)) {
            AuditLogger.log(currentUser.getUserId(), "RISK_CREATED", "RISK", projectId, title);
            response.sendRedirect(request.getContextPath() + "/risks?success=created");
        } else {
            response.sendRedirect(request.getContextPath() + "/risks?error=create");
        }
    }
}
