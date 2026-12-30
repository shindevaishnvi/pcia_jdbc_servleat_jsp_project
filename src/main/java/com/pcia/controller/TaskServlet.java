package com.pcia.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;

import com.pcia.dao.NotificationDAO;
import com.pcia.dao.ProjectDAO;
import com.pcia.dao.TaskDAO;
import com.pcia.dao.UserDAO;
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

@WebServlet("/tasks")
public class TaskServlet extends HttpServlet {

    private final TaskDAO taskDAO = new TaskDAO();
    private final ProjectDAO projectDAO = new ProjectDAO();
    private final UserDAO userDAO = new UserDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        int companyId = currentUser.getCompanyId();

        int filterProjectId = ValidationUtil.parseInt(request.getParameter("projectId"), -1);
        request.setAttribute("projects", projectDAO.findByCompany(companyId));
        request.setAttribute("users", userDAO.findByCompany(companyId));
        if (filterProjectId > 0) {
            request.setAttribute("tasks", taskDAO.findByProjectAndCompany(filterProjectId, companyId));
            request.setAttribute("selectedProjectId", filterProjectId);
        } else {
            request.setAttribute("tasks", taskDAO.findByCompany(companyId));
        }
        request.getRequestDispatcher("/tasks.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        if (!CSRFUtil.isValid(request)) {
            response.sendRedirect(request.getContextPath() + "/tasks?error=csrf");
            return;
        }

        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        int companyId = currentUser.getCompanyId();
        String action = ValidationUtil.trim(request.getParameter("action"));

        if ("updateStatus".equals(action)) {
            int taskId = ValidationUtil.parseInt(request.getParameter("taskId"), -1);
            String status = ValidationUtil.trim(request.getParameter("status"));
            BigDecimal actualHours = ValidationUtil.parseBigDecimal(request.getParameter("actualHours"), BigDecimal.ZERO);
            if (actualHours.compareTo(BigDecimal.ZERO) < 0) {
                response.sendRedirect(request.getContextPath() + "/tasks?error=hours");
                return;
            }
            if (taskDAO.updateStatusAndHours(taskId, companyId, currentUser.getUserId(),
                    status.isEmpty() ? "TODO" : status, actualHours, "Updated from Tasks page")) {
                AuditLogger.log(currentUser.getUserId(), "TASK_UPDATED", "TASK", taskId, "Status -> " + status);
                response.sendRedirect(request.getContextPath() + "/tasks?success=updated");
            } else {
                response.sendRedirect(request.getContextPath() + "/tasks?error=update");
            }
            return;
        }

        if ("delete".equals(action)) {
            if (!ValidationUtil.hasRole(currentUser.getRole(), "SUPER_ADMIN", "COMPANY_ADMIN", "PROJECT_MANAGER")) {
                response.sendRedirect(request.getContextPath() + "/tasks?error=forbidden");
                return;
            }
            int taskId = ValidationUtil.parseInt(request.getParameter("taskId"), -1);
            if (taskDAO.deleteSafe(taskId, companyId)) {
                AuditLogger.log(currentUser.getUserId(), "TASK_DELETED", "TASK", taskId, "Deleted task");
                response.sendRedirect(request.getContextPath() + "/tasks?success=deleted");
            } else {
                response.sendRedirect(request.getContextPath() + "/tasks?error=delete");
            }
            return;
        }

        // Create task
        int projectId = ValidationUtil.parseInt(request.getParameter("projectId"), -1);
        if (projectDAO.findByIdAndCompany(projectId, companyId) == null) {
            response.sendRedirect(request.getContextPath() + "/tasks?error=project");
            return;
        }
        String taskName = ValidationUtil.trim(request.getParameter("taskName"));
        Date startDate = ValidationUtil.parseDateOrNull(request.getParameter("startDate"));
        Date dueDate = ValidationUtil.parseDateOrNull(request.getParameter("dueDate"));
        BigDecimal estHours = ValidationUtil.parseBigDecimal(request.getParameter("estimatedHours"), BigDecimal.ZERO);

        if (ValidationUtil.isBlank(taskName) || estHours.compareTo(BigDecimal.ZERO) < 0
                || (startDate != null && dueDate != null && dueDate.before(startDate))) {
            response.sendRedirect(request.getContextPath() + "/tasks?error=invalid");
            return;
        }

        Task t = new Task();
        t.setProjectId(projectId);
        t.setAssignedUserId(ValidationUtil.parseIntegerOrNull(request.getParameter("assignedUserId")));
        t.setTaskName(taskName);
        t.setDescription(ValidationUtil.trim(request.getParameter("description")));
        t.setStartDate(startDate);
        t.setDueDate(dueDate);
        t.setEstimatedHours(estHours);
        t.setActualHours(BigDecimal.ZERO);
        String priority = ValidationUtil.trim(request.getParameter("priority"));
        t.setPriority(priority.isEmpty() ? "MEDIUM" : priority);
        t.setStatus("TODO");

        int id = taskDAO.create(t);
        if (id > 0) {
            if (t.getAssignedUserId() != null) {
                notificationDAO.create(t.getAssignedUserId(),
                        "You have been assigned a new task: " + taskName, "TASK");
            }
            AuditLogger.log(currentUser.getUserId(), "TASK_CREATED", "TASK", id, "Created " + taskName);
            response.sendRedirect(request.getContextPath() + "/tasks?success=created");
        } else {
            response.sendRedirect(request.getContextPath() + "/tasks?error=create");
        }
    }
}
