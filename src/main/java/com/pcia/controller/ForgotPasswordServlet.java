package com.pcia.controller;

import java.io.IOException;

import com.pcia.service.AuthService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/forgot-password")
public class ForgotPasswordServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/forgot-password.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String email = request.getParameter("email");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (newPassword == null || !newPassword.equals(confirmPassword)) {
            request.setAttribute("errorMessage", "Passwords do not match.");
            request.getRequestDispatcher("/forgot-password.jsp").forward(request, response);
            return;
        }

        String result = authService.resetPassword(email, newPassword);
        if ("OK".equals(result)) {
            request.setAttribute("successMessage",
                    "If the email is registered, its password has been reset. You can now sign in.");
        } else {
            request.setAttribute("errorMessage", result);
        }
        request.getRequestDispatcher("/forgot-password.jsp").forward(request, response);
    }
}
