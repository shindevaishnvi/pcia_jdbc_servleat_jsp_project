<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.pcia.model.Project" %>
<%@ page import="com.pcia.model.Task" %>
<%@ page import="com.pcia.model.Milestone" %>
<%@ page import="com.pcia.model.User" %>
<%@ page import="com.pcia.util.CSRFUtil" %>
<%@ page import="com.pcia.util.ValidationUtil" %>
<%
    Project project = (Project) request.getAttribute("project");
    if (project == null) {
        response.sendRedirect(request.getContextPath() + "/projects");
        return;
    }
    List<Task> tasks = (List<Task>) request.getAttribute("tasks");
    List<Milestone> milestones = (List<Milestone>) request.getAttribute("milestones");
    List<String[]> members = (List<String[]>) request.getAttribute("members");
    List<User> companyUsers = (List<User>) request.getAttribute("companyUsers");
    String csrf = CSRFUtil.getOrCreateToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title><%= ValidationUtil.escapeHtml(project.getProjectName()) %> | PCIA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<div class="pcia-layout">
    <%@ include file="includes/sidebar.jsp" %>
    <main class="pcia-main">
        <%@ include file="includes/topbar.jsp" %>
        <div class="container-fluid p-4">
            <div class="d-flex justify-content-between align-items-center mb-3">
                <div>
                    <h3 class="fw-bold mb-0"><%= ValidationUtil.escapeHtml(project.getProjectName()) %></h3>
                    <small class="text-secondary">Progress: <%= project.getProgressPercent() %>% · Status: <%= project.getStatus() %></small>
                </div>
                <a href="${pageContext.request.contextPath}/projects" class="btn btn-outline-custom btn-sm">← Back to Projects</a>
            </div>
            <% if (request.getParameter("success") != null) { %>
                <div class="alert alert-success">Updated successfully.</div>
            <% } %>
            <% if (request.getParameter("error") != null) { %>
                <div class="alert alert-danger">Error: <%= ValidationUtil.escapeHtml(request.getParameter("error")) %></div>
            <% } %>

            <div class="row g-4 mb-4">
                <div class="col-lg-7">
                    <div class="pcia-card">
                        <h5 class="fw-bold mb-3">Update Project</h5>
                        <form action="${pageContext.request.contextPath}/projects" method="post">
                            <input type="hidden" name="csrfToken" value="<%= csrf %>">
                            <input type="hidden" name="action" value="update">
                            <input type="hidden" name="projectId" value="<%= project.getProjectId() %>">
                            <div class="mb-2">
                                <label class="form-label">Project Name</label>
                                <input type="text" name="projectName" class="form-control" value="<%= ValidationUtil.escapeHtml(project.getProjectName()) %>" required>
                            </div>
                            <div class="mb-2">
                                <label class="form-label">Description</label>
                                <textarea name="description" class="form-control" rows="2"><%= ValidationUtil.escapeHtml(project.getDescription()) %></textarea>
                            </div>
                            <div class="row g-2 mb-3">
                                <div class="col-md-4">
                                    <label class="form-label">Start</label>
                                    <input type="date" name="startDate" class="form-control" value="<%= project.getStartDate() != null ? project.getStartDate() : "" %>">
                                </div>
                                <div class="col-md-4">
                                    <label class="form-label">End</label>
                                    <input type="date" name="endDate" class="form-control" value="<%= project.getEndDate() != null ? project.getEndDate() : "" %>">
                                </div>
                                <div class="col-md-4">
                                    <label class="form-label">Status</label>
                                    <select name="status" class="form-select">
                                        <option value="PLANNING" <%= "PLANNING".equals(project.getStatus())?"selected":"" %>>PLANNING</option>
                                        <option value="ACTIVE" <%= "ACTIVE".equals(project.getStatus())?"selected":"" %>>ACTIVE</option>
                                        <option value="ON_HOLD" <%= "ON_HOLD".equals(project.getStatus())?"selected":"" %>>ON_HOLD</option>
                                        <option value="COMPLETED" <%= "COMPLETED".equals(project.getStatus())?"selected":"" %>>COMPLETED</option>
                                    </select>
                                </div>
                            </div>
                            <button type="submit" class="btn btn-primary-custom btn-sm">Save Changes</button>
                        </form>
                    </div>
                </div>
                <div class="col-lg-5">
                    <div class="pcia-card">
                        <h5 class="fw-bold mb-3">Assign Member</h5>
                        <form action="${pageContext.request.contextPath}/projects" method="post" class="mb-3">
                            <input type="hidden" name="csrfToken" value="<%= csrf %>">
                            <input type="hidden" name="action" value="assignMember">
                            <input type="hidden" name="projectId" value="<%= project.getProjectId() %>">
                            <div class="mb-2">
                                <select name="userId" class="form-select" required>
                                    <% if (companyUsers != null) for (User cu : companyUsers) { %>
                                        <option value="<%= cu.getUserId() %>"><%= ValidationUtil.escapeHtml(cu.getFullName()) %> (<%= cu.getRole() %>)</option>
                                    <% } %>
                                </select>
                            </div>
                            <div class="input-group">
                                <input type="text" name="assignedRole" class="form-control" placeholder="Role (e.g. Developer)" value="Developer">
                                <button type="submit" class="btn btn-outline-custom">Assign</button>
                            </div>
                        </form>
                        <ul class="list-unstyled small mb-0">
                            <% if (members != null) for (String[] m : members) { %>
                                <li class="py-1 border-bottom"><%= ValidationUtil.escapeHtml(m[1]) %> — <span class="text-secondary"><%= ValidationUtil.escapeHtml(m[4]) %></span></li>
                            <% } %>
                        </ul>
                    </div>
                </div>
            </div>

            <div class="row g-4">
                <div class="col-lg-7">
                    <div class="pcia-card">
                        <h5 class="fw-bold mb-3">Project Tasks (<%= tasks != null ? tasks.size() : 0 %>)</h5>
                        <table class="table pcia-table table-sm">
                            <thead><tr><th>Task</th><th>Assignee</th><th>Est. Hrs</th><th>Status</th></tr></thead>
                            <tbody>
                            <% if (tasks != null && !tasks.isEmpty()) for (Task t : tasks) { %>
                                <tr>
                                    <td><%= ValidationUtil.escapeHtml(t.getTaskName()) %></td>
                                    <td><%= t.getAssignedUserName() != null ? ValidationUtil.escapeHtml(t.getAssignedUserName()) : "Unassigned" %></td>
                                    <td><%= t.getEstimatedHours() != null ? t.getEstimatedHours() : "0" %></td>
                                    <td><%= t.getStatus() %></td>
                                </tr>
                            <% } else { %>
                                <tr><td colspan="4" class="text-secondary">No tasks yet.</td></tr>
                            <% } %>
                            </tbody>
                        </table>
                    </div>
                </div>
                <div class="col-lg-5">
                    <div class="pcia-card">
                        <h5 class="fw-bold mb-3">Milestones (<%= milestones != null ? milestones.size() : 0 %>)</h5>
                        <ul class="list-unstyled mb-0">
                        <% if (milestones != null && !milestones.isEmpty()) for (Milestone m : milestones) { %>
                            <li class="py-2 border-bottom d-flex justify-content-between">
                                <span><%= ValidationUtil.escapeHtml(m.getMilestoneName()) %> <small class="text-secondary">(<%= m.getTargetDate() %>)</small></span>
                                <span class="status-badge status-pending"><%= m.getStatus() %></span>
                            </li>
                        <% } else { %>
                            <li class="text-secondary">No milestones yet.</li>
                        <% } %>
                        </ul>
                    </div>
                </div>
            </div>
        </div>
    </main>
</div>
</body>
</html>
