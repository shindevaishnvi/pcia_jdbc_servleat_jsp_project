package com.pcia.controller;

import java.io.IOException;
import java.sql.Date;

import com.pcia.dao.MilestoneDAO;
import com.pcia.dao.ProjectDAO;
import com.pcia.model.Milestone;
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

@WebServlet("/milestones")
public class MilestoneServlet extends HttpServlet {

    private final MilestoneDAO milestoneDAO = new MilestoneDAO();
    private final ProjectDAO projectDAO = new ProjectDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        int companyId = currentUser.getCompanyId();
        request.setAttribute("projects", projectDAO.findByCompany(companyId));
        request.setAttribute("milestones", milestoneDAO.findByCompany(companyId));
        request.getRequestDispatcher("/milestones.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!CSRFUtil.isValid(request)) {
            response.sendRedirect(request.getContextPath() + "/milestones?error=csrf");
            return;
        }
        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        int companyId = currentUser.getCompanyId();
        String action = ValidationUtil.trim(request.getParameter("action"));

        if ("updateStatus".equals(action)) {
            int milestoneId = ValidationUtil.parseInt(request.getParameter("milestoneId"), -1);
            String status = ValidationUtil.trim(request.getParameter("status"));
            milestoneDAO.updateStatus(milestoneId, companyId, status.isEmpty() ? "PENDING" : status);
            AuditLogger.log(currentUser.getUserId(), "MILESTONE_UPDATED", "MILESTONE", milestoneId, "Status -> " + status);
            response.sendRedirect(request.getContextPath() + "/milestones?success=updated");
            return;
        }

        int projectId = ValidationUtil.parseInt(request.getParameter("projectId"), -1);
        String name = ValidationUtil.trim(request.getParameter("milestoneName"));
        Date targetDate = ValidationUtil.parseDateOrNull(request.getParameter("targetDate"));
        if (projectDAO.findByIdAndCompany(projectId, companyId) == null || ValidationUtil.isBlank(name)) {
            response.sendRedirect(request.getContextPath() + "/milestones?error=invalid");
            return;
        }

        Milestone m = new Milestone();
        m.setProjectId(projectId);
        m.setMilestoneName(name);
        m.setDescription(ValidationUtil.trim(request.getParameter("description")));
        m.setTargetDate(targetDate);
        m.setStatus("PENDING");

        if (milestoneDAO.create(m)) {
            AuditLogger.log(currentUser.getUserId(), "MILESTONE_CREATED", "MILESTONE", projectId, "Created " + name);
            response.sendRedirect(request.getContextPath() + "/milestones?success=created");
        } else {
            response.sendRedirect(request.getContextPath() + "/milestones?error=create");
        }
    }
}
