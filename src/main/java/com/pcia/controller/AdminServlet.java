package com.pcia.controller;

import java.io.IOException;

import com.pcia.dao.AuditLogDAO;
import com.pcia.dao.CompanyDAO;
import com.pcia.dao.UserDAO;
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

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final CompanyDAO companyDAO = new CompanyDAO();
    private final AuditLogDAO auditLogDAO = new AuditLogDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        boolean isSuperAdmin = "SUPER_ADMIN".equalsIgnoreCase(currentUser.getRole());

        request.setAttribute("users", isSuperAdmin ? userDAO.findAll() : userDAO.findByCompany(currentUser.getCompanyId()));
        if (isSuperAdmin) {
            request.setAttribute("companies", companyDAO.findAll());
        }
        request.setAttribute("auditLogs", auditLogDAO.findRecent(currentUser.getCompanyId(), isSuperAdmin, 50));
        request.getRequestDispatcher("/admin.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!CSRFUtil.isValid(request)) {
            response.sendRedirect(request.getContextPath() + "/admin?error=csrf");
            return;
        }
        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        boolean isSuperAdmin = "SUPER_ADMIN".equalsIgnoreCase(currentUser.getRole());

        int userId = ValidationUtil.parseInt(request.getParameter("userId"), -1);
        String role = ValidationUtil.trim(request.getParameter("role"));
        String status = ValidationUtil.trim(request.getParameter("status"));

        if (userId <= 0 || !ValidationUtil.hasRole(role, "SUPER_ADMIN", "COMPANY_ADMIN", "PROJECT_MANAGER", "DEVELOPER", "CLIENT")) {
            response.sendRedirect(request.getContextPath() + "/admin?error=invalid");
            return;
        }
        if ("SUPER_ADMIN".equals(role) && !isSuperAdmin) {
            response.sendRedirect(request.getContextPath() + "/admin?error=forbidden");
            return;
        }
        if (!"ACTIVE".equals(status) && !"INACTIVE".equals(status)) {
            status = "ACTIVE";
        }

        if (userDAO.updateRoleAndStatus(userId, currentUser.getCompanyId(), isSuperAdmin, role, status)) {
            AuditLogger.log(currentUser.getUserId(), "USER_ADMIN_UPDATE", "USER", userId,
                    "Role=" + role + ", Status=" + status);
            response.sendRedirect(request.getContextPath() + "/admin?success=updated");
        } else {
            response.sendRedirect(request.getContextPath() + "/admin?error=update");
        }
    }
}
