<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.votingsystem.model.User" %>
<%@ page import="com.votingsystem.model.Candidate" %>
<%@ page import="com.votingsystem.model.ActivityLog" %>
<%@ page import="java.util.List" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null || !"admin".equals(user.getRole())) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
    List<Candidate> candidates = (List<Candidate>) request.getAttribute("candidates");
    int totalVotes = request.getAttribute("totalVotes") != null ? (Integer) request.getAttribute("totalVotes") : 0;
    int totalVoters = request.getAttribute("totalVoters") != null ? (Integer) request.getAttribute("totalVoters") : 0;
    int duplicateAttempts = request.getAttribute("duplicateAttempts") != null ? (Integer) request.getAttribute("duplicateAttempts") : 0;
    String turnout = request.getAttribute("turnout") != null ? (String) request.getAttribute("turnout") : "0.0";
    List<ActivityLog> suspiciousLogs = (List<ActivityLog>) request.getAttribute("suspiciousLogs");
    List<ActivityLog> allLogs = (List<ActivityLog>) request.getAttribute("allLogs");
    List<User> allUsers = (List<User>) request.getAttribute("allUsers");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard - VoteSecure</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
</head>
<body>
    <nav class="navbar">
        <a href="<%= request.getContextPath() %>/" class="navbar-brand">
            <span class="logo-icon">🗳️</span>
            <span>VoteSecure</span>
        </a>
        <ul class="navbar-links">
            <li><a href="<%= request.getContextPath() %>/admin/dashboard" class="active">Dashboard</a></li>
            <li><a href="<%= request.getContextPath() %>/results">Results</a></li>
            <li><a href="<%= request.getContextPath() %>/logout" class="btn-logout">Logout</a></li>
        </ul>
    </nav>

    <div class="container">
        <div class="page-header">
            <h1>🛡️ Admin Dashboard</h1>
            <p>Welcome, Administrator. Monitor the election in real-time.</p>
        </div>

        <% if (request.getAttribute("success") != null) { %>
            <div class="alert alert-success">✅ <%= request.getAttribute("success") %></div>
        <% } %>
        <% if (request.getAttribute("error") != null) { %>
            <div class="alert alert-danger">❌ <%= request.getAttribute("error") %></div>
        <% } %>

        <div class="stats-grid">
            <div class="stat-card">
                <div class="stat-value"><%= totalVotes %></div>
                <div class="stat-label">Total Votes</div>
            </div>
            <div class="stat-card">
                <div class="stat-value"><%= totalVoters %></div>
                <div class="stat-label">Registered Voters</div>
            </div>
            <div class="stat-card">
                <div class="stat-value"><%= turnout %>%</div>
                <div class="stat-label">Voter Turnout</div>
            </div>
            <div class="stat-card">
                <div class="stat-value" <%= duplicateAttempts > 0 ? "style=\"-webkit-text-fill-color: #ff5252;\"" : "" %>><%= duplicateAttempts %></div>
                <div class="stat-label">Fraud Attempts</div>
            </div>
        </div>

        <div class="tabs">
            <button class="tab-btn active" onclick="showTab(this, 'votes')">📊 Vote Results</button>
            <button class="tab-btn" onclick="showTab(this, 'fraud')">🚨 Fraud Detection</button>
            <button class="tab-btn" onclick="showTab(this, 'logs')">📋 Activity Logs</button>
            <button class="tab-btn" onclick="showTab(this, 'users')">👥 Users</button>
        </div>

        <!-- Tab: Vote Results -->
        <div class="tab-content active" id="tab-votes">
            <div class="card">
                <div class="card-header"><h2>Candidate Vote Counts</h2></div>
                <% if (candidates != null) { int idx = 0; for (Candidate c : candidates) { idx++;
                    double pct = totalVotes > 0 ? ((double)c.getVoteCount() * 100 / totalVotes) : 0; %>
                    <div class="progress-bar-container">
                        <div class="progress-info">
                            <span class="name">#<%= idx %> <%= c.getName() %> (<%= c.getParty() %>)</span>
                            <span class="votes"><%= c.getVoteCount() %> votes</span>
                        </div>
                        <div class="progress-bar">
                            <div class="progress-fill rank-<%= ((idx - 1) % 4) + 1 %>" style="width: <%= pct %>%;"></div>
                        </div>
                    </div>
                <% } } %>
            </div>
        </div>

        <!-- Tab: Fraud Detection -->
        <div class="tab-content" id="tab-fraud">
            <div class="card">
                <div class="card-header"><h2>🚨 Suspicious Activity</h2></div>
                <% if (suspiciousLogs == null || suspiciousLogs.isEmpty()) { %>
                    <div style="text-align:center; padding:2rem; color:var(--success);">
                        ✅ No suspicious activity detected
                    </div>
                <% } else { %>
                    <div class="table-container">
                        <table>
                            <thead><tr><th>Time</th><th>Action</th><th>Details</th><th>IP</th><th>Severity</th></tr></thead>
                            <tbody>
                                <% for (ActivityLog log : suspiciousLogs) { %>
                                <tr>
                                    <td><%= log.getCreatedAt() %></td>
                                    <td><%= log.getAction() %></td>
                                    <td><%= log.getDetails() %></td>
                                    <td><%= log.getIpAddress() %></td>
                                    <td><span class="badge badge-<%= "CRITICAL".equals(log.getSeverity()) ? "critical" : "warning" %>"><%= log.getSeverity() %></span></td>
                                </tr>
                                <% } %>
                            </tbody>
                        </table>
                    </div>
                <% } %>
            </div>
        </div>

        <!-- Tab: Activity Logs -->
        <div class="tab-content" id="tab-logs">
            <div class="card">
                <div class="card-header"><h2>📋 Recent Activity</h2></div>
                <div class="table-container">
                    <table>
                        <thead><tr><th>Time</th><th>Action</th><th>Details</th><th>IP</th><th>Severity</th></tr></thead>
                        <tbody>
                            <% if (allLogs != null) { for (ActivityLog log : allLogs) { %>
                            <tr>
                                <td><%= log.getCreatedAt() %></td>
                                <td><%= log.getAction() %></td>
                                <td><%= log.getDetails() %></td>
                                <td><%= log.getIpAddress() %></td>
                                <td>
                                    <% if ("CRITICAL".equals(log.getSeverity())) { %>
                                        <span class="badge badge-critical">CRITICAL</span>
                                    <% } else if ("WARNING".equals(log.getSeverity())) { %>
                                        <span class="badge badge-warning">WARNING</span>
                                    <% } else { %>
                                        <span class="badge badge-info">INFO</span>
                                    <% } %>
                                </td>
                            </tr>
                            <% } } %>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>

        <!-- Tab: Users -->
        <div class="tab-content" id="tab-users">
            <div class="card">
                <div class="card-header"><h2>👥 Registered Users</h2></div>
                <div class="table-container">
                    <table>
                        <thead><tr><th>ID</th><th>Username</th><th>Full Name</th><th>Email</th><th>Role</th><th>Voted</th><th>Action</th></tr></thead>
                        <tbody>
                            <% if (allUsers != null) { for (User u : allUsers) { %>
                            <tr>
                                <td><%= u.getId() %></td>
                                <td><%= u.getUsername() %></td>
                                <td><%= u.getFullName() %></td>
                                <td><%= u.getEmail() %></td>
                                <td><span class="badge badge-info"><%= u.getRole() %></span></td>
                                <td>
                                    <% if (u.isHasVoted()) { %>
                                        <span class="badge badge-success">Yes</span>
                                    <% } else { %>
                                        <span class="badge badge-warning">No</span>
                                    <% } %>
                                </td>
                                <td>
                                    <% if ("admin".equals(u.getRole())) { %>
                                        <span class="badge badge-info">🔒 Protected</span>
                                    <% } else { %>
                                        <form action="<%= request.getContextPath() %>/admin/dashboard" method="POST" style="display:inline;">
                                            <input type="hidden" name="action" value="deleteUser">
                                            <input type="hidden" name="userId" value="<%= u.getId() %>">
                                            <button type="submit" class="btn-delete">🗑️ Delete</button>
                                        </form>
                                    <% } %>
                                </td>
                            </tr>
                            <% } } %>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>

    <div class="footer">
        <p>&copy; 2026 VoteSecure - Admin Panel</p>
    </div>

    <script>
        function showTab(btn, name) {
            document.querySelectorAll('.tab-content').forEach(function(el) { el.classList.remove('active'); });
            document.querySelectorAll('.tab-btn').forEach(function(el) { el.classList.remove('active'); });
            document.getElementById('tab-' + name).classList.add('active');
            btn.classList.add('active');
        }
    </script>
</body>
</html>
