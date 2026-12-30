package com.pcia.controller;

import java.io.IOException;

import com.pcia.dao.UserDAO;
import com.pcia.model.User;
import com.pcia.util.AuditLogger;
import com.pcia.util.CSRFUtil;
import com.pcia.util.PasswordUtil;
import com.pcia.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/team")
public class TeamServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        request.setAttribute("members", userDAO.findByCompany(currentUser.getCompanyId()));
        request.getRequestDispatcher("/team.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!CSRFUtil.isValid(request)) {
            response.sendRedirect(request.getContextPath() + "/team?error=csrf");
            return;
        }

        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");

        if (!ValidationUtil.hasRole(currentUser.getRole(), "SUPER_ADMIN", "COMPANY_ADMIN", "PROJECT_MANAGER")) {
            response.sendRedirect(request.getContextPath() + "/team?error=forbidden");
            return;
        }

        String fullName = ValidationUtil.trim(request.getParameter("fullName"));
        String email = ValidationUtil.trim(request.getParameter("email"));
        String password = request.getParameter("password");
        String role = ValidationUtil.trim(request.getParameter("role"));

        if (ValidationUtil.isBlank(fullName) || !ValidationUtil.isValidEmail(email)
                || password == null || password.length() < 8) {
            request.setAttribute("errorMessage", "Valid name, email and password (8+ chars) are required.");
            request.setAttribute("members", userDAO.findByCompany(currentUser.getCompanyId()));
            request.getRequestDispatcher("/team.jsp").forward(request, response);
            return;
        }

        if (!ValidationUtil.hasRole(role, "COMPANY_ADMIN", "PROJECT_MANAGER", "DEVELOPER", "CLIENT")) {
            role = "DEVELOPER";
        }
        // Only SUPER_ADMIN or COMPANY_ADMIN can create COMPANY_ADMIN
        if ("COMPANY_ADMIN".equals(role)
                && !ValidationUtil.hasRole(currentUser.getRole(), "SUPER_ADMIN", "COMPANY_ADMIN")) {
            role = "DEVELOPER";
        }

        if (userDAO.emailExists(email)) {
            request.setAttribute("errorMessage", "A user with that email already exists.");
            request.setAttribute("members", userDAO.findByCompany(currentUser.getCompanyId()));
            request.getRequestDispatcher("/team.jsp").forward(request, response);
            return;
        }

        User newUser = new User(currentUser.getCompanyId(), fullName, email,
                PasswordUtil.hashPassword(password), role);
        if (userDAO.createUser(newUser)) {
            AuditLogger.log(currentUser.getUserId(), "TEAM_MEMBER_ADDED", "USER",
                    newUser.getUserId(), "Added " + email + " as " + role);
            response.sendRedirect(request.getContextPath() + "/team?success=added");
        } else {
            request.setAttribute("errorMessage", "Failed to add team member.");
            request.setAttribute("members", userDAO.findByCompany(currentUser.getCompanyId()));
            request.getRequestDispatcher("/team.jsp").forward(request, response);
        }
    }
}
