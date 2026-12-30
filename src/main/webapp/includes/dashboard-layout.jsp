
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>PCIA Workspace</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css"
          rel="stylesheet">
</head>

<body>

<div class="pcia-layout">

    <%@ include file="sidebar.jsp" %>

    <main class="pcia-main">

        <%@ include file="topbar.jsp" %>

        <section class="container-fluid p-4">

            <!-- Individual page content will appear here -->

        </section>

    </main>

</div>

</body>
</html>
