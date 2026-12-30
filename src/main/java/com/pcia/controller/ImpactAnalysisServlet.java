package com.pcia.controller;

import java.io.IOException;
import java.util.List;

import com.pcia.dao.ChangeRequestDAO;
import com.pcia.dao.ImpactAnalysisDAO;
import com.pcia.model.ImpactAnalysis;
import com.pcia.model.User;
import com.pcia.service.ImpactAnalysisService;
import com.pcia.util.AuditLogger;
import com.pcia.util.CSRFUtil;
import com.pcia.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/impact-analysis")
public class ImpactAnalysisServlet extends HttpServlet {

    private final ImpactAnalysisDAO impactDAO = new ImpactAnalysisDAO();
    private final ImpactAnalysisService impactService = new ImpactAnalysisService();
    private final ChangeRequestDAO changeRequestDAO = new ChangeRequestDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        int companyId = currentUser.getCompanyId();

        List<ImpactAnalysis> analyses = impactDAO.findByCompany(companyId);
        request.setAttribute("analyses", analyses);
        request.setAttribute("changeRequests", changeRequestDAO.findByCompany(companyId));
        request.setAttribute("recommendations", impactDAO.findRecommendationsByCompany(companyId));

        int selectedId = ValidationUtil.parseInt(request.getParameter("analysisId"),
                analyses.isEmpty() ? -1 : analyses.get(0).getAnalysisId());
        if (selectedId > 0) {
            request.setAttribute("selectedAnalysisId", selectedId);
            request.setAttribute("affectedTasks", impactDAO.findAffectedTasks(selectedId, companyId));
        }

        request.getRequestDispatcher("/impact-analysis.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!CSRFUtil.isValid(request)) {
            response.sendRedirect(request.getContextPath() + "/impact-analysis?error=csrf");
            return;
        }
        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        int companyId = currentUser.getCompanyId();

        int changeId = ValidationUtil.parseInt(request.getParameter("changeId"), -1);
        int analysisId = impactService.runAnalysis(changeId, companyId, currentUser.getUserId());
        if (analysisId > 0) {
            AuditLogger.log(currentUser.getUserId(), "IMPACT_ANALYSIS_RUN", "IMPACT_ANALYSIS",
                    analysisId, "Analyzed change request #" + changeId);
            response.sendRedirect(request.getContextPath()
                    + "/impact-analysis?analysisId=" + analysisId + "&success=analyzed");
        } else {
            response.sendRedirect(request.getContextPath() + "/impact-analysis?error=failed");
        }
    }
}
