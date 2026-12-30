package com.pcia.controller;

import java.io.IOException;

import com.pcia.dao.CompanyDAO;
import com.pcia.model.Company;
import com.pcia.model.User;
import com.pcia.service.AuthService;
import com.pcia.util.AuditLogger;
import com.pcia.util.CSRFUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final AuthService authService = new AuthService();
    private final CompanyDAO companyDAO = new CompanyDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        User user = authService.authenticate(email, password);
        if (user == null) {
            request.setAttribute("errorMessage", "Invalid email or password, or account is inactive.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        // Prevent session fixation: invalidate old session, create fresh one
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession session = request.getSession(true);
        session.setMaxInactiveInterval(30 * 60); // 30 minutes
        session.setAttribute("user", user);
        session.setAttribute("userId", user.getUserId());
        session.setAttribute("companyId", user.getCompanyId());
        session.setAttribute("userRole", user.getRole());

        Company company = companyDAO.findById(user.getCompanyId());
        if (company != null) {
            session.setAttribute("company", company);
        }

        CSRFUtil.getOrCreateToken(session);
        AuditLogger.log(user.getUserId(), "USER_LOGIN", "USER", user.getUserId(), "Successful login");

        // Role-based redirect
        if ("SUPER_ADMIN".equalsIgnoreCase(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/admin");
        } else {
            response.sendRedirect(request.getContextPath() + "/dashboard");
        }
    }
}
