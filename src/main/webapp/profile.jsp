<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.pcia.model.User" %>
<%@ page import="com.pcia.util.CSRFUtil" %>
<%@ page import="com.pcia.util.ValidationUtil" %>
<%
    User u = (User) session.getAttribute("user");
    String csrf = CSRFUtil.getOrCreateToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>My Profile | PCIA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<div class="pcia-layout">
    <%@ include file="includes/sidebar.jsp" %>
    <main class="pcia-main">
        <%@ include file="includes/topbar.jsp" %>
        <div class="container-fluid p-4">
            <h3 class="fw-bold mb-4">My Profile</h3>
            <% if (request.getAttribute("errorMessage") != null) { %>
                <div class="alert alert-danger"><%= ValidationUtil.escapeHtml((String) request.getAttribute("errorMessage")) %></div>
            <% } %>
            <% if (request.getAttribute("successMessage") != null) { %>
                <div class="alert alert-success"><%= ValidationUtil.escapeHtml((String) request.getAttribute("successMessage")) %></div>
            <% } %>
            <div class="row g-4">
                <div class="col-lg-6">
                    <div class="pcia-card">
                        <h5 class="fw-bold mb-3">Profile Details</h5>
                        <form action="${pageContext.request.contextPath}/profile" method="post">
                            <input type="hidden" name="csrfToken" value="<%= csrf %>">
                            <input type="hidden" name="action" value="profile">
                            <div class="mb-3">
                                <label class="form-label">Full Name</label>
                                <input type="text" name="fullName" class="form-control" value="<%= ValidationUtil.escapeHtml(u.getFullName()) %>" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">Email</label>
                                <input type="email" class="form-control" value="<%= ValidationUtil.escapeHtml(u.getEmail()) %>" disabled>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">Role</label>
                                <input type="text" class="form-control" value="<%= ValidationUtil.escapeHtml(u.getRole()) %>" disabled>
                            </div>
                            <button type="submit" class="btn btn-primary-custom">Save Profile</button>
                        </form>
                    </div>
                </div>
                <div class="col-lg-6">
                    <div class="pcia-card">
                        <h5 class="fw-bold mb-3">Change Password</h5>
                        <form action="${pageContext.request.contextPath}/profile" method="post">
                            <input type="hidden" name="csrfToken" value="<%= csrf %>">
                            <input type="hidden" name="action" value="password">
                            <div class="mb-3">
                                <label class="form-label">Current Password</label>
                                <input type="password" name="currentPassword" class="form-control" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">New Password</label>
                                <input type="password" name="newPassword" class="form-control" minlength="8" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">Confirm New Password</label>
                                <input type="password" name="confirmPassword" class="form-control" minlength="8" required>
                            </div>
                            <button type="submit" class="btn btn-outline-custom">Update Password</button>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </main>
</div>
</body>
</html>
