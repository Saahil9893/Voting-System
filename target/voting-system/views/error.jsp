<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Error - VoteSecure</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <nav class="navbar">
        <a href="${pageContext.request.contextPath}/" class="navbar-brand">
            <span class="logo-icon">🗳️</span>
            <span>VoteSecure</span>
        </a>
    </nav>

    <div class="auth-container">
        <div class="auth-card" style="text-align: center;">
            <div style="font-size: 4rem; margin-bottom: 1rem;">⚠️</div>
            <h1 style="margin-bottom: 0.5rem;">Oops! Something went wrong</h1>
            <p class="subtitle">The page you're looking for might not exist or an error occurred.</p>
            <div style="margin-top: 1.5rem;">
                <a href="${pageContext.request.contextPath}/login" class="btn btn-primary">🏠 Go to Home</a>
            </div>
        </div>
    </div>
</body>
</html>
