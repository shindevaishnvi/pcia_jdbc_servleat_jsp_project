<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Forgot Password | PCIA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="d-flex align-items-center justify-content-center min-vh-100" style="background: linear-gradient(135deg, #111827, #211d43);">
<div class="card p-4 shadow" style="width:100%; max-width:440px; background:#171f32; border:1px solid #303b52; color:#fff;">
    <h3 class="fw-bold text-center mb-2" style="color:#a78bfa;">Reset Password</h3>
    <p class="text-secondary text-center small mb-4">Enter your registered email and choose a new password.</p>
    <% if (request.getAttribute("errorMessage") != null) { %>
        <div class="alert alert-danger"><%= com.pcia.util.ValidationUtil.escapeHtml((String) request.getAttribute("errorMessage")) %></div>
    <% } %>
    <% if (request.getAttribute("successMessage") != null) { %>
        <div class="alert alert-success"><%= com.pcia.util.ValidationUtil.escapeHtml((String) request.getAttribute("successMessage")) %></div>
    <% } %>
    <form action="${pageContext.request.contextPath}/forgot-password" method="post">
        <div class="mb-3">
            <label class="form-label">Registered Email</label>
            <input type="email" name="email" class="form-control" required>
        </div>
        <div class="mb-3">
            <label class="form-label">New Password</label>
            <input type="password" name="newPassword" class="form-control" minlength="8" required>
        </div>
        <div class="mb-3">
            <label class="form-label">Confirm Password</label>
            <input type="password" name="confirmPassword" class="form-control" minlength="8" required>
        </div>
        <button type="submit" class="btn btn-primary-custom w-100">Reset Password</button>
    </form>
    <div class="text-center mt-3">
        <a href="${pageContext.request.contextPath}/login.jsp" class="text-decoration-none small" style="color:#a78bfa;">← Back to Login</a>
    </div>
</div>
</body>
</html>
