<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.pcia.model.ChangeRequest" %>
<%@ page import="com.pcia.model.Approval" %>
<%@ page import="com.pcia.util.CSRFUtil" %>
<%@ page import="com.pcia.util.ValidationUtil" %>
<%
    List<ChangeRequest> pending = (List<ChangeRequest>) request.getAttribute("pendingRequests");
    if (pending == null) {
        response.sendRedirect(request.getContextPath() + "/approvals");
        return;
    }
    List<Approval> history = (List<Approval>) request.getAttribute("approvalHistory");
    String csrf = CSRFUtil.getOrCreateToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Approvals | PCIA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<div class="pcia-layout">
    <%@ include file="includes/sidebar.jsp" %>
    <main class="pcia-main">
        <%@ include file="includes/topbar.jsp" %>
        <div class="container-fluid p-4">
            <h3 class="fw-bold mb-4">Change Request Approvals</h3>
            <% if (request.getParameter("success") != null) { %>
                <div class="alert alert-success">Decision saved: <%= ValidationUtil.escapeHtml(request.getParameter("success").toUpperCase()) %></div>
            <% } %>
            <% if (request.getParameter("error") != null) { %>
                <div class="alert alert-danger">Error: <%= ValidationUtil.escapeHtml(request.getParameter("error")) %></div>
            <% } %>
            <div class="pcia-card mb-4">
                <h5 class="fw-bold mb-3">Pending Approvals (<%= pending.size() %>)</h5>
                <% if (!pending.isEmpty()) for (ChangeRequest cr : pending) { %>
                    <div class="border-bottom pb-3 mb-3">
                        <div class="d-flex justify-content-between">
                            <strong>CR-<%= cr.getChangeId() %>: <%= ValidationUtil.escapeHtml(cr.getTitle()) %></strong>
                            <span class="status-badge status-pending"><%= cr.getPriority() %></span>
                        </div>
                        <small class="text-secondary d-block mb-2"><%= ValidationUtil.escapeHtml(cr.getProjectName()) %> · <%= ValidationUtil.escapeHtml(cr.getDescription()) %></small>
                        <form action="${pageContext.request.contextPath}/approvals" method="post" class="d-flex gap-2 align-items-center">
                            <input type="hidden" name="csrfToken" value="<%= csrf %>">
                            <input type="hidden" name="changeId" value="<%= cr.getChangeId() %>">
                            <input type="text" name="comments" class="form-control form-control-sm" placeholder="Approval comment..." style="max-width:360px;">
                            <button type="submit" name="decision" value="APPROVED" class="btn btn-sm btn-success">Approve</button>
                            <button type="submit" name="decision" value="REJECTED" class="btn btn-sm btn-danger">Reject</button>
                        </form>
                    </div>
                <% } else { %>
                    <p class="text-secondary mb-0">No pending change requests awaiting approval.</p>
                <% } %>
            </div>
            <div class="pcia-card">
                <h5 class="fw-bold mb-3">Approval History</h5>
                <table class="table pcia-table table-sm">
                    <thead><tr><th>Change Request</th><th>Project</th><th>Approver</th><th>Decision</th><th>Comments</th></tr></thead>
                    <tbody>
                    <% if (history != null && !history.isEmpty()) for (Approval a : history) { %>
                        <tr>
                            <td><%= ValidationUtil.escapeHtml(a.getChangeTitle()) %></td>
                            <td><%= ValidationUtil.escapeHtml(a.getProjectName()) %></td>
                            <td><%= ValidationUtil.escapeHtml(a.getApproverName()) %></td>
                            <td><%= a.getDecision() %></td>
                            <td><%= ValidationUtil.escapeHtml(a.getComments()) %></td>
                        </tr>
                    <% } else { %>
                        <tr><td colspan="5" class="text-secondary">No approval decisions recorded yet.</td></tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</div>
</body>
</html>
