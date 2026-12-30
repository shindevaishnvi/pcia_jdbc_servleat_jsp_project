package com.pcia.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;

import com.pcia.dao.ProjectDAO;
import com.pcia.dao.ScenarioDAO;
import com.pcia.dao.TaskDAO;
import com.pcia.model.Task;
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

@WebServlet("/simulator")
public class SimulatorServlet extends HttpServlet {

    private static final BigDecimal DEFAULT_RATE = new BigDecimal("750.00");
    private final ScenarioDAO scenarioDAO = new ScenarioDAO();
    private final ProjectDAO projectDAO = new ProjectDAO();
    private final TaskDAO taskDAO = new TaskDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        int companyId = currentUser.getCompanyId();

        request.setAttribute("projects", projectDAO.findByCompany(companyId));
        request.setAttribute("tasks", taskDAO.findByCompany(companyId));
        request.setAttribute("simulations", scenarioDAO.findResultsByCompany(companyId));
        request.getRequestDispatcher("/simulator.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!CSRFUtil.isValid(request)) {
            response.sendRedirect(request.getContextPath() + "/simulator?error=csrf");
            return;
        }
        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        int companyId = currentUser.getCompanyId();

        int projectId = ValidationUtil.parseInt(request.getParameter("projectId"), -1);
        int taskId = ValidationUtil.parseInt(request.getParameter("taskId"), -1);
        String name = ValidationUtil.trim(request.getParameter("scenarioName"));
        BigDecimal proposedHours = ValidationUtil.parseBigDecimal(request.getParameter("proposedHours"), new BigDecimal("8.00"));
        Date proposedDueDate = ValidationUtil.parseDateOrNull(request.getParameter("proposedDueDate"));

        if (projectDAO.findByIdAndCompany(projectId, companyId) == null || ValidationUtil.isBlank(name)) {
            response.sendRedirect(request.getContextPath() + "/simulator?error=invalid");
            return;
        }

        BigDecimal baseHours = BigDecimal.ZERO;
        if (taskId > 0) {
            Task t = taskDAO.findByIdAndCompany(taskId, companyId);
            if (t != null && t.getEstimatedHours() != null) {
                baseHours = t.getEstimatedHours();
            }
        }
        BigDecimal deltaHours = proposedHours.subtract(baseHours).max(BigDecimal.ZERO);
        int delayDays = deltaHours.divide(new BigDecimal("8.00"), 0, RoundingMode.CEILING).intValue();
        BigDecimal predictedCost = deltaHours.multiply(DEFAULT_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal riskScore = BigDecimal.valueOf(Math.min(25, Math.max(1, 4 + delayDays * 3)));

        String summary = String.format(
                "Simulated +%s hr delta (+%d day delay, Rs. %s cost impact, risk score %s/25). Original project data untouched.",
                deltaHours.toPlainString(), delayDays, predictedCost.toPlainString(), riskScore.toPlainString());

        int scenarioId = scenarioDAO.createScenarioWithResult(
                projectId, currentUser.getUserId(), name,
                ValidationUtil.trim(request.getParameter("description")),
                taskId, proposedHours, proposedDueDate, delayDays, predictedCost, riskScore, summary);

        if (scenarioId > 0) {
            AuditLogger.log(currentUser.getUserId(), "SCENARIO_SIMULATED", "SCENARIO", scenarioId, name);
            response.sendRedirect(request.getContextPath() + "/simulator?success=simulated");
        } else {
            response.sendRedirect(request.getContextPath() + "/simulator?error=failed");
        }
    }
}
