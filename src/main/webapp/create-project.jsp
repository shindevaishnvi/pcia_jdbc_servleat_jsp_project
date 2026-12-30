<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.pcia.util.CSRFUtil" %>
<%@ page import="com.pcia.util.ValidationUtil" %>
<% String csrf = CSRFUtil.getOrCreateToken(session); %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Create Project | PCIA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<div class="pcia-layout">
    <%@ include file="includes/sidebar.jsp" %>
    <main class="pcia-main">
        <%@ include file="includes/topbar.jsp" %>
        <div class="container-fluid p-4">
            <h3 class="fw-bold mb-4">Create New Project</h3>
            <% if (request.getAttribute("errorMessage") != null) { %>
                <div class="alert alert-danger"><%= ValidationUtil.escapeHtml((String) request.getAttribute("errorMessage")) %></div>
            <% } %>
            <div class="pcia-card" style="max-width:720px;">
                <form action="${pageContext.request.contextPath}/projects" method="post">
                    <input type="hidden" name="csrfToken" value="<%= csrf %>">
                    <div class="mb-3">
                        <label class="form-label">Project Name *</label>
                        <input type="text" name="projectName" class="form-control" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label">Description</label>
                        <textarea name="description" class="form-control" rows="3"></textarea>
                    </div>
                    <div class="row g-3 mb-3">
                        <div class="col-md-6">
                            <label class="form-label">Start Date</label>
                            <input type="date" name="startDate" class="form-control">
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">End Date</label>
                            <input type="date" name="endDate" class="form-control">
                        </div>
                    </div>
                    <div class="row g-3 mb-4">
                        <div class="col-md-6">
                            <label class="form-label">Budget (Rs.)</label>
                            <input type="number" step="0.01" min="0" name="budget" class="form-control" value="0.00">
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">Status</label>
                            <select name="status" class="form-select">
                                <option value="PLANNING">PLANNING</option>
                                <option value="ACTIVE">ACTIVE</option>
                                <option value="ON_HOLD">ON_HOLD</option>
                            </select>
                        </div>
                    </div>
                    <div class="d-flex gap-2">
                        <button type="submit" class="btn btn-primary-custom">Create Project</button>
                        <a href="${pageContext.request.contextPath}/projects" class="btn btn-outline-custom">Cancel</a>
                    </div>
                </form>
            </div>
        </div>
    </main>
</div>
</body>
</html>
