<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>About Us | PCIA</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

    <style>
        .public-navbar {
            background: #111827;
            border-bottom: 1px solid #293247;
        }

        .about-hero {
            padding: 90px 20px;
            text-align: center;
            background: linear-gradient(135deg, #111827, #25204b);
        }

        .about-section {
            padding: 65px 20px;
        }

        .about-card {
            background: #171f32;
            border: 1px solid #303b52;
            border-radius: 14px;
            padding: 28px;
            height: 100%;
        }

        .about-icon {
            font-size: 32px;
            margin-bottom: 15px;
        }

        .about-highlight {
            color: #a78bfa;
        }

        .public-footer {
            background: #111827;
            border-top: 1px solid #293247;
            padding: 25px;
            text-align: center;
        }
    </style>
</head>

<body>

<!-- NAVBAR -->
<nav class="navbar navbar-expand-lg navbar-dark public-navbar py-3">
    <div class="container">

        <a class="navbar-brand fw-bold fs-4" href="index.jsp">
            <span class="about-highlight">PC</span>IA
        </a>

        <div class="ms-auto d-flex gap-3 align-items-center flex-wrap">
            <a href="index.jsp" class="text-white text-decoration-none">Home</a>
            <a href="features.jsp" class="text-white text-decoration-none">Features</a>
            <a href="about.jsp" class="about-highlight text-decoration-none">About</a>
            <a href="contact.jsp" class="text-white text-decoration-none">Contact</a>
            <a href="login.jsp" class="btn btn-outline-custom">Login</a>
            <a href="register.jsp" class="btn btn-primary-custom">Get Started</a>
        </div>

    </div>
</nav>

<!-- HERO -->
<section class="about-hero">
    <div class="container">

        <span class="about-highlight fw-semibold">ABOUT PCIA</span>

        <h1 class="text-white fw-bold display-4 mt-3">
            Make Better Project Decisions
        </h1>

        <p class="text-secondary fs-5 mt-3 mx-auto" style="max-width:750px;">
            PCIA helps teams understand the consequences of software project
            changes before implementing them.
        </p>

        <a href="register.jsp" class="btn btn-primary-custom mt-4">
            Start Your Workspace
        </a>

    </div>
</section>

<!-- INTRODUCTION -->
<section class="about-section">
    <div class="container">

        <div class="row align-items-center g-5">

            <div class="col-lg-6">

                <span class="about-highlight fw-semibold">WHO WE ARE</span>

                <h2 class="text-white fw-bold mt-3">
                    Understanding Change Before Taking Action
                </h2>

                <p class="text-secondary mt-3">
                    Software projects constantly evolve. A small requirement
                    change can affect multiple tasks, developers, deadlines
                    and project costs.
                </p>

                <p class="text-secondary">
                    Project Change Impact Analyzer (PCIA) is designed to help
                    project teams identify these effects through dependency
                    analysis, risk assessment and decision simulation.
                </p>

                <p class="text-secondary">
                    Our goal is to make project change management more
                    understandable, organized and evidence-based.
                </p>

            </div>

            <div class="col-lg-6">

                <div class="about-card">
                    <h4 class="text-white fw-bold mb-4">
                        The PCIA Approach
                    </h4>

                    <div class="mb-4">
                        <h6 class="about-highlight">01. Predict</h6>
                        <p class="text-secondary mb-0">
                            Identify tasks and resources that may be affected
                            by a proposed change.
                        </p>
                    </div>

                    <div class="mb-4">
                        <h6 class="about-highlight">02. Analyze</h6>
                        <p class="text-secondary mb-0">
                            Evaluate schedule, cost, dependencies and project
                            risks.
                        </p>
                    </div>

                    <div>
                        <h6 class="about-highlight">03. Decide</h6>
                        <p class="text-secondary mb-0">
                            Compare alternative scenarios before approving
                            a change.
                        </p>
                    </div>

                </div>

            </div>

        </div>

    </div>
</section>

<!-- MISSION AND VISION -->
<section class="about-section" style="background:#111827;">
    <div class="container">

        <div class="text-center mb-5">
            <span class="about-highlight fw-semibold">OUR PURPOSE</span>
            <h2 class="text-white fw-bold mt-2">Mission & Vision</h2>
        </div>

        <div class="row g-4">

            <div class="col-md-6">
                <div class="about-card">
                    <div class="about-icon">🎯</div>

                    <h4 class="text-white fw-bold">Our Mission</h4>

                    <p class="text-secondary mb-0">
                        To help software teams understand the impact of
                        project changes through structured analysis,
                        dependency tracking and transparent decision support.
                    </p>
                </div>
            </div>

            <div class="col-md-6">
                <div class="about-card">
                    <div class="about-icon">🚀</div>

                    <h4 class="text-white fw-bold">Our Vision</h4>

                    <p class="text-secondary mb-0">
                        To build a practical project intelligence platform
                        that makes change management easier, clearer and
                        more reliable for growing software teams.
                    </p>
                </div>
            </div>

        </div>

    </div>
</section>

<!-- CORE VALUES -->
<section class="about-section">
    <div class="container">

        <div class="text-center mb-5">
            <span class="about-highlight fw-semibold">WHAT GUIDES US</span>
            <h2 class="text-white fw-bold mt-2">Our Core Principles</h2>
        </div>

        <div class="row g-4">

            <div class="col-md-4">
                <div class="about-card">
                    <div class="about-icon">🔍</div>
                    <h5 class="text-white fw-bold">Transparency</h5>
                    <p class="text-secondary mb-0">
                        Make the reasons behind impact predictions clear
                        and understandable.
                    </p>
                </div>
            </div>

            <div class="col-md-4">
                <div class="about-card">
                    <div class="about-icon">📊</div>
                    <h5 class="text-white fw-bold">Data-Driven Decisions</h5>
                    <p class="text-secondary mb-0">
                        Use project information and analysis to support
                        better decisions.
                    </p>
                </div>
            </div>

            <div class="col-md-4">
                <div class="about-card">
                    <div class="about-icon">🤝</div>
                    <h5 class="text-white fw-bold">Team Collaboration</h5>
                    <p class="text-secondary mb-0">
                        Help managers, developers and clients understand
                        project changes together.
                    </p>
                </div>
            </div>

        </div>

    </div>
</section>

<!-- CTA -->
<section class="about-section text-center" style="background:#211d43;">
    <div class="container">

        <h2 class="text-white fw-bold">
            Ready to Understand Your Project Changes?
        </h2>

        <p class="text-secondary mt-3">
            Create your workspace and bring more clarity to project decisions.
        </p>

        <a href="register.jsp" class="btn btn-primary-custom mt-3">
            Create Free Workspace
        </a>

    </div>
</section>

<!-- FOOTER -->
<footer class="public-footer">
    <div class="container">
        <h5 class="text-white fw-bold">PCIA</h5>
        <p class="text-secondary mb-2">
            Predict. Analyze. Decide.
        </p>

        <div class="d-flex justify-content-center gap-3 flex-wrap mb-3">
            <a href="index.jsp" class="text-secondary text-decoration-none">Home</a>
            <a href="features.jsp" class="text-secondary text-decoration-none">Features</a>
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