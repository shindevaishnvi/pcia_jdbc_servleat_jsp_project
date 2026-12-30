<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.pcia.model.User" %>
<%@ page import="com.pcia.util.CSRFUtil" %>
<%@ page import="com.pcia.util.ValidationUtil" %>
<%
    List<User> members = (List<User>) request.getAttribute("members");
    if (members == null) {
        response.sendRedirect(request.getContextPath() + "/team");
        return;
    }
    String csrf = CSRFUtil.getOrCreateToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Team Members | PCIA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<div class="pcia-layout">
    <%@ include file="includes/sidebar.jsp" %>
    <main class="pcia-main">
        <%@ include file="includes/topbar.jsp" %>
        <div class="container-fluid p-4">
            <h3 class="fw-bold mb-4">Team Members</h3>
            <% if ("added".equals(request.getParameter("success"))) { %>
                <div class="alert alert-success">Team member added successfully!</div>
            <% } %>
            <% if (request.getAttribute("errorMessage") != null) { %>
                <div class="alert alert-danger"><%= ValidationUtil.escapeHtml((String) request.getAttribute("errorMessage")) %></div>
            <% } %>
            <div class="row g-4">
                <div class="col-lg-4">
                    <div class="pcia-card">
                        <h5 class="fw-bold mb-3">Add Team Member</h5>
                        <form action="${pageContext.request.contextPath}/team" method="post">
                            <input type="hidden" name="csrfToken" value="<%= csrf %>">
                            <div class="mb-2">
                                <label class="form-label">Full Name</label>
                                <input type="text" name="fullName" class="form-control" required>
                            </div>
                            <div class="mb-2">
                                <label class="form-label">Email</label>
                                <input type="email" name="email" class="form-control" required>
                            </div>
                            <div class="mb-2">
                                <label class="form-label">Temporary Password</label>
                                <input type="password" name="password" class="form-control" minlength="8" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">Role</label>
                                <select name="role" class="form-select">
                                    <option value="DEVELOPER">DEVELOPER</option>
                                    <option value="PROJECT_MANAGER">PROJECT_MANAGER</option>
                                    <option value="CLIENT">CLIENT</option>
                                    <option value="COMPANY_ADMIN">COMPANY_ADMIN</option>
                                </select>
                            </div>
                            <button type="submit" class="btn btn-primary-custom w-100">Add Member</button>
                        </form>
                    </div>
                </div>
                <div class="col-lg-8">
                    <div class="pcia-card">
                        <h5 class="fw-bold mb-3">Workspace Directory</h5>
                        <table class="table pcia-table align-middle">
                            <thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Status</th></tr></thead>
                            <tbody>
                            <% for (User m : members) { %>
                                <tr>
                                    <td><strong><%= ValidationUtil.escapeHtml(m.getFullName()) %></strong></td>
                                    <td><%= ValidationUtil.escapeHtml(m.getEmail()) %></td>
                                    <td><%= ValidationUtil.escapeHtml(m.getRole()) %></td>
                                    <td><span class="status-badge status-active"><%= ValidationUtil.escapeHtml(m.getStatus()) %></span></td>
                                </tr>
                            <% } %>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    </main>
</div>
</body>
</html>
