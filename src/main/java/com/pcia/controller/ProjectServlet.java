package com.pcia.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;

import com.pcia.dao.MilestoneDAO;
import com.pcia.dao.ProjectDAO;
import com.pcia.dao.TaskDAO;
import com.pcia.dao.UserDAO;
import com.pcia.model.Project;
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

@WebServlet("/projects")
public class ProjectServlet extends HttpServlet {

    private final ProjectDAO projectDAO = new ProjectDAO();
    private final TaskDAO taskDAO = new TaskDAO();
    private final MilestoneDAO milestoneDAO = new MilestoneDAO();
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        int companyId = currentUser.getCompanyId();

        String action = ValidationUtil.trim(request.getParameter("action"));
        if ("view".equals(action)) {
            int projectId = ValidationUtil.parseInt(request.getParameter("id"), -1);
            Project project = projectDAO.findByIdAndCompany(projectId, companyId);
            if (project == null) {
                response.sendRedirect(request.getContextPath() + "/projects?error=notfound");
                return;
            }
            request.setAttribute("project", project);
            request.setAttribute("tasks", taskDAO.findByProjectAndCompany(projectId, companyId));
            request.setAttribute("milestones", milestoneDAO.findByProjectAndCompany(projectId, companyId));
            request.setAttribute("members", projectDAO.findMembers(projectId, companyId));
            request.setAttribute("companyUsers", userDAO.findByCompany(companyId));
            request.getRequestDispatcher("/project-details.jsp").forward(request, response);
            return;
        }

        request.setAttribute("projects", projectDAO.findByCompany(companyId));
        request.getRequestDispatcher("/projects.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        if (!CSRFUtil.isValid(request)) {
            response.sendRedirect(request.getContextPath() + "/projects?error=csrf");
            return;
        }

        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        int companyId = currentUser.getCompanyId();
        String action = ValidationUtil.trim(request.getParameter("action"));

        if ("assignMember".equals(action)) {
            int projectId = ValidationUtil.parseInt(request.getParameter("projectId"), -1);
            int userId = ValidationUtil.parseInt(request.getParameter("userId"), -1);
            String role = ValidationUtil.trim(request.getParameter("assignedRole"));
            if (projectDAO.findByIdAndCompany(projectId, companyId) != null && userId > 0) {
                projectDAO.assignMember(projectId, userId, role.isEmpty() ? "Developer" : role);
                AuditLogger.log(currentUser.getUserId(), "MEMBER_ASSIGNED", "PROJECT", projectId,
                        "Assigned user " + userId);
                response.sendRedirect(request.getContextPath() + "/projects?action=view&id=" + projectId + "&success=member");
                return;
            }
            response.sendRedirect(request.getContextPath() + "/projects?error=invalid");
            return;
        }

        if ("update".equals(action)) {
            int projectId = ValidationUtil.parseInt(request.getParameter("projectId"), -1);
            Project p = projectDAO.findByIdAndCompany(projectId, companyId);
            if (p == null) {
                response.sendRedirect(request.getContextPath() + "/projects?error=notfound");
                return;
            }
            String name = ValidationUtil.trim(request.getParameter("projectName"));
            String status = ValidationUtil.trim(request.getParameter("status"));
            Date startDate = ValidationUtil.parseDateOrNull(request.getParameter("startDate"));
            Date endDate = ValidationUtil.parseDateOrNull(request.getParameter("endDate"));
            BigDecimal budget = ValidationUtil.parseBigDecimal(request.getParameter("budget"), p.getBudget());

            if (startDate != null && endDate != null && endDate.before(startDate)) {
                response.sendRedirect(request.getContextPath() + "/projects?action=view&id=" + projectId + "&error=dates");
                return;
            }
            if (budget != null && budget.compareTo(BigDecimal.ZERO) < 0) {
                response.sendRedirect(request.getContextPath() + "/projects?action=view&id=" + projectId + "&error=budget");
                return;
            }

            p.setProjectName(name.isEmpty() ? p.getProjectName() : name);
            p.setDescription(ValidationUtil.trim(request.getParameter("description")));
            p.setStartDate(startDate != null ? startDate : p.getStartDate());
            p.setEndDate(endDate != null ? endDate : p.getEndDate());
            p.setBudget(budget);
            p.setStatus(status.isEmpty() ? p.getStatus() : status);
            projectDAO.update(p);
            AuditLogger.log(currentUser.getUserId(), "PROJECT_UPDATED", "PROJECT", projectId,
                    "Updated project " + p.getProjectName());
            response.sendRedirect(request.getContextPath() + "/projects?action=view&id=" + projectId + "&success=updated");
            return;
        }

        // Create new project
        if (!ValidationUtil.hasRole(currentUser.getRole(), "SUPER_ADMIN", "COMPANY_ADMIN", "PROJECT_MANAGER")) {
            response.sendRedirect(request.getContextPath() + "/projects?error=forbidden");
            return;
        }

        String projectName = ValidationUtil.trim(request.getParameter("projectName"));
        String description = ValidationUtil.trim(request.getParameter("description"));
        Date startDate = ValidationUtil.parseDateOrNull(request.getParameter("startDate"));
        Date endDate = ValidationUtil.parseDateOrNull(request.getParameter("endDate"));
        BigDecimal budget = ValidationUtil.parseBigDecimal(request.getParameter("budget"), BigDecimal.ZERO);
        String status = ValidationUtil.trim(request.getParameter("status"));

        if (ValidationUtil.isBlank(projectName)) {
            request.setAttribute("errorMessage", "Project name is required.");
            request.getRequestDispatcher("/create-project.jsp").forward(request, response);
            return;
        }
        if (startDate != null && endDate != null && endDate.before(startDate)) {
            request.setAttribute("errorMessage", "End date cannot be before start date.");
            request.getRequestDispatcher("/create-project.jsp").forward(request, response);
            return;
        }
        if (budget.compareTo(BigDecimal.ZERO) < 0) {
            request.setAttribute("errorMessage", "Budget cannot be negative.");
            request.getRequestDispatcher("/create-project.jsp").forward(request, response);
            return;
        }

        Project p = new Project();
        p.setCompanyId(companyId); // ALWAYS from session
        p.setProjectName(projectName);
        p.setDescription(description);
        p.setStartDate(startDate);
        p.setEndDate(endDate);
        p.setBudget(budget);
        p.setStatus(status.isEmpty() ? "PLANNING" : status);

        int id = projectDAO.create(p);
        if (id > 0) {
            projectDAO.assignMember(id, currentUser.getUserId(), currentUser.getRole());
            AuditLogger.log(currentUser.getUserId(), "PROJECT_CREATED", "PROJECT", id,
                    "Created project " + projectName);
            response.sendRedirect(request.getContextPath() + "/projects?success=created");
        } else {
            request.setAttribute("errorMessage", "Failed to create project.");
            request.getRequestDispatcher("/create-project.jsp").forward(request, response);
        }
    }
}
