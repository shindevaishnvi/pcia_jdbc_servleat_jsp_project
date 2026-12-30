<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.pcia.model.Project" %>
<%@ page import="com.pcia.model.Task" %>
<%@ page import="com.pcia.util.CSRFUtil" %>
<%@ page import="com.pcia.util.ValidationUtil" %>
<%
    List<Project> projects = (List<Project>) request.getAttribute("projects");
    if (projects == null) {
        response.sendRedirect(request.getContextPath() + "/change-requests?action=new");
        return;
    }
    List<Task> tasks = (List<Task>) request.getAttribute("tasks");
    String csrf = CSRFUtil.getOrCreateToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Submit Change Request | PCIA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<div class="pcia-layout">
    <%@ include file="includes/sidebar.jsp" %>
    <main class="pcia-main">
        <%@ include file="includes/topbar.jsp" %>
        <div class="container-fluid p-4">
            <h3 class="fw-bold mb-4">Submit Change Request</h3>
            <% if (request.getAttribute("errorMessage") != null) { %>
                <div class="alert alert-danger"><%= ValidationUtil.escapeHtml((String) request.getAttribute("errorMessage")) %></div>
            <% } %>
            <div class="pcia-card" style="max-width:740px;">
                <form action="${pageContext.request.contextPath}/change-requests" method="post">
                    <input type="hidden" name="csrfToken" value="<%= csrf %>">
                    <div class="row g-3 mb-3">
                        <div class="col-md-6">
                            <label class="form-label">Project *</label>
                            <select name="projectId" class="form-select" required>
                                <% for (Project p : projects) { %>
                                    <option value="<%= p.getProjectId() %>"><%= ValidationUtil.escapeHtml(p.getProjectName()) %></option>
                                <% } %>
                            </select>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">Primary Affected Task</label>
                            <select name="taskId" class="form-select">
                                <option value="0">-- None / Project-wide --</option>
                                <% if (tasks != null) for (Task t : tasks) { %>
                                    <option value="<%= t.getTaskId() %>"><%= ValidationUtil.escapeHtml(t.getProjectName()) %>: <%= ValidationUtil.escapeHtml(t.getTaskName()) %></option>
                                <% } %>
                            </select>
                        </div>
                    </div>
                    <div class="mb-3">
                        <label class="form-label">Change Title *</label>
                        <input type="text" name="title" class="form-control" required>
                    </div>
                    <div class="mb-3">
                        <label class="form-label">Description</label>
                        <textarea name="description" class="form-control" rows="3"></textarea>
                    </div>
                    <div class="mb-3">
                        <label class="form-label">Business Reason</label>
                        <textarea name="reason" class="form-control" rows="2"></textarea>
                    </div>
                    <div class="mb-4" style="max-width:240px;">
                        <label class="form-label">Priority</label>
                        <select name="priority" class="form-select">
                            <option value="LOW">LOW</option>
                            <option value="MEDIUM" selected>MEDIUM</option>
                            <option value="HIGH">HIGH</option>
                            <option value="CRITICAL">CRITICAL</option>
                        </select>
                    </div>
                    <div class="d-flex gap-2">
                        <button type="submit" class="btn btn-primary-custom">Submit Change Request</button>
                        <a href="${pageContext.request.contextPath}/change-requests" class="btn btn-outline-custom">Cancel</a>
                    </div>
                </form>
            </div>
        </div>
    </main>
</div>
</body>
</html>
