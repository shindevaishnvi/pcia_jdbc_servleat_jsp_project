<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login | PCIA</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

    <style>
        body {
            min-height: 100vh;
            background: linear-gradient(135deg, #111827, #211d43);
        }

        .login-wrapper {
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 30px 15px;
        }

        .login-card {
            width: 100%;
            max-width: 450px;
            padding: 38px;
            background: #171f32;
            border: 1px solid #303b52;
            border-radius: 16px;
            box-shadow: 0 20px 50px rgba(0,0,0,.25);
        }

        .login-logo {
            color: #a78bfa;
        }

        .login-card .form-control {
            background: #111827;
            border: 1px solid #39445b;
            color: white;
            padding: 12px;
        }

        .login-card .form-control::placeholder {
            color: #8791a5;
        }

        .login-card .form-control:focus {
            background: #111827;
            color: white;
            border-color: #8b5cf6;
            box-shadow: none;
        }

        .login-link {
            color: #a78bfa;
            text-decoration: none;
        }

        .login-link:hover {
            color: #c4b5fd;
        }
    </style>
</head>

<body>

<div class="login-wrapper">

    <div class="login-card">

        <div class="text-center mb-4">

            <a href="index.jsp" class="text-decoration-none">
                <h2 class="fw-bold login-logo">PCIA</h2>
            </a>

            <h4 class="text-white fw-bold mt-3">Welcome Back!</h4>

            <p class="text-secondary">
                Sign in to continue to your workspace.
            </p>

        </div>

        <% if ("true".equals(request.getParameter("registered"))) { %>
            <div class="alert alert-success">
                Registration successful! You can now sign in.
            </div>
        <% } %>
        <% if ("true".equals(request.getParameter("logout"))) { %>
            <div class="alert alert-info">
                You have been signed out securely.
            </div>
        <% } %>
        <% if ("auth".equals(request.getParameter("error"))) { %>
            <div class="alert alert-warning">
                Please sign in to access your workspace.
            </div>
        <% } %>
        <% if (request.getAttribute("errorMessage") != null) { %>
            <div class="alert alert-danger">
                <%= com.pcia.util.ValidationUtil.escapeHtml((String) request.getAttribute("errorMessage")) %>
            </div>
        <% } %>

        <form action="${pageContext.request.contextPath}/login" method="post">

            <div class="mb-3">
                <label class="form-label text-white">Email Address</label>

                <input type="email"
                       name="email"
                       class="form-control"
                       placeholder="Enter your registered email"
                       required>
            </div>

            <div class="mb-3">

                <div class="d-flex justify-content-between">
                    <label class="form-label text-white">Password</label>

                    <a href="forgot-password.jsp" class="login-link small">
                        Forgot Password?
                    </a>
                </div>

                <input type="password"
                       name="password"
                       class="form-control"
                       placeholder="Enter your password"
                       required>

            </div>

            <div class="d-flex justify-content-between align-items-center mb-4">

                <div class="form-check">
                    <input class="form-check-input"
                           type="checkbox"
                           id="rememberMe"
                           name="rememberMe">

                    <label class="form-check-label text-secondary"
                           for="rememberMe">
                        Remember me
                    </label>
                </div>

            </div>

            <button type="submit"
                    class="btn btn-primary-custom w-100 py-2 fw-semibold"
                    style="background: linear-gradient(135deg, #7c3aed, #6d28d9); border: none; color: #ffffff; font-size: 1rem;">
                Sign In
            </button>

        </form>

        <div class="text-center mt-4">

            <p class="text-secondary mb-2">
                Don't have an account?
                <a href="register.jsp" class="login-link fw-semibold">
                    Create Account
                </a>
            </p>

            <a href="index.jsp" class="text-secondary text-decoration-none small">
                ← Back to Home
            </a>

        </div>

        <hr class="border-secondary my-4">

        <p class="text-secondary text-center small mb-0">
            PCIA – Predict. Analyze. Decide.
        </p>

    </div>

</div>

</body>
</html>
