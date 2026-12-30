<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="com.pcia.model.Project" %>
<%@ page import="com.pcia.model.ChangeRequest" %>
<%@ page import="com.pcia.model.Notification" %>
<%@ page import="com.pcia.util.ValidationUtil" %>
<%@ page import="com.pcia.util.CSRFUtil" %>
<%
    Map<String, Integer> stats = (Map<String, Integer>) request.getAttribute("stats");
    if (stats == null) {
        response.sendRedirect(request.getContextPath() + "/dashboard");
        return;
    }
    List<Project> recentProjects = (List<Project>) request.getAttribute("recentProjects");
    List<ChangeRequest> recentChanges = (List<ChangeRequest>) request.getAttribute("recentChanges");
    List<Notification> notifications = (List<Notification>) request.getAttribute("notifications");
    String csrfToken = CSRFUtil.getOrCreateToken(session);
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard | PCIA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
<div class="pcia-layout">
    <%@ include file="includes/sidebar.jsp" %>
    <main class="pcia-main">
        <%@ include file="includes/topbar.jsp" %>
        <div class="container-fluid p-4">

            <% if ("forbidden".equals(request.getParameter("error"))) { %>
                <div class="alert alert-danger">You do not have permission to access that section.</div>
            <% } %>

            <div class="mb-4">
                <h3 class="fw-bold">Welcome to PCIA</h3>
                <p class="text-secondary">Here's a live overview of your project workspace from MySQL.</p>
            </div>

            <div class="row g-4 mb-4">
                <div class="col-md-6 col-xl-3">
                    <div class="pcia-card">
                        <div class="stat-label">Total Projects</div>
                        <div class="stat-value"><%= stats.getOrDefault("totalProjects", 0) %></div>
                        <small class="text-secondary"><%= stats.getOrDefault("activeProjects", 0) %> active</small>
                    </div>
                </div>
                <div class="col-md-6 col-xl-3">
                    <div class="pcia-card">
                        <div class="stat-label">Total Tasks</div>
                        <div class="stat-value"><%= stats.getOrDefault("totalTasks", 0) %></div>
                        <small class="text-secondary"><%= stats.getOrDefault("pendingTasks", 0) %> open · <%= stats.getOrDefault("completedTasks", 0) %> done</small>
                    </div>
                </div>
                <div class="col-md-6 col-xl-3">
                    <div class="pcia-card">
                        <div class="stat-label">Pending Changes</div>
                        <div class="stat-value"><%= stats.getOrDefault("pendingChanges", 0) %></div>
                        <small class="text-secondary">Awaiting review</small>
                    </div>
                </div>
                <div class="col-md-6 col-xl-3">
                    <div class="pcia-card">
                        <div class="stat-label">High / Critical Risks</div>
                        <div class="stat-value"><%= stats.getOrDefault("highRisks", 0) %></div>
                        <small class="text-secondary">Require attention</small>
                    </div>
                </div>
            </div>

            <div class="row g-4 mb-4">
                <div class="col-lg-7">
                    <div class="pcia-card h-100">
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <h5 class="fw-bold mb-0">Recent Projects</h5>
                            <a href="${pageContext.request.contextPath}/projects" class="btn btn-outline-custom btn-sm">View All</a>
                        </div>
                        <div class="table-responsive">
                            <table class="table pcia-table align-middle">
                                <thead>
                                    <tr>
                                        <th>Project</th>
                                        <th>Progress</th>
                                        <th>Status</th>
                                    </tr>
                                </thead>
                                <tbody>
                                <% if (recentProjects != null && !recentProjects.isEmpty()) {
                                       for (Project p : recentProjects) { %>
                                    <tr>
                                        <td>
                                            <a href="${pageContext.request.contextPath}/projects?action=view&amp;id=<%= p.getProjectId() %>" class="text-decoration-none">
                                                <strong><%= ValidationUtil.escapeHtml(p.getProjectName()) %></strong>
                                            </a><br>
                                            <small class="text-secondary"><%= p.getCompletedTasks() %>/<%= p.getTotalTasks() %> tasks</small>
                                        </td>
                                        <td>
                                            <div class="progress"><div class="progress-bar" style="width: <%= p.getProgressPercent() %>%"></div></div>
                                            <small><%= p.getProgressPercent() %>%</small>
                                        </td>
                                        <td><span class="status-badge status-active"><%= ValidationUtil.escapeHtml(p.getStatus()) %></span></td>
                                    </tr>
                                <%     }
                                   } else { %>
                                    <tr><td colspan="3" class="text-secondary text-center py-3">No projects yet. Create your first project!</td></tr>
                                <% } %>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>

                <div class="col-lg-5">
                    <div class="pcia-card h-100">
                        <h5 class="fw-bold mb-3">Recent Change Requests</h5>
                        <% if (recentChanges != null && !recentChanges.isEmpty()) {
                               for (ChangeRequest cr : recentChanges) { %>
                            <div class="mb-3 pb-2 border-bottom">
                                <div class="d-flex justify-content-between">
                                    <strong><%= ValidationUtil.escapeHtml(cr.getTitle()) %></strong>
                                    <span class="status-badge status-pending"><%= ValidationUtil.escapeHtml(cr.getStatus()) %></span>
                                </div>
                                <small class="text-secondary">CR-<%= cr.getChangeId() %> · <%= ValidationUtil.escapeHtml(cr.getProjectName()) %></small>
                            </div>
                        <%     }
                           } else { %>
                            <p class="text-secondary">No change requests submitted yet.</p>
                        <% } %>
                        <div class="mt-3">
                            <a href="${pageContext.request.contextPath}/change-requests" class="btn btn-outline-custom btn-sm">View Change Requests</a>
                        </div>
                    </div>
                </div>
            </div>

            <div class="row g-4">
                <div class="col-lg-6">
                    <div class="pcia-card">
                        <h5 class="fw-bold mb-3">Recent Notifications</h5>
                        <% if (notifications != null && !notifications.isEmpty()) {
                               for (Notification n : notifications) { %>
                            <div class="d-flex justify-content-between align-items-start mb-2 pb-2 border-bottom">
                                <div>
                                    <div class="<%= n.isRead() ? "text-secondary" : "fw-semibold" %>"><%= ValidationUtil.escapeHtml(n.getMessage()) %></div>
                                    <small class="text-secondary"><%= n.getNotificationType() %></small>
                                </div>
                                <% if (!n.isRead()) { %>
                                <form action="${pageContext.request.contextPath}/notifications" method="post" class="ms-2">
                                    <input type="hidden" name="csrfToken" value="<%= csrfToken %>">
                                    <input type="hidden" name="notificationId" value="<%= n.getNotificationId() %>">
                                    <button type="submit" class="btn btn-sm btn-outline-custom">Mark Read</button>
                                </form>
                                <% } %>
                            </div>
                        <%     }
                           } else { %>
                            <p class="text-secondary mb-0">No notifications.</p>
                        <% } %>
                    </div>
                </div>

                <div class="col-lg-6">
                    <div class="pcia-card">
                        <h5 class="fw-bold mb-3">Quick Actions</h5>
                        <div class="d-grid gap-3">
                            <a href="${pageContext.request.contextPath}/create-project.jsp" class="btn btn-primary-custom">+ Create New Project</a>
                            <a href="${pageContext.request.contextPath}/change-requests?action=new" class="btn btn-outline-custom">+ Submit Change Request</a>
                            <a href="${pageContext.request.contextPath}/impact-analysis" class="btn btn-outline-custom">View Impact Analysis</a>
                        </div>
                    </div>
                </div>
            </div>

            <p class="text-secondary text-center mt-4 small">PCIA – Predict. Analyze. Decide.</p>
        </div>
    </main>
</div>
</body>
</html>
