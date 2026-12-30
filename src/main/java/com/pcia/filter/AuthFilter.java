package com.pcia.filter;

import java.io.IOException;
import java.util.Set;

import com.pcia.model.User;
import com.pcia.util.CSRFUtil;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebFilter("/*")
public class AuthFilter implements Filter {

    private static final Set<String> PUBLIC_PATHS = Set.of(
            "/", "/index.jsp", "/about.jsp", "/features.jsp", "/contact.jsp",
            "/login.jsp", "/register.jsp", "/forgot-password.jsp",
            "/login", "/register", "/forgot-password", "/logout", "/test"
    );

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        // Basic security headers
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "SAMEORIGIN");
        response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");

        String contextPath = request.getContextPath();
        String uri = request.getRequestURI();
        String path = uri.substring(contextPath.length());

        // Static assets
        if (path.startsWith("/css/") || path.startsWith("/images/") || path.startsWith("/META-INF/")) {
            chain.doFilter(req, res);
            return;
        }

        // Public pages & endpoints
        if (PUBLIC_PATHS.contains(path)) {
            HttpSession session = request.getSession(false);
            if (session != null) {
                CSRFUtil.getOrCreateToken(session);
            }
            chain.doFilter(req, res);
            return;
        }

        // Require authenticated session
        HttpSession session = request.getSession(false);
        User currentUser = session != null ? (User) session.getAttribute("user") : null;
        if (currentUser == null) {
            response.sendRedirect(contextPath + "/login.jsp?error=auth");
            return;
        }

        // Ensure CSRF token exists
        CSRFUtil.getOrCreateToken(session);

        // Enforce role check for admin page/actions
        if (path.equals("/admin.jsp") || path.startsWith("/admin")) {
            String role = currentUser.getRole();
            if (!"SUPER_ADMIN".equalsIgnoreCase(role) && !"COMPANY_ADMIN".equalsIgnoreCase(role)) {
                response.sendRedirect(contextPath + "/dashboard?error=forbidden");
                return;
            }
        }

        chain.doFilter(req, res);
    }
}
