<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.pcia.model.Task" %>
<%@ page import="com.pcia.model.TaskDependency" %>
<%@ page import="com.pcia.util.CSRFUtil" %>
<%@ page import="com.pcia.util.ValidationUtil" %>
<%
    List<TaskDependency> deps = (List<TaskDependency>) request.getAttribute("dependencies");
    if (deps == null) {
        response.sendRedirect(request.getContextPath() + "/dependencies");
        return;
    }
    List<Task> tasks = (List<Task>) request.getAttribute("tasks");
    String csrf = CSRFUtil.getOrCreateToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Dependency Map | PCIA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<div class="pcia-layout">
    <%@ include file="includes/sidebar.jsp" %>
    <main class="pcia-main">
        <%@ include file="includes/topbar.jsp" %>
        <div class="container-fluid p-4">
            <h3 class="fw-bold mb-1">Task Dependency Map</h3>
            <p class="text-secondary mb-4">Protected by DFS cycle detection and self-dependency validation.</p>
            <% if (request.getParameter("success") != null) { %>
                <div class="alert alert-success">Dependency updated.</div>
            <% } %>
            <% if ("cycle".equals(request.getParameter("error"))) { %>
                <div class="alert alert-danger">Blocked: Adding this dependency would create a circular dependency (DFS detected a cycle).</div>
            <% } else if ("self".equals(request.getParameter("error"))) { %>
                <div class="alert alert-danger">Blocked: A task cannot depend on itself.</div>
            <% } else if (request.getParameter("error") != null) { %>
                <div class="alert alert-danger">Could not add dependency (<%= ValidationUtil.escapeHtml(request.getParameter("error")) %>).</div>
            <% } %>
            <div class="pcia-card mb-4">
                <h5 class="fw-bold mb-3">Add Dependency</h5>
                <form action="${pageContext.request.contextPath}/dependencies" method="post" class="row g-2 align-items-end">
                    <input type="hidden" name="csrfToken" value="<%= csrf %>">
                    <div class="col-md-5">
                        <label class="form-label">Task (Successor)</label>
                        <select name="taskId" class="form-select" required>
                            <% for (Task t : tasks) { %>
                                <option value="<%= t.getTaskId() %>"><%= ValidationUtil.escapeHtml(t.getProjectName()) %> — <%= ValidationUtil.escapeHtml(t.getTaskName()) %></option>
                            <% } %>
                        </select>
                    </div>
                    <div class="col-md-5">
                        <label class="form-label">Depends On (Predecessor)</label>
                        <select name="dependsOnTaskId" class="form-select" required>
                            <% for (Task t : tasks) { %>
                                <option value="<%= t.getTaskId() %>"><%= ValidationUtil.escapeHtml(t.getProjectName()) %> — <%= ValidationUtil.escapeHtml(t.getTaskName()) %></option>
                            <% } %>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <button type="submit" class="btn btn-primary-custom w-100">Add Link</button>
                    </div>
                </form>
            </div>
            <div class="pcia-card">
                <h5 class="fw-bold mb-3">Active Dependencies (<%= deps.size() %>)</h5>
                <table class="table pcia-table align-middle">
                    <thead><tr><th>Project</th><th>Predecessor</th><th>→</th><th>Dependent Task</th><th>Action</th></tr></thead>
                    <tbody>
                    <% if (!deps.isEmpty()) for (TaskDependency d : deps) { %>
                        <tr>
                            <td><%= ValidationUtil.escapeHtml(d.getProjectName()) %></td>
                            <td><%= ValidationUtil.escapeHtml(d.getDependsOnTaskName()) %></td>
                            <td class="text-secondary">→</td>
                            <td><strong><%= ValidationUtil.escapeHtml(d.getTaskName()) %></strong></td>
                            <td>
                                <form action="${pageContext.request.contextPath}/dependencies" method="post">
                                    <input type="hidden" name="csrfToken" value="<%= csrf %>">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="dependencyId" value="<%= d.getDependencyId() %>">
                                    <button type="submit" class="btn btn-sm btn-outline-danger">Remove</button>
                                </form>
                            </td>
                        </tr>
                    <% } else { %>
                        <tr><td colspan="5" class="text-center text-secondary py-3">No dependencies defined yet.</td></tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</div>
</body>
</html>
