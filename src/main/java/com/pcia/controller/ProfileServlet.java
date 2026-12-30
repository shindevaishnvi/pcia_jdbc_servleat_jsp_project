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

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/profile.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!CSRFUtil.isValid(request)) {
            response.sendRedirect(request.getContextPath() + "/profile?error=csrf");
            return;
        }

        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        String action = ValidationUtil.trim(request.getParameter("action"));

        if ("password".equals(action)) {
            String currentPassword = request.getParameter("currentPassword");
            String newPassword = request.getParameter("newPassword");
            String confirmPassword = request.getParameter("confirmPassword");

            User dbUser = userDAO.findById(currentUser.getUserId());
            if (dbUser == null || currentPassword == null
                    || !PasswordUtil.checkPassword(currentPassword, dbUser.getPassword())) {
                request.setAttribute("errorMessage", "Current password is incorrect.");
            } else if (newPassword == null || newPassword.length() < 8) {
                request.setAttribute("errorMessage", "New password must be at least 8 characters.");
            } else if (!newPassword.equals(confirmPassword)) {
                request.setAttribute("errorMessage", "New passwords do not match.");
            } else {
                userDAO.updatePassword(currentUser.getUserId(), PasswordUtil.hashPassword(newPassword));
                AuditLogger.log(currentUser.getUserId(), "PASSWORD_CHANGED", "USER",
                        currentUser.getUserId(), "User changed password");
                request.setAttribute("successMessage", "Password updated successfully.");
            }
        } else {
            String fullName = ValidationUtil.trim(request.getParameter("fullName"));
            if (ValidationUtil.isBlank(fullName)) {
                request.setAttribute("errorMessage", "Full name is required.");
            } else {
                userDAO.updateProfile(currentUser.getUserId(), fullName);
                currentUser.setFullName(fullName);
                session.setAttribute("user", currentUser);
                AuditLogger.log(currentUser.getUserId(), "PROFILE_UPDATED", "USER",
                        currentUser.getUserId(), "Updated profile name");
                request.setAttribute("successMessage", "Profile updated successfully.");
            }
        }
        request.getRequestDispatcher("/profile.jsp").forward(request, response);
    }
}
