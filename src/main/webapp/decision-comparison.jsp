<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.pcia.model.SimulationResult" %>
<%@ page import="com.pcia.util.ValidationUtil" %>
<%
    List<SimulationResult> results = (List<SimulationResult>) request.getAttribute("results");
    if (results == null) {
        response.sendRedirect(request.getContextPath() + "/decision-comparison");
        return;
    }
    SimulationResult best = (SimulationResult) request.getAttribute("recommendedScenario");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Decision Comparison | PCIA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<div class="pcia-layout">
    <%@ include file="includes/sidebar.jsp" %>
    <main class="pcia-main">
        <%@ include file="includes/topbar.jsp" %>
        <div class="container-fluid p-4">
            <h3 class="fw-bold mb-4">Decision Comparison</h3>
            <% if (best != null) { %>
                <div class="alert alert-success">
                    <strong>Recommended Scenario:</strong> <%= ValidationUtil.escapeHtml(best.getScenarioName()) %>
                    (Delay: +<%= best.getPredictedDelayDays() %>d, Cost: Rs. <%= best.getPredictedCost() %>, Risk: <%= best.getRiskScore() %>/25)
                </div>
            <% } %>
            <div class="pcia-card">
                <table class="table pcia-table align-middle">
                    <thead><tr><th>Scenario</th><th>Project</th><th>Delay</th><th>Cost (Rs.)</th><th>Risk</th><th>Explanation</th></tr></thead>
                    <tbody>
                    <% if (!results.isEmpty()) for (SimulationResult r : results) { %>
                        <tr>
                            <td><strong><%= ValidationUtil.escapeHtml(r.getScenarioName()) %></strong></td>
                            <td><%= ValidationUtil.escapeHtml(r.getProjectName()) %></td>
                            <td>+<%= r.getPredictedDelayDays() %>d</td>
                            <td><%= r.getPredictedCost() %></td>
                            <td><%= r.getRiskScore() %>/25</td>
                            <td><small><%= ValidationUtil.escapeHtml(r.getResultSummary()) %></small></td>
                        </tr>
                    <% } else { %>
                        <tr><td colspan="6" class="text-center text-secondary py-3">Run scenarios in the Simulator to compare them here.</td></tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</div>
</body>
</html>
