
package com.pcia.controller;

import java.io.IOException;

import com.pcia.model.Company;
import com.pcia.model.User;
import com.pcia.service.RegistrationService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/register")
public class RegistrationServlet extends HttpServlet {

    private RegistrationService registrationService =
            new RegistrationService();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // Company details
        String companyName = request.getParameter("companyName");
        String companyEmail = request.getParameter("companyEmail");
        String companySize = request.getParameter("companySize");

        // Administrator details
        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword =
                request.getParameter("confirmPassword");

        // Validate password
        if (password == null || confirmPassword == null ||
                !password.equals(confirmPassword)) {

            request.setAttribute(
                    "errorMessage",
                    "Passwords do not match. Please try again."
            );

            request.getRequestDispatcher("/register.jsp")
                   .forward(request, response);

            return;
        }

        // Create Company object
        Company company = new Company(
                companyName,
                companyEmail,
                companySize
        );

        // Create User object
        User user = new User(
                0,
                fullName,
                email,
                password,
                "COMPANY_ADMIN"
        );

        // Call registration service
        String result = registrationService
                .registerCompanyAndAdmin(company, user);

        // Check registration result
        if ("Registration successful!".equals(result)) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/login.jsp?registered=true"
            );

        } else {

            request.setAttribute("errorMessage", result);

            request.getRequestDispatcher("/register.jsp")
                   .forward(request, response);
        }
    }
}
