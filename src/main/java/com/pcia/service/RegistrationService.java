
package com.pcia.service;

import java.sql.Connection;
import java.sql.SQLException;

import com.pcia.dao.CompanyDAO;
import com.pcia.dao.UserDAO;
import com.pcia.model.Company;
import com.pcia.model.User;
import com.pcia.util.DBConnection;
import com.pcia.util.PasswordUtil;

public class RegistrationService {

    private CompanyDAO companyDAO = new CompanyDAO();
    private UserDAO userDAO = new UserDAO();

    public String registerCompanyAndAdmin(
            Company company, User user) {

        // Validate company details
        if (company.getCompanyName() == null ||
            company.getCompanyName().trim().isEmpty()) {
            return "Company name is required.";
        }

        if (company.getCompanyEmail() == null ||
            company.getCompanyEmail().trim().isEmpty()) {
            return "Company email is required.";
        }

        // Validate administrator details
        if (user.getFullName() == null ||
            user.getFullName().trim().isEmpty()) {
            return "Full name is required.";
        }

        if (user.getEmail() == null ||
            user.getEmail().trim().isEmpty()) {
            return "Email is required.";
        }

        if (user.getPassword() == null ||
            user.getPassword().length() < 8) {
            return "Password must contain at least 8 characters.";
        }

        Connection con = null;

        try {

            con = DBConnection.getConnection();

            if (con == null) {
                return "Database connection failed.";
            }

            // Start transaction
            con.setAutoCommit(false);

            // Check duplicate user email
            if (userDAO.emailExists(con, user.getEmail())) {
                con.rollback();
                return "This email is already registered.";
            }

            // Save company
            boolean companySaved =
                    companyDAO.registerCompany(con, company);

            if (!companySaved) {
                con.rollback();
                return "Company registration failed.";
            }

            // Set company ID for administrator
            user.setCompanyId(company.getCompanyId());

            // Set administrator role
            user.setRole("COMPANY_ADMIN");

            user.setStatus("ACTIVE");

            // Hash password
            String hashedPassword =
                    PasswordUtil.hashPassword(user.getPassword());

            user.setPassword(hashedPassword);

            // Save administrator
            boolean userSaved =
                    userDAO.registerUser(con, user);

            if (!userSaved) {
                con.rollback();
                return "Administrator registration failed.";
            }

            // Save both records
            con.commit();

            return "Registration successful!";

        } catch (SQLException e) {

            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException rollbackError) {
                    rollbackError.printStackTrace();
                }
            }

            e.printStackTrace();
            return "Registration failed due to a database error.";

        } finally {

            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}
