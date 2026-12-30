
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Contact Us | PCIA</title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">

    <style>
        .public-navbar {
            background: #111827;
            border-bottom: 1px solid #293247;
        }

        .contact-hero {
            padding: 75px 20px;
            text-align: center;
            background: linear-gradient(135deg, #111827, #25204b);
        }

        .contact-section {
            padding: 65px 20px;
        }

        .contact-card {
            background: #171f32;
            border: 1px solid #303b52;
            border-radius: 14px;
            padding: 28px;
            height: 100%;
        }

        .contact-highlight {
            color: #a78bfa;
        }

        .contact-icon {
            font-size: 30px;
            margin-bottom: 15px;
        }

        .public-footer {
            background: #111827;
            border-top: 1px solid #293247;
            padding: 25px;
            text-align: center;
        }

        .contact-card .form-control,
        .contact-card .form-select {
            background: #111827;
            border: 1px solid #39445b;
            color: #ffffff;
        }

        .contact-card .form-control::placeholder {
            color: #8791a5;
        }

        .contact-card .form-control:focus,
        .contact-card .form-select:focus {
            background: #111827;
            color: #ffffff;
            border-color: #8b5cf6;
            box-shadow: none;
        }

        .contact-card .form-select option {
            background: #171f32;
            color: #ffffff;
        }
    </style>
</head>

<body>

<!-- NAVBAR -->
<nav class="navbar navbar-dark public-navbar py-3">
    <div class="container">

        <a class="navbar-brand fw-bold fs-4" href="index.jsp">
            <span class="contact-highlight">PC</span>IA
        </a>

        <div class="ms-auto d-flex gap-3 align-items-center flex-wrap">
            <a href="index.jsp" class="text-white text-decoration-none">Home</a>
            <a href="features.jsp" class="text-white text-decoration-none">Features</a>
            <a href="about.jsp" class="text-white text-decoration-none">About</a>
            <a href="contact.jsp" class="contact-highlight text-decoration-none">Contact</a>
            <a href="login.jsp" class="btn btn-outline-custom">Login</a>
            <a href="register.jsp" class="btn btn-primary-custom">Get Started</a>
        </div>

    </div>
</nav>

<!-- HERO -->
<section class="contact-hero">
    <div class="container">

        <span class="contact-highlight fw-semibold">GET IN TOUCH</span>

        <h1 class="text-white fw-bold display-4 mt-3">
            Contact Our Team
        </h1>

        <p class="text-secondary fs-5 mt-3 mx-auto" style="max-width:700px;">
            Have a question about PCIA? Send us a message and
            let us know how we can help.
        </p>

    </div>
</section>

<!-- CONTACT CONTENT -->
<section class="contact-section">
    <div class="container">

        <div class="row g-4">

            <!-- CONTACT INFORMATION -->
            <div class="col-lg-5">

                <div class="contact-card mb-4">

                    <h4 class="text-white fw-bold mb-3">
                        Let's Talk
                    </h4>

                    <p class="text-secondary">
                        Whether you need product information, technical
                        assistance or help understanding PCIA, you can
                        reach us through the contact form.
                    </p>

                    <hr class="border-secondary">

                    <div class="mb-4">
                        <div class="contact-icon">📧</div>
                        <h6 class="text-white">Email Support</h6>
                        <p class="text-secondary mb-0">
                            support@pcia.example
                        </p>
                    </div>

                    <div class="mb-4">
                        <div class="contact-icon">🕒</div>
                        <h6 class="text-white">Support Hours</h6>
                        <p class="text-secondary mb-0">
                            Monday – Friday
                        </p>
                        <p class="text-secondary mb-0">
                            9:00 AM – 6:00 PM IST
                        </p>
                    </div>

                    <div>
                        <div class="contact-icon">📍</div>
                        <h6 class="text-white">Location</h6>
                        <p class="text-secondary mb-0">
                            India
                        </p>
                    </div>

                </div>

                <div class="contact-card">
                    <h5 class="text-white fw-bold">Why Contact Us?</h5>

                    <ul class="text-secondary mt-3">
                        <li class="mb-2">Product and feature questions</li>
                        <li class="mb-2">Account and workspace assistance</li>
                        <li class="mb-2">Technical support requests</li>
                        <li class="mb-2">Feedback and suggestions</li>
                        <li>Partnership enquiries</li>
                    </ul>
                </div>

            </div>

            <!-- CONTACT FORM -->
            <div class="col-lg-7">

                <div class="contact-card">

                    <h4 class="text-white fw-bold mb-2">
                        Send Us a Message
                    </h4>

                    <p class="text-secondary mb-4">
                        Fill in the details below.
                    </p>

                    <form action="#" method="post">

                        <div class="row g-3">

                            <div class="col-md-6">
                                <label class="form-label text-white">Full Name</label>
                                <input type="text"
                                       name="fullName"
                                       class="form-control"
                                       placeholder="Enter your full name"
                                       required>
                            </div>

                            <div class="col-md-6">
                                <label class="form-label text-white">Email Address</label>
                                <input type="email"
                                       name="email"
                                       class="form-control"
                                       placeholder="Enter your email"
                                       required>
                            </div>

                            <div class="col-12">
                                <label class="form-label text-white">Subject</label>
                                <select name="subject" class="form-select" required>
                                    <option value="">Select a subject</option>
                                    <option>General Enquiry</option>
                                    <option>Technical Support</option>
                                    <option>Account Assistance</option>
                                    <option>Feature Request</option>
                                    <option>Feedback</option>
                                    <option>Partnership</option>
                                </select>
                            </div>

                            <div class="col-12">
                                <label class="form-label text-white">Message</label>
                                <textarea name="message"
                                          class="form-control"
                                          rows="6"
                                          placeholder="Write your message here..."
                                          required></textarea>
                            </div>

                            <div class="col-12">
                                <button type="button"
                                        class="btn btn-primary-custom w-100">
                                    Send Message
                                </button>
                            </div>

                        </div>

                    </form>

                    <p class="text-secondary small mt-3 mb-0">
                        Contact form submission will be connected to the backend later.
                    </p>

                </div>

            </div>

        </div>

    </div>
</section>

<!-- FAQ -->
<section class="contact-section" style="background:#111827;">
    <div class="container">

        <div class="text-center mb-5">
            <span class="contact-highlight fw-semibold">HELP CENTER</span>
            <h2 class="text-white fw-bold mt-2">Frequently Asked Questions</h2>
        </div>

        <div class="row g-3">

            <div class="col-md-6">
                <div class="contact-card">
                    <h6 class="text-white fw-bold">
                        What is PCIA?
                    </h6>
                    <p class="text-secondary mb-0">
                        PCIA is a Project Change Impact Analyzer designed
                        to evaluate the possible effects of software
                        project changes.
                    </p>
                </div>
            </div>

            <div class="col-md-6">
                <div class="contact-card">
                    <h6 class="text-white fw-bold">
                        Who can use PCIA?
                    </h6>
                    <p class="text-secondary mb-0">
                        Project managers, developers, company administrators
                        and clients can use the platform according to
                        their assigned roles.
                    </p>
                </div>
            </div>

            <div class="col-md-6">
                <div class="contact-card">
                    <h6 class="text-white fw-bold">
                        Does simulation change my original project?
                    </h6>
                    <p class="text-secondary mb-0">
                        The planned simulator evaluates alternative
                        scenarios separately without directly changing
                        the original project data.
                    </p>
                </div>
            </div>

            <div class="col-md-6">
                <div class="contact-card">
                    <h6 class="text-white fw-bold">
                        Can I manage multiple projects?
                    </h6>
                    <p class="text-secondary mb-0">
                        Yes. PCIA is designed to organize multiple projects
                        within a company workspace.
                    </p>
                </div>
            </div>

        </div>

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
            <a href="about.jsp" class="text-secondary text-decoration-none">About</a>
            <a href="login.jsp" class="text-secondary text-decoration-none">Login</a>
        </div>

        <small class="text-secondary">
            © 2026 PCIA. All rights reserved.
        </small>

    </div>
</footer>

</body>
</html>
