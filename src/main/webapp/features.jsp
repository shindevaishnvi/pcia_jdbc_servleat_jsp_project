
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Features | PCIA</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

    <style>
        .public-navbar {
            background: #111827;
            border-bottom: 1px solid #293247;
        }

        .features-hero {
            padding: 85px 20px;
            text-align: center;
            background: linear-gradient(135deg, #111827, #25204b);
        }

        .features-section {
            padding: 65px 20px;
        }

        .feature-card {
            background: #171f32;
            border: 1px solid #303b52;
            border-radius: 14px;
            padding: 28px;
            height: 100%;
            transition: transform 0.2s ease, border-color 0.2s ease;
        }

        .feature-card:hover {
            transform: translateY(-5px);
            border-color: #8b5cf6;
        }

        .feature-icon {
            font-size: 34px;
            margin-bottom: 18px;
        }

        .feature-highlight {
            color: #a78bfa;
        }

        .public-footer {
            background: #111827;
            border-top: 1px solid #293247;
            padding: 25px;
            text-align: center;
        }

        .feature-number {
            color: #a78bfa;
            font-size: 13px;
            font-weight: 700;
            letter-spacing: 1px;
        }
    </style>
</head>

<body>

<!-- NAVBAR -->
<nav class="navbar navbar-dark public-navbar py-3">
    <div class="container">

        <a class="navbar-brand fw-bold fs-4" href="index.jsp">
            <span class="feature-highlight">PC</span>IA
        </a>

        <div class="ms-auto d-flex gap-3 align-items-center flex-wrap">
            <a href="index.jsp" class="text-white text-decoration-none">Home</a>
            <a href="features.jsp" class="feature-highlight text-decoration-none">Features</a>
            <a href="about.jsp" class="text-white text-decoration-none">About</a>
            <a href="contact.jsp" class="text-white text-decoration-none">Contact</a>
            <a href="login.jsp" class="btn btn-outline-custom">Login</a>
            <a href="register.jsp" class="btn btn-primary-custom">Get Started</a>
        </div>

    </div>
</nav>

<!-- HERO -->
<section class="features-hero">
    <div class="container">

        <span class="feature-highlight fw-semibold">PCIA CAPABILITIES</span>

        <h1 class="text-white fw-bold display-4 mt-3">
            Everything You Need to Understand Project Changes
        </h1>

        <p class="text-secondary fs-5 mt-3 mx-auto" style="max-width:800px;">
            Analyze dependencies, identify risks, estimate project impact
            and compare possible decisions in one workspace.
        </p>

        <a href="register.jsp" class="btn btn-primary-custom mt-4">
            Explore PCIA
        </a>

    </div>
</section>

<!-- MAIN FEATURES -->
<section class="features-section">
    <div class="container">

        <div class="text-center mb-5">
            <span class="feature-highlight fw-semibold">CORE FEATURES</span>
            <h2 class="text-white fw-bold mt-2">Powerful Project Intelligence</h2>
            <p class="text-secondary">
                Tools designed to make change management more structured.
            </p>
        </div>

        <div class="row g-4">

            <div class="col-md-6 col-lg-4">
                <div class="feature-card">
                    <div class="feature-icon">📁</div>
                    <div class="feature-number">01 / PROJECT MANAGEMENT</div>
                    <h5 class="text-white fw-bold mt-2">Project Workspace</h5>
                    <p class="text-secondary mb-0">
                        Organize projects, team members, tasks and milestones
                        in a centralized workspace.
                    </p>
                </div>
            </div>

            <div class="col-md-6 col-lg-4">
                <div class="feature-card">
                    <div class="feature-icon">🔗</div>
                    <div class="feature-number">02 / DEPENDENCY TRACKING</div>
                    <h5 class="text-white fw-bold mt-2">Dependency Mapping</h5>
                    <p class="text-secondary mb-0">
                        Understand relationships between tasks and identify
                        downstream tasks affected by a change.
                    </p>
                </div>
            </div>

            <div class="col-md-6 col-lg-4">
                <div class="feature-card">
                    <div class="feature-icon">📊</div>
                    <div class="feature-number">03 / IMPACT ANALYSIS</div>
                    <h5 class="text-white fw-bold mt-2">Change Impact Analysis</h5>
                    <p class="text-secondary mb-0">
                        Estimate the possible effects of a proposed change
                        on tasks, resources, cost and schedule.
                    </p>
                </div>
            </div>

            <div class="col-md-6 col-lg-4">
                <div class="feature-card">
                    <div class="feature-icon">⚠️</div>
                    <div class="feature-number">04 / RISK MANAGEMENT</div>
                    <h5 class="text-white fw-bold mt-2">Risk Assessment</h5>
                    <p class="text-secondary mb-0">
                        Identify potential project risks and classify them
                        according to probability and impact.
                    </p>
                </div>
            </div>

            <div class="col-md-6 col-lg-4">
                <div class="feature-card">
                    <div class="feature-icon">🧪</div>
                    <div class="feature-number">05 / WHAT-IF ANALYSIS</div>
                    <h5 class="text-white fw-bold mt-2">Scenario Simulation</h5>
                    <p class="text-secondary mb-0">
                        Explore alternative project changes without directly
                        modifying the original project data.
                    </p>
                </div>
            </div>

            <div class="col-md-6 col-lg-4">
                <div class="feature-card">
                    <div class="feature-icon">⚖️</div>
                    <div class="feature-number">06 / DECISION SUPPORT</div>
                    <h5 class="text-white fw-bold mt-2">Decision Comparison</h5>
                    <p class="text-secondary mb-0">
                        Compare possible scenarios using estimated cost,
                        schedule, risk and resource effects.
                    </p>
                </div>
            </div>

            <div class="col-md-6 col-lg-4">
                <div class="feature-card">
                    <div class="feature-icon">👥</div>
                    <div class="feature-number">07 / TEAM COLLABORATION</div>
                    <h5 class="text-white fw-bold mt-2">Team Management</h5>
                    <p class="text-secondary mb-0">
                        Organize team members, assign responsibilities
                        and track project participation.
                    </p>
                </div>
            </div>

            <div class="col-md-6 col-lg-4">
                <div class="feature-card">
                    <div class="feature-icon">✅</div>
                    <div class="feature-number">08 / CHANGE CONTROL</div>
                    <h5 class="text-white fw-bold mt-2">Approval Workflow</h5>
                    <p class="text-secondary mb-0">
                        Submit change requests, review proposed changes
                        and manage approval decisions.
                    </p>
                </div>
            </div>

            <div class="col-md-6 col-lg-4">
                <div class="feature-card">
                    <div class="feature-icon">📄</div>
                    <div class="feature-number">09 / REPORTING</div>
                    <h5 class="text-white fw-bold mt-2">Project Reports</h5>
                    <p class="text-secondary mb-0">
                        Present project progress, impact findings,
                        risks and decision summaries.
                    </p>
                </div>
            </div>

        </div>

    </div>
</section>

<!-- HOW IT WORKS -->
<section class="features-section" style="background:#111827;">
    <div class="container">

        <div class="text-center mb-5">
            <span class="feature-highlight fw-semibold">HOW IT WORKS</span>
            <h2 class="text-white fw-bold mt-2">From Proposed Change to Decision</h2>
        </div>

        <div class="row g-4">

            <div class="col-md-3">
                <div class="feature-card text-center">
                    <h2 class="feature-highlight">01</h2>
                    <h5 class="text-white">Submit Change</h5>
                    <p class="text-secondary mb-0">
                        Describe the proposed project change.
                    </p>
                </div>
            </div>

            <div class="col-md-3">
                <div class="feature-card text-center">
                    <h2 class="feature-highlight">02</h2>
                    <h5 class="text-white">Analyze Impact</h5>
                    <p class="text-secondary mb-0">
                        Identify affected tasks and dependencies.
                    </p>
                </div>
            </div>

            <div class="col-md-3">
                <div class="feature-card text-center">
                    <h2 class="feature-highlight">03</h2>
                    <h5 class="text-white">Compare Options</h5>
                    <p class="text-secondary mb-0">
                        Evaluate possible scenarios and risks.
                    </p>
                </div>
            </div>

            <div class="col-md-3">
                <div class="feature-card text-center">
                    <h2 class="feature-highlight">04</h2>
                    <h5 class="text-white">Make Decision</h5>
                    <p class="text-secondary mb-0">
                        Review the analysis before approving a change.
                    </p>
                </div>
            </div>

        </div>

    </div>
</section>

<!-- CTA -->
<section class="features-section text-center" style="background:#211d43;">
    <div class="container">

        <h2 class="text-white fw-bold">
            Bring Clarity to Every Project Change
        </h2>

        <p class="text-secondary mt-3">
            Start organizing your projects and evaluating changes with PCIA.
        </p>

        <a href="register.jsp" class="btn btn-primary-custom mt-3">
            Create Your Workspace
        </a>

    </div>
</section>

<!-- FOOTER -->
<footer class="public-footer">
    <div class="container">

        <h5 class="text-white fw-bold">PCIA</h5>

        <p class="text-secondary mb-2">Predict. Analyze. Decide.</p>

        <div class="d-flex justify-content-center gap-3 flex-wrap mb-3">
            <a href="index.jsp" class="text-secondary text-decoration-none">Home</a>
            <a href="about.jsp" class="text-secondary text-decoration-none">About</a>
            <a href="contact.jsp" class="text-secondary text-decoration-none">Contact</a>
            <a href="login.jsp" class="text-secondary text-decoration-none">Login</a>
        </div>

        <small class="text-secondary">
            © 2026 PCIA. All rights reserved.
        </small>

    </div>
</footer>

</body>
</html>
