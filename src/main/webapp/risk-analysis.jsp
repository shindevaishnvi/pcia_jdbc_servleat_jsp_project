<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.pcia.model.Risk" %>
<%@ page import="com.pcia.model.Project" %>
<%@ page import="com.pcia.util.CSRFUtil" %>
<%@ page import="com.pcia.util.ValidationUtil" %>
<%
    List<Risk> risks = (List<Risk>) request.getAttribute("risks");
    if (risks == null) {
        response.sendRedirect(request.getContextPath() + "/risks");
        return;
    }
    List<Project> projects = (List<Project>) request.getAttribute("projects");
    String csrf = CSRFUtil.getOrCreateToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Risk Analysis | PCIA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<div class="pcia-layout">
    <%@ include file="includes/sidebar.jsp" %>
    <main class="pcia-main">
        <%@ include file="includes/topbar.jsp" %>
        <div class="container-fluid p-4">
            <h3 class="fw-bold mb-4">Risk Analysis</h3>
            <div class="pcia-card mb-4">
                <h5 class="fw-bold mb-3">Log Risk</h5>
                <form action="${pageContext.request.contextPath}/risks" method="post" class="row g-2 align-items-end">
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
                        <label class="form-label">Risk Title</label>
                        <input type="text" name="riskTitle" class="form-control" required>
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Probability (1-5)</label>
                        <input type="number" min="1" max="5" name="probability" class="form-control" value="3">
                    </div>
                    <div class="col-md-2">
                        <label class="form-label">Impact (1-5)</label>
                        <input type="number" min="1" max="5" name="impactScore" class="form-control" value="3">
                    </div>
                    <div class="col-md-2">
                        <button type="submit" class="btn btn-primary-custom w-100">Add Risk</button>
                    </div>
                </form>
            </div>
            <div class="pcia-card">
                <table class="table pcia-table align-middle">
                    <thead><tr><th>Risk</th><th>Project</th><th>Prob × Impact</th><th>Score</th><th>Level</th><th>Mitigation</th></tr></thead>
                    <tbody>
                    <% if (!risks.isEmpty()) for (Risk r : risks) { %>
                        <tr>
                            <td><strong><%= ValidationUtil.escapeHtml(r.getRiskTitle()) %></strong></td>
                            <td><%= ValidationUtil.escapeHtml(r.getProjectName()) %></td>
                            <td><%= r.getProbability() %> × <%= r.getImpactScore() %></td>
                            <td><strong><%= r.getRiskScore() %></strong>/25</td>
                            <td><span class="status-badge status-pending"><%= r.getRiskLevel() %></span></td>
                            <td><small><%= ValidationUtil.escapeHtml(r.getMitigationPlan()) %></small></td>
                        </tr>
                    <% } else { %>
                        <tr><td colspan="6" class="text-center text-secondary py-3">No risks recorded yet.</td></tr>
                    <% } %>
                    </tbody>
                </table>
            </div>
        </div>
    </main>
</div>
</body>
</html>
