<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.pcia.model.User" %>
<%@ page import="com.pcia.model.Company" %>
<%@ page import="com.pcia.model.AuditLog" %>
<%@ page import="com.pcia.util.CSRFUtil" %>
<%@ page import="com.pcia.util.ValidationUtil" %>
<%
    List<User> users = (List<User>) request.getAttribute("users");
    if (users == null) {
        response.sendRedirect(request.getContextPath() + "/admin");
        return;
    }
    List<Company> companies = (List<Company>) request.getAttribute("companies");
    List<AuditLog> logs = (List<AuditLog>) request.getAttribute("auditLogs");
    String csrf = CSRFUtil.getOrCreateToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Administration | PCIA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<div class="pcia-layout">
    <%@ include file="includes/sidebar.jsp" %>
    <main class="pcia-main">
        <%@ include file="includes/topbar.jsp" %>
        <div class="container-fluid p-4">
            <h3 class="fw-bold mb-4">Administration Panel</h3>
            <% if ("updated".equals(request.getParameter("success"))) { %>
                <div class="alert alert-success">User role/status updated successfully.</div>
            <% } %>
            <div class="pcia-card mb-4">
                <h5 class="fw-bold mb-3">User Management</h5>
                <table class="table pcia-table align-middle">
                    <thead><tr><th>Name</th><th>Email</th><th>Role / Status</th></tr></thead>
                    <tbody>
                    <% for (User u : users) { %>
                        <tr>
                            <td><%= ValidationUtil.escapeHtml(u.getFullName()) %></td>
                            <td><%= ValidationUtil.escapeHtml(u.getEmail()) %></td>
                            <td>
                                <form action="${pageContext.request.contextPath}/admin" method="post" class="d-flex gap-2">
                                    <input type="hidden" name="csrfToken" value="<%= csrf %>">
                                    <input type="hidden" name="userId" value="<%= u.getUserId() %>">
                                    <select name="role" class="form-select form-select-sm" style="width:170px;">
                                        <option value="DEVELOPER" <%= "DEVELOPER".equals(u.getRole())?"selected":"" %>>DEVELOPER</option>
                                        <option value="PROJECT_MANAGER" <%= "PROJECT_MANAGER".equals(u.getRole())?"selected":"" %>>PROJECT_MANAGER</option>
                                        <option value="CLIENT" <%= "CLIENT".equals(u.getRole())?"selected":"" %>>CLIENT</option>
                                        <option value="COMPANY_ADMIN" <%= "COMPANY_ADMIN".equals(u.getRole())?"selected":"" %>>COMPANY_ADMIN</option>
                                    </select>
                                    <select name="status" class="form-select form-select-sm" style="width:120px;">
                                        <option value="ACTIVE" <%= "ACTIVE".equals(u.getStatus())?"selected":"" %>>ACTIVE</option>
                                        <option value="INACTIVE" <%= "INACTIVE".equals(u.getStatus())?"selected":"" %>>INACTIVE</option>
                                    </select>
                                    <button type="submit" class="btn btn-sm btn-outline-custom">Save</button>
                                </form>
                            </td>
                        </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
            <div class="pcia-card">
                <h5 class="fw-bold mb-3">Recent Audit Logs</h5>
                <table class="table pcia-table table-sm">
                    <thead><tr><th>User</th><th>Action</th><th>Entity</th><th>Details</th></tr></thead>
                    <tbody>
                    <% if (logs != null && !logs.isEmpty()) for (AuditLog l : logs) { %>
                        <tr>
                            <td><%= l.getUserName() != null ? ValidationUtil.escapeHtml(l.getUserName()) : "-" %></td>
                            <td><%= ValidationUtil.escapeHtml(l.getAction()) %></td>
                            <td><%= ValidationUtil.escapeHtml(l.getEntityType()) %></td>
                            <td><small><%= ValidationUtil.escapeHtml(l.getDetails()) %></small></td>
                        </tr>
                    <% } else { %>
                        <tr><td colspan="4" class="text-secondary">No audit entries yet.</td></tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</div>
</body>
</html>
