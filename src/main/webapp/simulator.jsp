<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.pcia.model.Project" %>
<%@ page import="com.pcia.model.Task" %>
<%@ page import="com.pcia.model.SimulationResult" %>
<%@ page import="com.pcia.util.CSRFUtil" %>
<%@ page import="com.pcia.util.ValidationUtil" %>
<%
    List<SimulationResult> simulations = (List<SimulationResult>) request.getAttribute("simulations");
    if (simulations == null) {
        response.sendRedirect(request.getContextPath() + "/simulator");
        return;
    }
    List<Project> projects = (List<Project>) request.getAttribute("projects");
    List<Task> tasks = (List<Task>) request.getAttribute("tasks");
    String csrf = CSRFUtil.getOrCreateToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Scenario Simulator | PCIA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<div class="pcia-layout">
    <%@ include file="includes/sidebar.jsp" %>
    <main class="pcia-main">
        <%@ include file="includes/topbar.jsp" %>
        <div class="container-fluid p-4">
            <h3 class="fw-bold mb-1">What-If Scenario Simulator</h3>
            <p class="text-secondary mb-4">Simulations are saved separately and never modify original project data.</p>
            <% if ("simulated".equals(request.getParameter("success"))) { %>
                <div class="alert alert-success">Scenario simulated and saved!</div>
            <% } %>
            <div class="pcia-card mb-4">
                <form action="${pageContext.request.contextPath}/simulator" method="post" class="row g-2 align-items-end">
                    <input type="hidden" name="csrfToken" value="<%= csrf %>">
                    <div class="col-md-3">
                        <label class="form-label">Project</label>
                        <select name="projectId" class="form-select" required>
                            <% for (Project p : projects) { %>
                                <option value="<%= p.getProjectId() %>"><%= ValidationUtil.escapeHtml(p.getProjectName()) %></option>
                            <% } %>
                        </select>
                    </div>
                    <div class="col-md-3">
                        <label class="form-label">Scenario Name *</label>
                        <input type="text" name="scenarioName" class="form-control" placeholder="e.g. Add 16h Scope Buffer" required>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Target Task</label>
                        <select name="taskId" class="form-select">
                            <option value="0">Optional</option>
                            <% if (tasks != null) for (Task t : tasks) { %>
                                <option value="<%= t.getTaskId() %>"><%= ValidationUtil.escapeHtml(t.getTaskName()) %></option>
                            <% } %>
                        </select>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Proposed Hours</label>
                        <input type="number" step="0.5" min="0" name="proposedHours" class="form-control" value="24">
                    </div>
                    <div class="col-md-2">
                        <button type="submit" class="btn btn-primary-custom w-100">Run Simulation</button>
                    </div>
                </form>
            </div>
            <div class="pcia-card">
                <h5 class="fw-bold mb-3">Simulation Results</h5>
                <table class="table pcia-table align-middle">
                    <thead><tr><th>Scenario</th><th>Project</th><th>Delay</th><th>Cost (Rs.)</th><th>Risk Score</th><th>Summary</th></tr></thead>
                    <tbody>
                    <% if (!simulations.isEmpty()) for (SimulationResult s : simulations) { %>
                        <tr>
                            <td><strong><%= ValidationUtil.escapeHtml(s.getScenarioName()) %></strong></td>
                            <td><%= ValidationUtil.escapeHtml(s.getProjectName()) %></td>
                            <td>+<%= s.getPredictedDelayDays() %>d</td>
                            <td><%= s.getPredictedCost() %></td>
                            <td><%= s.getRiskScore() %>/25</td>
                            <td><small><%= ValidationUtil.escapeHtml(s.getResultSummary()) %></small></td>
                        </tr>
                    <% } else { %>
                        <tr><td colspan="6" class="text-center text-secondary py-3">No simulations run yet.</td></tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</div>
</body>
</html>
