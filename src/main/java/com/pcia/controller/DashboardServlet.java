package com.pcia.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import com.pcia.dao.ChangeRequestDAO;
import com.pcia.dao.DashboardDAO;
import com.pcia.dao.NotificationDAO;
import com.pcia.dao.ProjectDAO;
import com.pcia.model.ChangeRequest;
import com.pcia.model.Notification;
import com.pcia.model.Project;
import com.pcia.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private final DashboardDAO dashboardDAO = new DashboardDAO();
    private final ProjectDAO projectDAO = new ProjectDAO();
    private final ChangeRequestDAO changeRequestDAO = new ChangeRequestDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        int companyId = currentUser.getCompanyId();

        Map<String, Integer> stats = dashboardDAO.getCompanyStats(companyId);
        List<Project> recentProjects = projectDAO.findByCompany(companyId);
        if (recentProjects.size() > 5) {
            recentProjects = recentProjects.subList(0, 5);
        }
        List<ChangeRequest> recentChanges = changeRequestDAO.findByCompany(companyId);
        if (recentChanges.size() > 5) {
            recentChanges = recentChanges.subList(0, 5);
        }
        List<Notification> notifications = notificationDAO.findByUser(currentUser.getUserId(), 5);
        int unreadCount = notificationDAO.countUnread(currentUser.getUserId());

        request.setAttribute("stats", stats);
        request.setAttribute("recentProjects", recentProjects);
        request.setAttribute("recentChanges", recentChanges);
        request.setAttribute("notifications", notifications);
        request.setAttribute("unreadCount", unreadCount);

        request.getRequestDispatcher("/dashboard.jsp").forward(request, response);
    }
}
