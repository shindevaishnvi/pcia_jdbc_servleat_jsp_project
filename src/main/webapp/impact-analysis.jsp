<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.pcia.model.ImpactAnalysis" %>
<%@ page import="com.pcia.model.AffectedTask" %>
<%@ page import="com.pcia.model.ChangeRequest" %>
<%@ page import="com.pcia.model.Recommendation" %>
<%@ page import="com.pcia.util.CSRFUtil" %>
<%@ page import="com.pcia.util.ValidationUtil" %>
<%
    List<ImpactAnalysis> analyses = (List<ImpactAnalysis>) request.getAttribute("analyses");
    if (analyses == null) {
        response.sendRedirect(request.getContextPath() + "/impact-analysis");
        return;
    }
    List<ChangeRequest> changeRequests = (List<ChangeRequest>) request.getAttribute("changeRequests");
    List<AffectedTask> affectedTasks = (List<AffectedTask>) request.getAttribute("affectedTasks");
    List<Recommendation> recommendations = (List<Recommendation>) request.getAttribute("recommendations");
    String csrf = CSRFUtil.getOrCreateToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Impact Analysis | PCIA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<div class="pcia-layout">
    <%@ include file="includes/sidebar.jsp" %>
    <main class="pcia-main">
        <%@ include file="includes/topbar.jsp" %>
        <div class="container-fluid p-4">
            <h3 class="fw-bold mb-1">Impact Analysis Engine</h3>
            <p class="text-secondary mb-4">BFS downstream propagation, effort/cost estimation, and explainable risk recommendations.</p>
            <% if ("analyzed".equals(request.getParameter("success"))) { %>
                <div class="alert alert-success">Impact analysis completed and saved to MySQL!</div>
            <% } %>
            <div class="pcia-card mb-4">
                <form action="${pageContext.request.contextPath}/impact-analysis" method="post" class="row g-2 align-items-end">
                    <input type="hidden" name="csrfToken" value="<%= csrf %>">
                    <div class="col-md-9">
                        <label class="form-label">Select Change Request to Analyze</label>
                        <select name="changeId" class="form-select" required>
                            <% if (changeRequests != null) for (ChangeRequest cr : changeRequests) { %>
                                <option value="<%= cr.getChangeId() %>">CR-<%= cr.getChangeId() %> — <%= ValidationUtil.escapeHtml(cr.getTitle()) %> (<%= ValidationUtil.escapeHtml(cr.getProjectName()) %>)</option>
                            <% } %>
                        </select>
                    </div>
                    <div class="col-md-3">
                        <button type="submit" class="btn btn-primary-custom w-100">Run Impact Analysis</button>
                    </div>
                </form>
            </div>

            <div class="row g-4">
                <div class="col-lg-7">
                    <div class="pcia-card">
                        <h5 class="fw-bold mb-3">Saved Analyses (<%= analyses.size() %>)</h5>
                        <table class="table pcia-table table-sm align-middle">
                            <thead><tr><th>Change</th><th>Tasks</th><th>Delay</th><th>Cost (Rs.)</th><th>Risk</th><th></th></tr></thead>
                            <tbody>
                            <% if (!analyses.isEmpty()) for (ImpactAnalysis ia : analyses) { %>
                                <tr>
                                    <td><strong><%= ValidationUtil.escapeHtml(ia.getChangeTitle()) %></strong><br><small class="text-secondary"><%= ValidationUtil.escapeHtml(ia.getProjectName()) %></small></td>
                                    <td><%= ia.getTotalAffectedTasks() %></td>
                                    <td><%= ia.getEstimatedDelayDays() %>d</td>
                                    <td><%= ia.getEstimatedCost() %></td>
                                    <td><span class="status-badge status-pending"><%= ia.getRiskLevel() %></span></td>
                                    <td><a href="${pageContext.request.contextPath}/impact-analysis?analysisId=<%= ia.getAnalysisId() %>" class="btn btn-sm btn-outline-custom">View</a></td>
                                </tr>
                            <% } else { %>
                                <tr><td colspan="6" class="text-secondary">No analyses run yet.</td></tr>
                            <% } %>
                            </tbody>
                        </table>
                    </div>
                </div>
                <div class="col-lg-5">
                    <div class="pcia-card mb-4">
                        <h5 class="fw-bold mb-3">Affected Tasks (Selected Analysis)</h5>
                        <table class="table pcia-table table-sm">
                            <thead><tr><th>Task</th><th>Type</th><th>+Hrs</th><th>Owner</th></tr></thead>
                            <tbody>
                            <% if (affectedTasks != null && !affectedTasks.isEmpty()) for (AffectedTask at : affectedTasks) { %>
                                <tr>
                                    <td><%= ValidationUtil.escapeHtml(at.getTaskName()) %></td>
                                    <td><%= at.getImpactType() %></td>
                                    <td><%= at.getAdditionalHours() %>h</td>
                                    <td><%= at.getDeveloperName() != null ? ValidationUtil.escapeHtml(at.getDeveloperName()) : "-" %></td>
                                </tr>
                            <% } else { %>
                                <tr><td colspan="4" class="text-secondary">Select an analysis to view affected tasks.</td></tr>
                            <% } %>
                            </tbody>
                        </table>
                    </div>
                    <div class="pcia-card">
                        <h5 class="fw-bold mb-3">Recommendations</h5>
                        <% if (recommendations != null && !recommendations.isEmpty()) {
                               for (Recommendation r : recommendations) { %>
                            <p class="small mb-2 pb-2 border-bottom"><%= ValidationUtil.escapeHtml(r.getRecommendationText()) %></p>
                        <%     }
                           } else { %>
                            <p class="text-secondary small mb-0">Recommendations will appear after running an analysis.</p>
                        <% } %>
                    </div>
                </div>
            </div>
        </div>
    </main>
</div>
</body>
</html>
