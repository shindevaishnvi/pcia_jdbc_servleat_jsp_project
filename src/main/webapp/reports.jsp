<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="com.pcia.model.Project" %>
<%@ page import="com.pcia.model.Risk" %>
<%@ page import="com.pcia.model.ImpactAnalysis" %>
<%@ page import="com.pcia.util.ValidationUtil" %>
<%
    Map<String, Integer> stats = (Map<String, Integer>) request.getAttribute("stats");
    if (stats == null) {
        response.sendRedirect(request.getContextPath() + "/reports");
        return;
    }
    List<Project> projects = (List<Project>) request.getAttribute("projects");
    List<Risk> risks = (List<Risk>) request.getAttribute("risks");
    List<ImpactAnalysis> analyses = (List<ImpactAnalysis>) request.getAttribute("analyses");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Reports | PCIA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<div class="pcia-layout">
    <%@ include file="includes/sidebar.jsp" %>
    <main class="pcia-main">
        <%@ include file="includes/topbar.jsp" %>
        <div class="container-fluid p-4">
            <h3 class="fw-bold mb-4">Project &amp; Impact Reports</h3>
            <div class="row g-3 mb-4">
                <div class="col-md-3"><div class="pcia-card"><div class="stat-label">Projects</div><div class="stat-value"><%= stats.get("totalProjects") %></div></div></div>
                <div class="col-md-3"><div class="pcia-card"><div class="stat-label">Tasks</div><div class="stat-value"><%= stats.get("totalTasks") %></div></div></div>
                <div class="col-md-3"><div class="pcia-card"><div class="stat-label">Pending Changes</div><div class="stat-value"><%= stats.get("pendingChanges") %></div></div></div>
                <div class="col-md-3"><div class="pcia-card"><div class="stat-label">High Risks</div><div class="stat-value"><%= stats.get("highRisks") %></div></div></div>
            </div>
            <div class="pcia-card mb-4">
                <h5 class="fw-bold mb-3">Project Summary</h5>
                <table class="table pcia-table table-sm">
                    <thead><tr><th>Project</th><th>Status</th><th>Tasks Done</th><th>Progress</th><th>Budget (Rs.)</th></tr></thead>
                    <tbody>
                    <% for (Project p : projects) { %>
                        <tr>
                            <td><%= ValidationUtil.escapeHtml(p.getProjectName()) %></td>
                            <td><%= p.getStatus() %></td>
                            <td><%= p.getCompletedTasks() %>/<%= p.getTotalTasks() %></td>
                            <td><%= p.getProgressPercent() %>%</td>
                            <td><%= p.getBudget() %></td>
                        </tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
            <div class="pcia-card">
                <h5 class="fw-bold mb-3">Impact Analysis &amp; Risk Summary</h5>
                <table class="table pcia-table table-sm">
                    <thead><tr><th>Change</th><th>Affected Tasks</th><th>Delay</th><th>Est. Cost (Rs.)</th><th>Risk Level</th></tr></thead>
                    <tbody>
                    <% if (analyses != null && !analyses.isEmpty()) for (ImpactAnalysis ia : analyses) { %>
                        <tr>
                            <td><%= ValidationUtil.escapeHtml(ia.getChangeTitle()) %></td>
                            <td><%= ia.getTotalAffectedTasks() %></td>
                            <td><%= ia.getEstimatedDelayDays() %>d</td>
                            <td><%= ia.getEstimatedCost() %></td>
                            <td><%= ia.getRiskLevel() %></td>
                        </tr>
                    <% } else { %>
                        <tr><td colspan="5" class="text-secondary">No analyses recorded yet.</td></tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</div>
</body>
</html>
