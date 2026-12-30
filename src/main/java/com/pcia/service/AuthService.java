package com.pcia.service;

import com.pcia.dao.UserDAO;
import com.pcia.model.User;
import com.pcia.util.PasswordUtil;
import com.pcia.util.ValidationUtil;

public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    public User authenticate(String email, String plainPassword) {
        if (ValidationUtil.isBlank(email) || ValidationUtil.isBlank(plainPassword)) {
            return null;
        }
        User user = userDAO.findByEmail(email.trim());
        if (user == null) {
            return null;
        }
        if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
            return null;
        }
        if (!PasswordUtil.checkPassword(plainPassword, user.getPassword())) {
            return null;
        }
        user.setPassword(null); // clear hash before putting in session
        return user;
    }

    public String resetPassword(String email, String newPassword) {
        if (!ValidationUtil.isValidEmail(email)) {
            return "Please enter a valid registered email address.";
        }
        if (newPassword == null || newPassword.length() < 8) {
            return "New password must contain at least 8 characters.";
        }
        User user = userDAO.findByEmail(email.trim());
        if (user == null) {
            // Do not leak whether the email exists
            return "OK";
        }
        boolean updated = userDAO.updatePassword(user.getUserId(), PasswordUtil.hashPassword(newPassword));
        return updated ? "OK" : "Could not update password. Please try again.";
    }
}
