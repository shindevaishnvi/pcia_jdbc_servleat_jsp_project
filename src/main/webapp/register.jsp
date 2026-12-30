
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Register | PCIA</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">

    <style>
        body {
            background: linear-gradient(135deg, #0b1020, #171332, #24134a);
            min-height: 100vh;
            font-family: Arial, sans-serif;
            color: white;
        }

        .register-container {
            max-width: 850px;
            margin: 45px auto;
            padding: 35px;
            background: rgba(255,255,255,0.07);
            border: 1px solid rgba(255,255,255,0.12);
            border-radius: 18px;
            box-shadow: 0 15px 45px rgba(0,0,0,0.3);
        }

        .brand {
            color: #a78bfa;
            font-size: 28px;
            font-weight: bold;
        }

        .subtitle {
            color: #b8b8ce;
        }

        .section-title {
            color: #c4b5fd;
            font-size: 18px;
            font-weight: bold;
            margin: 25px 0 15px;
        }

        .form-label {
            color: #e5e7eb;
        }

        .form-control, .form-select {
            background: #171b31;
            border: 1px solid #414563;
            color: white;
            padding: 11px;
        }

        .form-control:focus, .form-select:focus {
            background: #171b31;
            color: white;
            border-color: #a78bfa;
            box-shadow: 0 0 0 0.2rem rgba(167,139,250,0.15);
        }

        .form-control::placeholder {
            color: #9297ad;
        }

        .form-select option {
            background: #171b31;
            color: white;
        }

        .btn-register {
            background: linear-gradient(90deg, #7c3aed, #9333ea);
            color: white;
            border: none;
            padding: 13px;
            font-weight: bold;
            border-radius: 8px;
        }

        .btn-register:hover {
            background: linear-gradient(90deg, #6d28d9, #7e22ce);
            color: white;
        }

        .login-link {
            color: #c4b5fd;
            text-decoration: none;
        }

        .login-link:hover {
            color: white;
        }

        .error-message {
            color: #fca5a5;
        }

        @media(max-width: 576px) {
            .register-container {
                margin: 15px;
                padding: 22px;
            }
        }
    </style>
</head>

<body>

<div class="container">

    <div class="register-container">

        <div class="text-center mb-4">
            <div class="brand">PCIA</div>
            <h2 class="mt-2">Create Your Account</h2>
            <p class="subtitle">
                Start managing project changes intelligently.
            </p>
        </div>

        <% if (request.getAttribute("errorMessage") != null) { %>
            <div class="alert alert-danger">
                <%= request.getAttribute("errorMessage") %>
            </div>
        <% } %>

        <form action="${pageContext.request.contextPath}/register"
              method="post">

            <div class="section-title">Company Information</div>

            <div class="row g-3">

                <div class="col-md-6">
                    <label class="form-label">Company Name</label>
                    <input type="text" name="companyName"
                           class="form-control"
                           placeholder="Enter company name" required>
                </div>

                <div class="col-md-6">
                    <label class="form-label">Company Email</label>
                    <input type="email" name="companyEmail"
                           class="form-control"
                           placeholder="company@example.com" required>
                </div>

                <div class="col-md-12">
                    <label class="form-label">Company Size</label>
                    <select name="companySize" class="form-select" required>
                        <option value="">Select company size</option>
                        <option value="1-10">1-10 Employees</option>
                        <option value="11-50">11-50 Employees</option>
                        <option value="51-200">51-200 Employees</option>
                        <option value="201-500">201-500 Employees</option>
                        <option value="500+">500+ Employees</option>
                    </select>
                </div>

            </div>

            <div class="section-title">Administrator Information</div>

            <div class="row g-3">

                <div class="col-md-6">
                    <label class="form-label">Full Name</label>
                    <input type="text" name="fullName"
                           class="form-control"
                           placeholder="Enter your full name" required>
                </div>

                <div class="col-md-6">
                    <label class="form-label">Email Address</label>
                    <input type="email" name="email"
                           class="form-control"
                           placeholder="you@example.com" required>
                </div>

                <div class="col-md-6">
                    <label class="form-label">Password</label>
                    <input type="password" name="password"
                           class="form-control"
                           placeholder="Minimum 8 characters"
                           minlength="8" required>
                </div>

                <div class="col-md-6">
                    <label class="form-label">Confirm Password</label>
                    <input type="password" name="confirmPassword"
                           class="form-control"
                           placeholder="Re-enter password" required>
                </div>

            </div>

            <div class="d-grid mt-4">
                <button type="submit" class="btn btn-register">
                    Create Account
                </button>
            </div>

        </form>

        <div class="text-center mt-4">
            <span class="subtitle">Already have an account?</span>
            <a href="login.jsp" class="login-link">Login</a>
        </div>

    </div>

</div>

</body>
</html>
