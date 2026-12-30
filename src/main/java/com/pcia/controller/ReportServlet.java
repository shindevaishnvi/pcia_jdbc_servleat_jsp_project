package com.pcia.controller;

import java.io.IOException;

import com.pcia.dao.ChangeRequestDAO;
import com.pcia.dao.DashboardDAO;
import com.pcia.dao.ImpactAnalysisDAO;
import com.pcia.dao.MilestoneDAO;
import com.pcia.dao.ProjectDAO;
import com.pcia.dao.RiskDAO;
import com.pcia.dao.ScenarioDAO;
import com.pcia.dao.TaskDAO;
import com.pcia.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/reports")
public class ReportServlet extends HttpServlet {

    private final DashboardDAO dashboardDAO = new DashboardDAO();
    private final ProjectDAO projectDAO = new ProjectDAO();
    private final TaskDAO taskDAO = new TaskDAO();
    private final MilestoneDAO milestoneDAO = new MilestoneDAO();
    private final ChangeRequestDAO changeRequestDAO = new ChangeRequestDAO();
    private final ImpactAnalysisDAO impactDAO = new ImpactAnalysisDAO();
    private final RiskDAO riskDAO = new RiskDAO();
    private final ScenarioDAO scenarioDAO = new ScenarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        int companyId = currentUser.getCompanyId();

        request.setAttribute("stats", dashboardDAO.getCompanyStats(companyId));
        request.setAttribute("projects", projectDAO.findByCompany(companyId));
        request.setAttribute("tasks", taskDAO.findByCompany(companyId));
        request.setAttribute("milestones", milestoneDAO.findByCompany(companyId));
        request.setAttribute("changeRequests", changeRequestDAO.findByCompany(companyId));
        request.setAttribute("analyses", impactDAO.findByCompany(companyId));
        request.setAttribute("risks", riskDAO.findByCompany(companyId));
        request.setAttribute("simulations", scenarioDAO.findResultsByCompany(companyId));
        request.getRequestDispatcher("/reports.jsp").forward(request, response);
    }
}
