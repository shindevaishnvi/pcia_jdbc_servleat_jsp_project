<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.pcia.model.Task" %>
<%@ page import="com.pcia.model.Project" %>
<%@ page import="com.pcia.model.User" %>
<%@ page import="com.pcia.util.CSRFUtil" %>
<%@ page import="com.pcia.util.ValidationUtil" %>
<%
    List<Task> tasks = (List<Task>) request.getAttribute("tasks");
    if (tasks == null) {
        response.sendRedirect(request.getContextPath() + "/tasks");
        return;
    }
    List<Project> projects = (List<Project>) request.getAttribute("projects");
    List<User> users = (List<User>) request.getAttribute("users");
    String csrf = CSRFUtil.getOrCreateToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Tasks | PCIA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<div class="pcia-layout">
    <%@ include file="includes/sidebar.jsp" %>
    <main class="pcia-main">
        <%@ include file="includes/topbar.jsp" %>
        <div class="container-fluid p-4">
            <h3 class="fw-bold mb-4">Task Management</h3>
            <% if (request.getParameter("success") != null) { %>
                <div class="alert alert-success">Task action completed: <%= ValidationUtil.escapeHtml(request.getParameter("success")) %>.</div>
            <% } %>
            <% if (request.getParameter("error") != null) { %>
                <div class="alert alert-danger">Error: <%= ValidationUtil.escapeHtml(request.getParameter("error")) %></div>
            <% } %>

            <div class="pcia-card mb-4">
                <h5 class="fw-bold mb-3">Create Task</h5>
                <form action="${pageContext.request.contextPath}/tasks" method="post" class="row g-2 align-items-end">
                    <input type="hidden" name="csrfToken" value="<%= csrf %>">
                    <div class="col-md-3">
                        <label class="form-label">Project *</label>
                        <select name="projectId" class="form-select" required>
                            <% for (Project p : projects) { %>
                                <option value="<%= p.getProjectId() %>"><%= ValidationUtil.escapeHtml(p.getProjectName()) %></option>
                            <% } %>
                        </select>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label">Task Name *</label>
                        <input type="text" name="taskName" class="form-control" required>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Assignee</label>
                        <select name="assignedUserId" class="form-select">
                            <option value="">Unassigned</option>
                            <% for (User u : users) { %>
                                <option value="<%= u.getUserId() %>"><%= ValidationUtil.escapeHtml(u.getFullName()) %></option>
                            <% } %>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Est. Hours</label>
                        <input type="number" step="0.5" min="0" name="estimatedHours" class="form-control" value="8">
                    </div>
                    <div class="col-md-2">
                        <button type="submit" class="btn btn-primary-custom w-100">+ Add Task</button>
                    </div>
                </form>
            </div>

            <div class="pcia-card">
                <div class="table-responsive">
                    <table class="table pcia-table align-middle">
                        <thead><tr><th>Task</th><th>Project</th><th>Assignee</th><th>Est.</th><th>Actual / Status</th></tr></thead>
                        <tbody>
                        <% if (!tasks.isEmpty()) for (Task t : tasks) { %>
                            <tr>
                                <td><strong><%= ValidationUtil.escapeHtml(t.getTaskName()) %></strong><br><small class="text-secondary"><%= t.getPriority() %></small></td>
                                <td><%= ValidationUtil.escapeHtml(t.getProjectName()) %></td>
                                <td><%= t.getAssignedUserName() != null ? ValidationUtil.escapeHtml(t.getAssignedUserName()) : "-" %></td>
                                <td><%= t.getEstimatedHours() != null ? t.getEstimatedHours() : "0" %>h</td>
                                <td>
                                    <form action="${pageContext.request.contextPath}/tasks" method="post" class="d-flex gap-1">
                                        <input type="hidden" name="csrfToken" value="<%= csrf %>">
                                        <input type="hidden" name="action" value="updateStatus">
                                        <input type="hidden" name="taskId" value="<%= t.getTaskId() %>">
                                        <input type="number" step="0.5" min="0" name="actualHours" class="form-control form-control-sm" style="width:75px;" value="<%= t.getActualHours() != null ? t.getActualHours() : "0" %>">
                                        <select name="status" class="form-select form-select-sm" style="width:130px;">
                                            <option value="TODO" <%= "TODO".equals(t.getStatus())?"selected":"" %>>TODO</option>
                                            <option value="IN_PROGRESS" <%= "IN_PROGRESS".equals(t.getStatus())?"selected":"" %>>IN_PROGRESS</option>
                                            <option value="BLOCKED" <%= "BLOCKED".equals(t.getStatus())?"selected":"" %>>BLOCKED</option>
                                            <option value="COMPLETED" <%= "COMPLETED".equals(t.getStatus())?"selected":"" %>>COMPLETED</option>
                                        </select>
                                        <button type="submit" class="btn btn-sm btn-outline-custom">Save</button>
                                    </form>
                                </td>
                            </tr>
                        <% } else { %>
                            <tr><td colspan="5" class="text-center text-secondary py-3">No tasks yet.</td></tr>
                        <% } %>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </main>
</div>
</body>
</html>
