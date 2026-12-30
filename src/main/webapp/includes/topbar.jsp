<%@ page import="com.pcia.model.User" %>
<%@ page import="com.pcia.model.Company" %>
<%
    User _tbUser = (User) session.getAttribute("user");
    Company _tbCompany = (Company) session.getAttribute("company");
    String _tbName = _tbUser != null ? _tbUser.getFullName() : "Workspace User";
    String _tbRole = _tbUser != null ? _tbUser.getRole().replace('_', ' ') : "Member";
    String _tbCompanyName = _tbCompany != null ? _tbCompany.getCompanyName() : "PCIA Workspace";
    String _tbInitial = (!_tbName.isEmpty()) ? _tbName.substring(0, 1).toUpperCase() : "U";
%>
<header class="pcia-topbar">

    <div>
        <h5 class="page-title"><%= com.pcia.util.ValidationUtil.escapeHtml(_tbCompanyName) %></h5>
        <p class="page-subtitle">
            Manage projects, track changes and analyze impact.
        </p>
    </div>

    <div class="d-flex align-items-center gap-3">

        <div class="text-end">
            <div class="fw-semibold"><%= com.pcia.util.ValidationUtil.escapeHtml(_tbName) %></div>
            <small class="text-secondary"><%= com.pcia.util.ValidationUtil.escapeHtml(_tbRole) %></small>
        </div>

        <div class="rounded-circle d-flex align-items-center justify-content-center"
             style="width: 42px; height: 42px; background: #292044; color: #ffffff; font-weight: 600;">
            <%= _tbInitial %>
        </div>

    </div>

</header>
