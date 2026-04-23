<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.votingsystem.model.User" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null || !"candidate".equals(user.getRole())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Candidate Dashboard - VoteSecure</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <nav class="navbar">
        <a href="${pageContext.request.contextPath}/" class="navbar-brand">
            <span class="logo-icon">🗳️</span>
            <span>VoteSecure</span>
        </a>
        <ul class="navbar-links">
            <li><a href="${pageContext.request.contextPath}/candidate/dashboard" class="active">Dashboard</a></li>
            <li><a href="${pageContext.request.contextPath}/results">Results</a></li>
            <li><a href="${pageContext.request.contextPath}/logout" class="btn-logout">Logout</a></li>
        </ul>
    </nav>

    <div class="container" style="max-width: 800px;">
        <div class="page-header">
            <h1>🎯 Candidate Dashboard</h1>
            <p>Welcome, <strong><%= user.getFullName() %></strong>. Here's your election performance.</p>
        </div>

        <% if (request.getAttribute("error") != null) { %>
            <div class="alert alert-danger">❌ ${error}</div>
        <% } %>

        <% if (request.getAttribute("candidate") != null) { %>
            <!-- Stats -->
            <div class="stats-grid">
                <div class="stat-card">
                    <div class="stat-value">${candidate.voteCount}</div>
                    <div class="stat-label">Your Votes</div>
                </div>
                <div class="stat-card">
                    <div class="stat-value">#${rank}</div>
                    <div class="stat-label">Current Rank</div>
                </div>
                <div class="stat-card">
                    <div class="stat-value">${percentage}%</div>
                    <div class="stat-label">Vote Share</div>
                </div>
                <div class="stat-card">
                    <div class="stat-value">${totalCandidates}</div>
                    <div class="stat-label">Total Candidates</div>
                </div>
            </div>

            <!-- Candidate Info Card -->
            <div class="card">
                <div class="card-header"><h2>Your Profile</h2></div>
                <div style="text-align: center; margin-bottom: 1.5rem;">
                    <div class="profile-avatar" style="margin: 0 auto 1rem;">
                        ${candidate.name.substring(0,1)}
                    </div>
                    <h2 style="margin-bottom: 0.25rem;">${candidate.name}</h2>
                    <p style="color: var(--accent-primary); font-weight: 600;">${candidate.party}</p>
                </div>
                <div class="profile-info">
                    <div class="profile-field">
                        <div class="label">Total Votes Received</div>
                        <div class="value" style="font-size: 1.5rem;">${candidate.voteCount}</div>
                    </div>
                    <div class="profile-field">
                        <div class="label">Ranking Position</div>
                        <div class="value" style="font-size: 1.5rem;">#${rank} of ${totalCandidates}</div>
                    </div>
                    <div class="profile-field">
                        <div class="label">Vote Percentage</div>
                        <div class="value" style="font-size: 1.5rem;">${percentage}%</div>
                    </div>
                    <div class="profile-field">
                        <div class="label">Total Election Votes</div>
                        <div class="value" style="font-size: 1.5rem;">${totalVotes}</div>
                    </div>
                </div>

                <div style="margin-top: 1.5rem;">
                    <h3 style="margin-bottom: 0.5rem; color: var(--text-secondary);">Your Vote Share</h3>
                    <div class="progress-bar" style="height: 20px;">
                        <div class="progress-fill rank-1" style="width: ${percentage}%;"></div>
                    </div>
                </div>
            </div>

            <div style="text-align: center; margin-top: 1.5rem;">
                <a href="${pageContext.request.contextPath}/results" class="btn btn-primary">📊 View Full Results</a>
            </div>
        <% } %>
    </div>

    <div class="footer">
        <p>&copy; 2026 VoteSecure - Candidate Panel</p>
    </div>
</body>
</html>
