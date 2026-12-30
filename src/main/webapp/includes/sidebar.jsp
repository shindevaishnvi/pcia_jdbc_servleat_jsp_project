<aside class="pcia-sidebar">

    <div class="pcia-logo">
        PCIA<span>.</span>
    </div>

    <div class="sidebar-heading">Main Menu</div>

    <a href="${pageContext.request.contextPath}/dashboard"
       class="sidebar-link">Dashboard</a>

    <a href="${pageContext.request.contextPath}/projects"
       class="sidebar-link">Projects</a>

    <a href="${pageContext.request.contextPath}/team"
       class="sidebar-link">Team Members</a>

    <a href="${pageContext.request.contextPath}/tasks"
       class="sidebar-link">Tasks</a>

    <a href="${pageContext.request.contextPath}/milestones"
       class="sidebar-link">Milestones</a>

    <div class="sidebar-heading">Change Management</div>

    <a href="${pageContext.request.contextPath}/change-requests"
       class="sidebar-link">Change Requests</a>

    <a href="${pageContext.request.contextPath}/approvals"
       class="sidebar-link">Approvals</a>

    <a href="${pageContext.request.contextPath}/dependencies"
       class="sidebar-link">Dependency Map</a>

    <div class="sidebar-heading">Intelligence</div>

    <a href="${pageContext.request.contextPath}/impact-analysis"
       class="sidebar-link">Impact Analysis</a>

    <a href="${pageContext.request.contextPath}/risks"
       class="sidebar-link">Risk Analysis</a>

    <a href="${pageContext.request.contextPath}/simulator"
       class="sidebar-link">Simulator</a>

    <a href="${pageContext.request.contextPath}/decision-comparison"
       class="sidebar-link">Decision Comparison</a>

    <div class="sidebar-heading">Workspace</div>

    <a href="${pageContext.request.contextPath}/reports"
       class="sidebar-link">Reports</a>

    <a href="${pageContext.request.contextPath}/profile"
       class="sidebar-link">My Profile</a>

    <% if ("SUPER_ADMIN".equalsIgnoreCase((String) session.getAttribute("userRole"))
           || "COMPANY_ADMIN".equalsIgnoreCase((String) session.getAttribute("userRole"))) { %>
    <a href="${pageContext.request.contextPath}/admin"
       class="sidebar-link">Administration</a>
    <% } %>

    <a href="${pageContext.request.contextPath}/logout"
       class="sidebar-link text-danger mt-2">Sign Out</a>

</aside>
