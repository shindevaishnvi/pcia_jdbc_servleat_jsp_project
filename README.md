# PCIA – Project Change Impact Analyzer

**Predict. Analyze. Decide.**

PCIA is a full-stack Java web application built without JavaScript using **Java 17**, **Jakarta Servlets**, **JDBC**, **JSP**, **HTML5**, **CSS3**, **Bootstrap 5 CSS**, **MySQL 8**, and **Apache Tomcat 10.1**.

## Architecture

```
Browser (HTML5 + CSS3 + Bootstrap 5 CSS, ZERO JS)
        │
        ▼
AuthFilter (com.pcia.filter.AuthFilter)
  - Session check, Security headers, CSRF token init, Admin RBAC
        │
        ▼
Controllers (com.pcia.controller.*Servlet)
  - /register, /login, /logout, /forgot-password, /dashboard
  - /projects, /team, /tasks, /milestones, /change-requests
  - /approvals, /dependencies, /impact-analysis, /risks
  - /simulator, /decision-comparison, /reports, /notifications, /profile, /admin
        │
        ▼
Services & Algorithms (com.pcia.service.*, com.pcia.algorithm.*)
  - RegistrationService (transactional company + admin signup)
  - AuthService (BCrypt password verification & reset)
  - ImpactAnalysisService (BFS downstream impact, delay/cost/risk scoring)
  - DependencyGraph (DFS cycle detection, BFS downstream, Kahn topological sort)
        │
        ▼
DAOs (com.pcia.dao.*DAO) — PreparedStatement + Company Data Isolation
        │
        ▼
MySQL 8 (pcia_db — 25 InnoDB tables, 37 foreign keys, 9 CHECK constraints)
```

## Security Highlights
- **Zero JavaScript** anywhere in the UI.
- **BCrypt** password hashing (`PasswordUtil`).
- **Session Fixation Protection**: `LoginServlet` invalidates the old session and issues a new one upon login.
- **CSRF Protection**: `CSRFUtil` stores a cryptographically random token in the session and validates every POST request.
- **Company-Level Data Isolation**: Every query filters by `company_id` from the authenticated session, never from request parameters.
- **Role-Based Access Control (RBAC)**: Enforced in `AuthFilter` and Servlets (`SUPER_ADMIN`, `COMPANY_ADMIN`, `PROJECT_MANAGER`, `DEVELOPER`, `CLIENT`).
- **SQL Injection Prevention**: 100% `PreparedStatement`.
- **XSS Prevention**: `ValidationUtil.escapeHtml(...)` on all dynamic JSP output.
- **Audit Logging**: `AuditLogger` records security and business events to `audit_logs`.

## Running in Eclipse + Tomcat 10.1
1. Ensure MySQL 8 is running with `pcia_db` loaded and credentials in `DBConnection.java` match your local setup.
2. Open Eclipse → Import/Refresh `pcia-project` (Maven → Update Project).
3. Right-click `pcia-project` → **Run As → Run on Server** → select **Tomcat v10.1 Server**.
4. Open `http://localhost:8080/pcia/login.jsp` (or register a new company at `/register.jsp`).
5. Existing working registration (`POST /register`) is fully preserved.

## Modules Completed
1. Authentication (`/login`, `/logout`, `/forgot-password`, `/register`)
2. Dashboard (`/dashboard`) — live MySQL stats, projects, changes, notifications
3. Project Management (`/projects`) — create, view, update, member assignment, progress
4. Team Management (`/team`) — add members, directory, role assignment
5. Task Management (`/tasks`) — create, assign, status/actual hours updates, `task_updates` log
6. Milestone Management (`/milestones`) — create, view, status tracking
7. Change Requests (`/change-requests`) — submit & link to affected tasks
8. Approvals (`/approvals`) — pending queue, approve/reject with comments & history
9. Task Dependencies (`/dependencies`) — add/remove with DFS cycle detection & self-dependency check
10. Impact Analysis (`/impact-analysis`) — BFS downstream traversal, cost/delay/risk scoring, recommendations
11. Risk Analysis (`/risks`) — probability × impact scoring (`CHECK` constraint safe 1–5)
12. Scenario Simulator (`/simulator`) — what-if simulations isolated from live project data
13. Decision Comparison (`/decision-comparison`) — side-by-side comparison with recommended option
14. Reports (`/reports`) — portfolio, impact, and risk summary
15. Notifications (`/notifications`) — real DB notifications + mark as read
16. Administration (`/admin`) — user role/status management + audit log viewer
