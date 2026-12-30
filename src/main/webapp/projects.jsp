<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.pcia.model.Project" %>
<%@ page import="com.pcia.util.ValidationUtil" %>
<%
    List<Project> projects = (List<Project>) request.getAttribute("projects");
    if (projects == null) {
        response.sendRedirect(request.getContextPath() + "/projects");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Projects | PCIA</title>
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
                <div>
                    <h3 class="fw-bold mb-0">Projects</h3>
                    <small class="text-secondary">Company-isolated project portfolio</small>
                </div>
                <a href="${pageContext.request.contextPath}/create-project.jsp" class="btn btn-primary-custom">+ New Project</a>
            </div>
            <% if ("created".equals(request.getParameter("success"))) { %>
                <div class="alert alert-success">Project created successfully!</div>
            <% } %>
            <% if (request.getParameter("error") != null) { %>
                <div class="alert alert-danger">Action could not be completed (<%= ValidationUtil.escapeHtml(request.getParameter("error")) %>).</div>
            <% } %>
            <div class="pcia-card">
                <div class="table-responsive">
                    <table class="table pcia-table align-middle">
                        <thead>
                            <tr>
                                <th>Name</th>
                                <th>Timeline</th>
                                <th>Budget (Rs.)</th>
                                <th>Progress</th>
                                <th>Status</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                        <% if (!projects.isEmpty()) {
                               for (Project p : projects) { %>
                            <tr>
                                <td><strong><%= ValidationUtil.escapeHtml(p.getProjectName()) %></strong></td>
                                <td><small class="text-secondary"><%= p.getStartDate() != null ? p.getStartDate() : "-" %> to <%= p.getEndDate() != null ? p.getEndDate() : "-" %></small></td>
                                <td><%= p.getBudget() != null ? p.getBudget().toPlainString() : "0.00" %></td>
                                <td style="min-width:140px;">
                                    <div class="progress"><div class="progress-bar" style="width:<%= p.getProgressPercent() %>%"></div></div>
                                    <small><%= p.getProgressPercent() %>% (<%= p.getCompletedTasks() %>/<%= p.getTotalTasks() %>)</small>
                                </td>
                                <td><span class="status-badge status-active"><%= ValidationUtil.escapeHtml(p.getStatus()) %></span></td>
                                <td><a href="${pageContext.request.contextPath}/projects?action=view&amp;id=<%= p.getProjectId() %>" class="btn btn-sm btn-outline-custom">Details</a></td>
                            </tr>
                        <%     }
                           } else { %>
                            <tr><td colspan="6" class="text-center text-secondary py-4">No projects found. Click "+ New Project" to get started.</td></tr>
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
