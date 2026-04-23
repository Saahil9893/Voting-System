<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.votingsystem.model.User" %>
<%@ page import="com.votingsystem.model.Candidate" %>
<%@ page import="java.util.List" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
    Boolean hasVoted = (Boolean) request.getAttribute("hasVoted");
    if (hasVoted == null) hasVoted = false;
    List<Candidate> candidates = (List<Candidate>) request.getAttribute("candidates");
    Candidate votedCandidate = (Candidate) request.getAttribute("votedCandidate");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Cast Your Vote - VoteSecure</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>
    <nav class="navbar">
        <a href="<%= request.getContextPath() %>/" class="navbar-brand">
            <span class="logo-icon">🗳️</span>
            <span>VoteSecure</span>
        </a>
        <ul class="navbar-links">
            <li><a href="<%= request.getContextPath() %>/vote" class="active">Vote</a></li>
            <li><a href="<%= request.getContextPath() %>/results">Results</a></li>
            <li><a href="<%= request.getContextPath() %>/profile">Profile</a></li>
            <li><a href="<%= request.getContextPath() %>/logout" class="btn-logout">Logout</a></li>
        </ul>
    </nav>

    <div class="container">
        <div class="page-header">
            <h1>Cast Your Vote</h1>
            <p>Welcome, <strong><%= user.getFullName() %></strong>. Select your preferred candidate below.</p>
        </div>

        <% if (request.getAttribute("success") != null) { %>
            <div class="alert alert-success">✅ <%= request.getAttribute("success") %></div>
        <% } %>
        <% if (request.getAttribute("error") != null) { %>
            <div class="alert alert-danger">❌ <%= request.getAttribute("error") %></div>
        <% } %>

        <% if (hasVoted) { %>
            <div class="voted-banner">
                <div class="checkmark">✅</div>
                <h2>You Have Already Voted!</h2>
                <% if (votedCandidate != null) { %>
                <p style="color: var(--text-secondary); margin-bottom: 1rem;">
                    You voted for <strong style="color: var(--accent-primary);"><%= votedCandidate.getName() %></strong>
                    (<%= votedCandidate.getParty() %>)
                </p>
                <% } %>
                <a href="<%= request.getContextPath() %>/results" class="btn btn-primary">
                    📊 View Live Results
                </a>
            </div>
        <% } else { %>
            <form action="<%= request.getContextPath() %>/vote" method="POST" id="voteForm">
                <div class="candidates-grid">
                    <% if (candidates != null) {
                        for (Candidate c : candidates) { %>
                        <label class="candidate-card" id="card-<%= c.getId() %>" onclick="selectCandidate(<%= c.getId() %>)">
                            <input type="radio" name="candidateId" value="<%= c.getId() %>" id="radio-<%= c.getId() %>">
                            <div class="candidate-avatar">
                                <%= c.getName().substring(0, 1) %>
                            </div>
                            <h3><%= c.getName() %></h3>
                            <div class="party"><%= c.getParty() %></div>
                            <div class="description"><%= c.getDescription() %></div>
                        </label>
                    <% } } %>
                </div>

                <div style="text-align: center; margin-top: 2rem;">
                    <button type="submit" class="btn btn-primary" id="submitVoteBtn"
                            style="padding: 1rem 3rem; font-size: 1.1rem;">
                        🗳️ Submit Vote
                    </button>
                    <p style="color: var(--text-muted); margin-top: 0.75rem; font-size: 0.85rem;">
                        ⚠️ You can only vote once. This action cannot be undone.
                    </p>
                </div>
            </form>
        <% } %>
    </div>

    <div class="footer">
        <p>&copy; 2026 VoteSecure - Online Voting System | College MVC Project</p>
    </div>

    <script>
        var selectedId = null;

        function selectCandidate(id) {
            document.querySelectorAll('.candidate-card').forEach(function(card) {
                card.classList.remove('selected');
            });
            document.getElementById('card-' + id).classList.add('selected');
            document.getElementById('radio-' + id).checked = true;
            selectedId = id;
        }

        var voteForm = document.getElementById('voteForm');
        if (voteForm) {
            voteForm.addEventListener('submit', function(e) {
                if (!selectedId) {
                    e.preventDefault();
                    alert('Please select a candidate first!');
                }
            });
        }
    </script>
</body>
</html>
