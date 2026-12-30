<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.pcia.model.ChangeRequest" %>
<%@ page import="com.pcia.util.CSRFUtil" %>
<%@ page import="com.pcia.util.ValidationUtil" %>
<%
    List<ChangeRequest> list = (List<ChangeRequest>) request.getAttribute("changeRequests");
    if (list == null) {
        response.sendRedirect(request.getContextPath() + "/change-requests");
        return;
    }
    String csrf = CSRFUtil.getOrCreateToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Change Requests | PCIA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<div class="pcia-layout">
    <%@ include file="includes/sidebar.jsp" %>
    <main class="pcia-main">
        <%@ include file="includes/topbar.jsp" %>
        <div class="container-fluid p-4">
            <div class="d-flex justify-content-between align-items-center mb-4">
                <h3 class="fw-bold mb-0">Change Requests</h3>
                <a href="${pageContext.request.contextPath}/change-requests?action=new" class="btn btn-primary-custom">+ Submit Change Request</a>
            </div>
            <% if ("created".equals(request.getParameter("success"))) { %>
                <div class="alert alert-success">Change request submitted successfully!</div>
            <% } %>
            <div class="pcia-card">
                <table class="table pcia-table align-middle">
                    <thead><tr><th>ID</th><th>Title</th><th>Project</th><th>Priority</th><th>Status</th><th>Action</th></tr></thead>
                    <tbody>
                    <% if (!list.isEmpty()) for (ChangeRequest cr : list) { %>
                        <tr>
                            <td>CR-<%= cr.getChangeId() %></td>
                            <td><strong><%= ValidationUtil.escapeHtml(cr.getTitle()) %></strong><br><small class="text-secondary">by <%= ValidationUtil.escapeHtml(cr.getRequestedByName()) %></small></td>
                            <td><%= ValidationUtil.escapeHtml(cr.getProjectName()) %></td>
                            <td><%= cr.getPriority() %></td>
                            <td><span class="status-badge status-pending"><%= cr.getStatus() %></span></td>
                            <td>
                                <form action="${pageContext.request.contextPath}/impact-analysis" method="post" class="d-inline">
                                    <input type="hidden" name="csrfToken" value="<%= csrf %>">
                                    <input type="hidden" name="changeId" value="<%= cr.getChangeId() %>">
                                    <button type="submit" class="btn btn-sm btn-outline-custom">Analyze Impact</button>
                                </form>
                            </td>
                        </tr>
                    <% } else { %>
                        <tr><td colspan="6" class="text-center text-secondary py-3">No change requests yet.</td></tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</div>
</body>
</html>
