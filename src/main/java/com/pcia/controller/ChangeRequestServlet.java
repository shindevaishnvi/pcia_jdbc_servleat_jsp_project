package com.pcia.controller;

import java.io.IOException;

import com.pcia.dao.ChangeRequestDAO;
import com.pcia.dao.NotificationDAO;
import com.pcia.dao.ProjectDAO;
import com.pcia.dao.TaskDAO;
import com.pcia.model.ChangeRequest;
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

@WebServlet("/change-requests")
public class ChangeRequestServlet extends HttpServlet {

    private final ChangeRequestDAO changeRequestDAO = new ChangeRequestDAO();
    private final ProjectDAO projectDAO = new ProjectDAO();
    private final TaskDAO taskDAO = new TaskDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        int companyId = currentUser.getCompanyId();

        String action = ValidationUtil.trim(request.getParameter("action"));
        request.setAttribute("projects", projectDAO.findByCompany(companyId));
        request.setAttribute("tasks", taskDAO.findByCompany(companyId));

        if ("new".equals(action)) {
            request.getRequestDispatcher("/create-change.jsp").forward(request, response);
            return;
        }
        request.setAttribute("changeRequests", changeRequestDAO.findByCompany(companyId));
        request.getRequestDispatcher("/change-requests.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!CSRFUtil.isValid(request)) {
            response.sendRedirect(request.getContextPath() + "/change-requests?error=csrf");
            return;
        }
        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        int companyId = currentUser.getCompanyId();

        int projectId = ValidationUtil.parseInt(request.getParameter("projectId"), -1);
        int linkedTaskId = ValidationUtil.parseInt(request.getParameter("taskId"), -1);
        String title = ValidationUtil.trim(request.getParameter("title"));
        String description = ValidationUtil.trim(request.getParameter("description"));
        String reason = ValidationUtil.trim(request.getParameter("reason"));
        String priority = ValidationUtil.trim(request.getParameter("priority"));

        if (projectDAO.findByIdAndCompany(projectId, companyId) == null || ValidationUtil.isBlank(title)) {
            request.setAttribute("errorMessage", "Valid project and change request title are required.");
            request.setAttribute("projects", projectDAO.findByCompany(companyId));
            request.setAttribute("tasks", taskDAO.findByCompany(companyId));
            request.getRequestDispatcher("/create-change.jsp").forward(request, response);
            return;
        }

        ChangeRequest cr = new ChangeRequest();
        cr.setProjectId(projectId);
        cr.setRequestedBy(currentUser.getUserId());
        cr.setTitle(title);
        cr.setDescription(description);
        cr.setReason(reason);
        cr.setPriority(priority.isEmpty() ? "MEDIUM" : priority);

        int id = changeRequestDAO.create(cr, linkedTaskId);
        if (id > 0) {
            notificationDAO.create(currentUser.getUserId(),
                    "Change request submitted: " + title, "CHANGE_REQUEST");
            AuditLogger.log(currentUser.getUserId(), "CHANGE_CREATED", "CHANGE_REQUEST", id, title);
            response.sendRedirect(request.getContextPath() + "/change-requests?success=created");
        } else {
            response.sendRedirect(request.getContextPath() + "/change-requests?error=create");
        }
    }
}
