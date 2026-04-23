<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Live Election Results - VoteSecure</title>
    <meta name="description" content="Watch real-time election results with live vote counts and rankings.">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <nav class="navbar">
        <a href="${pageContext.request.contextPath}/" class="navbar-brand">
            <span class="logo-icon">🗳️</span>
            <span>VoteSecure</span>
        </a>
        <ul class="navbar-links">
            <% if (session.getAttribute("user") != null) { %>
                <li><a href="${pageContext.request.contextPath}/vote">Vote</a></li>
                <li><a href="${pageContext.request.contextPath}/profile">Profile</a></li>
            <% } else { %>
                <li><a href="${pageContext.request.contextPath}/login">Login</a></li>
                <li><a href="${pageContext.request.contextPath}/register">Register</a></li>
            <% } %>
            <li><a href="${pageContext.request.contextPath}/results" class="active">Results</a></li>
            <% if (session.getAttribute("user") != null) { %>
                <li><a href="${pageContext.request.contextPath}/logout" class="btn-logout">Logout</a></li>
            <% } %>
        </ul>
    </nav>

    <div class="container">
        <div class="results-header">
            <div class="page-header" style="margin-bottom: 0;">
                <h1>📊 Live Election Results</h1>
                <p>Results update automatically every 3 seconds</p>
            </div>
            <div class="live-indicator">
                <span class="live-dot"></span>
                LIVE
            </div>
        </div>

        <!-- Stats -->
        <div class="stats-grid" id="statsGrid">
            <div class="stat-card">
                <div class="stat-value" id="totalVotes">0</div>
                <div class="stat-label">Total Votes</div>
            </div>
            <div class="stat-card">
                <div class="stat-value" id="totalCandidates">0</div>
                <div class="stat-label">Candidates</div>
            </div>
            <div class="stat-card">
                <div class="stat-value" id="leadingPct">0%</div>
                <div class="stat-label">Leading %</div>
            </div>
            <div class="stat-card">
                <div class="stat-value" id="lastUpdate">--:--</div>
                <div class="stat-label">Last Updated</div>
            </div>
        </div>

        <!-- Results Chart -->
        <div class="card" style="margin-bottom: 2rem;">
            <div class="card-header">
                <h2>📈 Vote Distribution</h2>
            </div>
            <div id="resultsChart"></div>
        </div>

        <!-- Ranking Table -->
        <div class="card">
            <div class="card-header">
                <h2>🏆 Candidate Rankings</h2>
            </div>
            <div class="table-container">
                <table>
                    <thead>
                        <tr>
                            <th>Rank</th>
                            <th>Candidate</th>
                            <th>Party</th>
                            <th>Votes</th>
                            <th>Percentage</th>
                        </tr>
                    </thead>
                    <tbody id="rankingTable">
                        <tr><td colspan="5" style="text-align:center; padding:2rem; color:var(--text-muted);">Loading results...</td></tr>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <div class="footer">
        <p>&copy; 2026 VoteSecure - Online Voting System | College MVC Project</p>
    </div>

    <script>
        var contextPath = '${pageContext.request.contextPath}';
        var colors = ['rank-1', 'rank-2', 'rank-3', 'rank-4'];

        function fetchResults() {
            fetch(contextPath + '/api/results')
                .then(function(res) { return res.json(); })
                .then(function(data) {
                    if (data.success) {
                        updateStats(data);
                        updateChart(data.candidates, data.totalVotes);
                        updateTable(data.candidates);
                    }
                })
                .catch(function(err) {
                    console.error('Error fetching results:', err);
                });
        }

        function updateStats(data) {
            document.getElementById('totalVotes').textContent = data.totalVotes;
            document.getElementById('totalCandidates').textContent = data.candidates.length;

            if (data.candidates.length > 0 && data.totalVotes > 0) {
                document.getElementById('leadingPct').textContent = data.candidates[0].percentage + '%';
            } else {
                document.getElementById('leadingPct').textContent = '0%';
            }

            var now = new Date();
            document.getElementById('lastUpdate').textContent =
                now.getHours().toString().padStart(2, '0') + ':' +
                now.getMinutes().toString().padStart(2, '0') + ':' +
                now.getSeconds().toString().padStart(2, '0');
        }

        function updateChart(candidates, totalVotes) {
            var html = '';
            for (var i = 0; i < candidates.length; i++) {
                var c = candidates[i];
                var width = totalVotes > 0 ? (c.voteCount / totalVotes * 100) : 0;
                var colorClass = colors[i % colors.length];
                html += '<div class="progress-bar-container">';
                html += '  <div class="progress-info">';
                html += '    <span class="name">' + c.name + '</span>';
                html += '    <span class="votes">' + c.voteCount + ' votes (' + c.percentage + '%)</span>';
                html += '  </div>';
                html += '  <div class="progress-bar">';
                html += '    <div class="progress-fill ' + colorClass + '" style="width: ' + width + '%;"></div>';
                html += '  </div>';
                html += '</div>';
            }
            document.getElementById('resultsChart').innerHTML = html;
        }

        function updateTable(candidates) {
            var html = '';
            for (var i = 0; i < candidates.length; i++) {
                var c = candidates[i];
                var rankClass = '';
                if (c.rank <= 3) rankClass = 'rank-' + c.rank;
                html += '<tr>';
                html += '  <td><span class="rank-badge ' + rankClass + '">' + c.rank + '</span></td>';
                html += '  <td><strong>' + c.name + '</strong></td>';
                html += '  <td>' + c.party + '</td>';
                html += '  <td>' + c.voteCount + '</td>';
                html += '  <td>' + c.percentage + '%</td>';
                html += '</tr>';
            }
            if (candidates.length === 0) {
                html = '<tr><td colspan="5" style="text-align:center; padding:2rem; color:var(--text-muted);">No results yet</td></tr>';
            }
            document.getElementById('rankingTable').innerHTML = html;
        }

        // Initial fetch
        fetchResults();
        // Poll every 3 seconds
        setInterval(fetchResults, 3000);
    </script>
</body>
</html>
