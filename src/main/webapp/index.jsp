
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>PCIA | Project Change Impact Analyzer</title>

<style>
* {
    margin: 0;
    padding: 0;
    box-sizing: border-box;
    font-family: Arial, sans-serif;
}

body {
    background: #0b1120;
    color: white;
}

nav {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 22px 8%;
    border-bottom: 1px solid #253047;
}

.logo {
    font-size: 25px;
    font-weight: bold;
    color: #8b9cff;
}

nav a {
    color: #d1d5db;
    text-decoration: none;
    margin-left: 25px;
}

nav a:hover {
    color: #8b9cff;
}

.hero {
    min-height: 80vh;
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 70px 8%;
    gap: 40px;
}

.hero-content {
    max-width: 620px;
}

.tag {
    color: #a5b4fc;
    margin-bottom: 20px;
    font-weight: bold;
}

h1 {
    font-size: 52px;
    line-height: 1.2;
    margin-bottom: 25px;
}

h1 span {
    color: #8b9cff;
}

.hero p {
    color: #aab4c8;
    font-size: 17px;
    line-height: 1.8;
    margin-bottom: 30px;
}

.btn {
    display: inline-block;
    padding: 14px 25px;
    background: #6878f5;
    color: white;
    text-decoration: none;
    border-radius: 7px;
    font-weight: bold;
}

.btn:hover {
    background: #5263df;
}

.preview {
    background: #151f33;
    border: 1px solid #34415a;
    padding: 30px;
    border-radius: 15px;
    width: 360px;
}

.preview h3 {
    margin-bottom: 25px;
}

.stat {
    background: #202c43;
    padding: 18px;
    border-radius: 8px;
    margin-bottom: 15px;
}

.stat h2 {
    color: #a5b4fc;
    margin-bottom: 7px;
}

.stat p {
    color: #aab4c8;
    font-size: 14px;
    margin: 0;
}

footer {
    text-align: center;
    padding: 25px;
    border-top: 1px solid #253047;
    color: #8793a8;
}

@media(max-width: 850px) {
    .hero {
        flex-direction: column;
        align-items: flex-start;
    }

    h1 {
        font-size: 38px;
    }

    .preview {
        width: 100%;
    }

    nav {
        flex-wrap: wrap;
        gap: 15px;
    }
}
</style>
</head>

<body>

<nav>
    <div class="logo">PCIA.</div>

    <div>
        <a href="index.jsp">Home</a>
        <a href="about.jsp">About</a>
        <a href="features.jsp">Features</a>
        <a href="login.jsp">Login</a>
    </div>
</nav>

<section class="hero">

    <div class="hero-content">

        <div class="tag">PROJECT INTELLIGENCE PLATFORM</div>

        <h1>
            Understand Every
            <span>Project Change</span>
            Before It Happens.
        </h1>

        <p>
            PCIA helps project managers analyze software project changes,
            identify affected tasks, predict delays, evaluate risks and
            make smarter project decisions.
        </p>

        <a href="register.jsp" class="btn">Get Started →</a>

    </div>

    <div class="preview">

        <h3>Project Overview</h3>

        <div class="stat">
            <h2>24</h2>
            <p>Active Projects</p>
        </div>

        <div class="stat">
            <h2>08</h2>
            <p>Pending Change Requests</p>
        </div>

        <div class="stat">
            <h2>92%</h2>
            <p>Project Health Score</p>
        </div>

    </div>

</section>

<footer>
    © 2026 PCIA – Project Change Impact Analyzer.
    Predict. Analyze. Decide.
</footer>

</body>
</html>
