package com.pcia.controller;

import java.io.IOException;

import com.pcia.dao.NotificationDAO;
import com.pcia.model.User;
import com.pcia.util.CSRFUtil;
import com.pcia.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/notifications")
public class NotificationServlet extends HttpServlet {

    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!CSRFUtil.isValid(request)) {
            response.sendRedirect(request.getContextPath() + "/dashboard?error=csrf");
            return;
        }
        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        int notificationId = ValidationUtil.parseInt(request.getParameter("notificationId"), -1);
        if (notificationId > 0) {
            notificationDAO.markRead(notificationId, currentUser.getUserId());
        }
        response.sendRedirect(request.getContextPath() + "/dashboard");
    }
}
