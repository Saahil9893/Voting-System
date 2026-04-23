<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login - Online Voting System</title>
    <meta name="description" content="Login to the Online Voting System to cast your vote securely.">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <!-- Navbar -->
    <nav class="navbar">
        <a href="${pageContext.request.contextPath}/" class="navbar-brand">
            <span class="logo-icon">🗳️</span>
            <span>VoteSecure</span>
        </a>
        <ul class="navbar-links">
            <li><a href="${pageContext.request.contextPath}/login" class="active">Login</a></li>
            <li><a href="${pageContext.request.contextPath}/register">Register</a></li>
            <li><a href="${pageContext.request.contextPath}/results">Live Results</a></li>
        </ul>
    </nav>

    <!-- Login Form -->
    <div class="auth-container">
        <div class="auth-card">
            <h1>Welcome Back</h1>
            <p class="subtitle">Sign in to cast your vote</p>

            <% if (request.getAttribute("success") != null) { %>
                <div class="alert alert-success">✅ ${success}</div>
            <% } %>
            <% if (request.getAttribute("error") != null) { %>
                <div class="alert alert-danger">❌ ${error}</div>
            <% } %>

            <form action="${pageContext.request.contextPath}/login" method="POST" id="loginForm">
                <div class="form-group">
                    <label for="username">Username</label>
                    <input type="text" id="username" name="username" class="form-control"
                           placeholder="Enter your username" value="${username}" required autofocus>
                </div>

                <div class="form-group">
                    <label for="password">Password</label>
                    <input type="password" id="password" name="password" class="form-control"
                           placeholder="Enter your password" required>
                </div>

                <button type="submit" class="btn btn-primary btn-full" id="loginBtn">
                    🔐 Sign In
                </button>
            </form>

            <div style="text-align: center; margin-top: 1.5rem;">
                <span style="color: var(--text-secondary);">Don't have an account?</span>
                <a href="${pageContext.request.contextPath}/register" class="text-link"> Register here</a>
            </div>

            <div style="text-align: center; margin-top: 1rem;">
                <a href="${pageContext.request.contextPath}/results" class="text-link">📊 View Live Results</a>
            </div>
        </div>
    </div>

    <div class="footer">
        <p>&copy; 2026 VoteSecure - Online Voting System | College MVC Project</p>
    </div>
</body>
</html>
