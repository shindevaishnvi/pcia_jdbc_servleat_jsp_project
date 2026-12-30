<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.pcia.model.Milestone" %>
<%@ page import="com.pcia.model.Project" %>
<%@ page import="com.pcia.util.CSRFUtil" %>
<%@ page import="com.pcia.util.ValidationUtil" %>
<%
    List<Milestone> milestones = (List<Milestone>) request.getAttribute("milestones");
    if (milestones == null) {
        response.sendRedirect(request.getContextPath() + "/milestones");
        return;
    }
    List<Project> projects = (List<Project>) request.getAttribute("projects");
    String csrf = CSRFUtil.getOrCreateToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Milestones | PCIA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<div class="pcia-layout">
    <%@ include file="includes/sidebar.jsp" %>
    <main class="pcia-main">
        <%@ include file="includes/topbar.jsp" %>
        <div class="container-fluid p-4">
            <h3 class="fw-bold mb-4">Milestones</h3>
            <% if (request.getParameter("success") != null) { %>
                <div class="alert alert-success">Milestone updated successfully.</div>
            <% } %>
            <div class="pcia-card mb-4">
                <h5 class="fw-bold mb-3">Create Milestone</h5>
                <form action="${pageContext.request.contextPath}/milestones" method="post" class="row g-2 align-items-end">
                    <input type="hidden" name="csrfToken" value="<%= csrf %>">
                    <div class="col-md-3">
                        <label class="form-label">Project</label>
                        <select name="projectId" class="form-select" required>
                            <% for (Project p : projects) { %>
                                <option value="<%= p.getProjectId() %>"><%= ValidationUtil.escapeHtml(p.getProjectName()) %></option>
                            <% } %>
                        </select>
                    </div>
                    <div class="col-md-4">
                        <label class="form-label">Milestone Name</label>
                        <input type="text" name="milestoneName" class="form-control" required>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label">Target Date</label>
                        <input type="date" name="targetDate" class="form-control">
                    </div>
                    <div class="col-md-2">
                        <button type="submit" class="btn btn-primary-custom w-100">+ Add</button>
                    </div>
                </form>
            </div>
            <div class="pcia-card">
                <table class="table pcia-table align-middle">
                    <thead><tr><th>Milestone</th><th>Project</th><th>Target Date</th><th>Status</th></tr></thead>
                    <tbody>
                    <% if (!milestones.isEmpty()) for (Milestone m : milestones) { %>
                        <tr>
                            <td><strong><%= ValidationUtil.escapeHtml(m.getMilestoneName()) %></strong></td>
                            <td><%= ValidationUtil.escapeHtml(m.getProjectName()) %></td>
                            <td><%= m.getTargetDate() != null ? m.getTargetDate() : "-" %></td>
                            <td>
                                <form action="${pageContext.request.contextPath}/milestones" method="post" class="d-flex gap-2">
                                    <input type="hidden" name="csrfToken" value="<%= csrf %>">
                                    <input type="hidden" name="action" value="updateStatus">
                                    <input type="hidden" name="milestoneId" value="<%= m.getMilestoneId() %>">
                                    <select name="status" class="form-select form-select-sm" style="width:140px;">
                                        <option value="PENDING" <%= "PENDING".equals(m.getStatus())?"selected":"" %>>PENDING</option>
                                        <option value="IN_PROGRESS" <%= "IN_PROGRESS".equals(m.getStatus())?"selected":"" %>>IN_PROGRESS</option>
                                        <option value="COMPLETED" <%= "COMPLETED".equals(m.getStatus())?"selected":"" %>>COMPLETED</option>
                                        <option value="DELAYED" <%= "DELAYED".equals(m.getStatus())?"selected":"" %>>DELAYED</option>
                                    </select>
                                    <button type="submit" class="btn btn-sm btn-outline-custom">Update</button>
                                </form>
                            </td>
                        </tr>
                    <% } else { %>
                        <tr><td colspan="4" class="text-center text-secondary py-3">No milestones yet.</td></tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</div>
</body>
</html>
