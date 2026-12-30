package com.pcia.controller;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import com.pcia.dao.ApprovalDAO;
import com.pcia.dao.ChangeRequestDAO;
import com.pcia.dao.NotificationDAO;
import com.pcia.model.ChangeRequest;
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

@WebServlet("/approvals")
public class ApprovalServlet extends HttpServlet {

    private final ChangeRequestDAO changeRequestDAO = new ChangeRequestDAO();
    private final ApprovalDAO approvalDAO = new ApprovalDAO();
    private final NotificationDAO notificationDAO = new NotificationDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        int companyId = currentUser.getCompanyId();

        List<ChangeRequest> pending = changeRequestDAO.findByCompany(companyId).stream()
                .filter(c -> "PENDING".equalsIgnoreCase(c.getStatus())
                          || "UNDER_REVIEW".equalsIgnoreCase(c.getStatus()))
                .collect(Collectors.toList());

        request.setAttribute("pendingRequests", pending);
        request.setAttribute("approvalHistory", approvalDAO.findHistoryByCompany(companyId));
        request.getRequestDispatcher("/approvals.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!CSRFUtil.isValid(request)) {
            response.sendRedirect(request.getContextPath() + "/approvals?error=csrf");
            return;
        }
        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        if (!ValidationUtil.hasRole(currentUser.getRole(), "SUPER_ADMIN", "COMPANY_ADMIN", "PROJECT_MANAGER")) {
            response.sendRedirect(request.getContextPath() + "/approvals?error=forbidden");
            return;
        }

        int companyId = currentUser.getCompanyId();
        int changeId = ValidationUtil.parseInt(request.getParameter("changeId"), -1);
        String decision = ValidationUtil.trim(request.getParameter("decision"));
        String comments = ValidationUtil.trim(request.getParameter("comments"));

        if (!"APPROVED".equals(decision) && !"REJECTED".equals(decision)) {
            response.sendRedirect(request.getContextPath() + "/approvals?error=invalid");
            return;
        }

        ChangeRequest cr = changeRequestDAO.findByIdAndCompany(changeId, companyId);
        if (cr == null) {
            response.sendRedirect(request.getContextPath() + "/approvals?error=notfound");
            return;
        }

        if (approvalDAO.recordDecision(changeId, currentUser.getUserId(), companyId, decision, comments)) {
            notificationDAO.create(cr.getRequestedBy(),
                    "Your change request '" + cr.getTitle() + "' was " + decision + ".", "APPROVAL");
            AuditLogger.log(currentUser.getUserId(), "CHANGE_" + decision, "CHANGE_REQUEST", changeId, comments);
            response.sendRedirect(request.getContextPath() + "/approvals?success=" + decision.toLowerCase());
        } else {
            response.sendRedirect(request.getContextPath() + "/approvals?error=save");
        }
    }
}
