<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.votingsystem.model.User" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null) {
        response.sendRedirect(request.getContextPath() + "/login");
        return;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Profile - VoteSecure</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <nav class="navbar">
        <a href="${pageContext.request.contextPath}/" class="navbar-brand">
            <span class="logo-icon">🗳️</span>
            <span>VoteSecure</span>
        </a>
        <ul class="navbar-links">
            <li><a href="${pageContext.request.contextPath}/vote">Vote</a></li>
            <li><a href="${pageContext.request.contextPath}/results">Results</a></li>
            <li><a href="${pageContext.request.contextPath}/profile" class="active">Profile</a></li>
            <li><a href="${pageContext.request.contextPath}/logout" class="btn-logout">Logout</a></li>
        </ul>
    </nav>

    <div class="container" style="max-width: 700px;">
        <div class="card">
            <div class="profile-header">
                <div class="profile-avatar">${user.fullName.substring(0,1)}</div>
                <h1 style="font-size: 1.6rem; margin-bottom: 0.25rem;">${user.fullName}</h1>
                <p style="color: var(--text-secondary);">@${user.username}</p>
            </div>

            <div id="profileView">
                <div class="profile-info">
                    <div class="profile-field">
                        <div class="label">Email</div>
                        <div class="value">${user.email}</div>
                    </div>
                    <div class="profile-field">
                        <div class="label">Role</div>
                        <div class="value" style="text-transform: capitalize;">${user.role}</div>
                    </div>
                    <div class="profile-field">
                        <div class="label">Member Since</div>
                        <div class="value">${user.createdAt}</div>
                    </div>
                    <div class="profile-field">
                        <div class="label">Vote Status</div>
                        <div class="value">
                            <% User u = (User) request.getAttribute("user");
                               if (u != null && u.isHasVoted()) { %>
                                <span class="badge badge-success">✅ Voted</span>
                            <% } else { %>
                                <span class="badge badge-warning">⏳ Not Yet Voted</span>
                            <% } %>
                        </div>
                    </div>
                </div>

                <div style="text-align: center; margin-top: 1.5rem;">
                    <button class="btn btn-outline" onclick="toggleEditMode()">✏️ Edit Profile</button>
                </div>
            </div>

            <!-- Edit Form -->
            <div id="profileEdit" style="display: none; margin-top: 1rem;">
                <form action="${pageContext.request.contextPath}/profile" method="POST">
                    <input type="hidden" name="action" value="updateProfile">
                    <div class="form-group">
                        <label for="fullName">Full Name</label>
                        <input type="text" id="fullName" name="fullName" class="form-control" value="${user.fullName}" required>
                    </div>
                    <div class="form-group">
                        <label for="email">Email Address</label>
                        <input type="email" id="email" name="email" class="form-control" value="${user.email}" required>
                    </div>
                    <div class="form-group">
                        <label>Change Password <small style="color:var(--text-muted);">(Leave blank to keep current)</small></label>
                        <input type="password" name="password" class="form-control" placeholder="New Password">
                    </div>
                    <div class="form-group">
                        <label>Confirm Password</label>
                        <input type="password" name="confirmPassword" class="form-control" placeholder="Confirm New Password">
                    </div>
                    <div style="display: flex; gap: 1rem; margin-top: 1.5rem;">
                        <button type="submit" class="btn btn-primary btn-full">💾 Save Changes</button>
                        <button type="button" class="btn btn-outline btn-full" onclick="toggleEditMode()">❌ Cancel</button>
                    </div>
                </form>
            </div>

            <% if (request.getAttribute("votedCandidate") != null) { %>
                <div style="margin-top: 2rem; padding: 1.25rem; background: rgba(0,230,118,0.05); border-radius: var(--radius-sm); border: 1px solid rgba(0,230,118,0.2);">
                    <h3 style="color: var(--success); margin-bottom: 0.5rem;">🗳️ Your Vote</h3>
                    <p><strong>Candidate:</strong> ${votedCandidate.name}</p>
                    <p><strong>Party:</strong> ${votedCandidate.party}</p>
                    <p><strong>Voted At:</strong> ${voteTime}</p>
                </div>
            <% } %>

            <div style="text-align: center; margin-top: 1.5rem;" id="voteActionContainer">
                <% User usr = (User) request.getAttribute("user");
                   if (usr != null && !usr.isHasVoted()) { %>
                    <a href="${pageContext.request.contextPath}/vote" class="btn btn-primary">🗳️ Cast Your Vote Now</a>
                <% } else { %>
                    <a href="${pageContext.request.contextPath}/results" class="btn btn-primary">📊 View Live Results</a>
                <% } %>
            </div>

            <!-- Delete Account Section -->
            <div style="margin-top: 2.5rem; padding: 1.25rem; background: rgba(255,0,0,0.05); border-radius: var(--radius-sm); border: 1px solid rgba(255,0,0,0.2);">
                <h3 style="color: #ff4444; margin-bottom: 0.5rem;">⚠️ Danger Zone</h3>
                <p style="color: var(--text-secondary); font-size: 0.9rem; margin-bottom: 1rem;">
                    Once you delete your account, all your data, votes, and activity history will be permanently removed. This action cannot be undone.
                </p>
                <% if ("admin".equals(user.getRole())) { %>
                    <button class="btn" style="background: #555; cursor: not-allowed; opacity: 0.6;" disabled>
                        🚫 Admin accounts cannot be deleted
                    </button>
                <% } else { %>
                    <form id="deleteAccountForm" action="${pageContext.request.contextPath}/profile" method="POST" style="display: inline;">
                        <input type="hidden" name="action" value="deleteAccount">
                        <button type="button" class="btn" onclick="confirmDeleteAccount()" 
                                style="background: linear-gradient(135deg, #ff4444, #cc0000); color: white; border: none; padding: 0.7rem 1.5rem; border-radius: 8px; cursor: pointer; font-weight: 600; transition: all 0.3s ease;"
                                onmouseover="this.style.transform='scale(1.05)'; this.style.boxShadow='0 4px 15px rgba(255,0,0,0.3)';"
                                onmouseout="this.style.transform='scale(1)'; this.style.boxShadow='none';">
                            🗑️ Delete My Account
                        </button>
                    </form>
                <% } %>
            </div>
        </div>
    </div>

    <div class="footer">
        <p>&copy; 2026 VoteSecure - Online Voting System</p>
    </div>

    <script>
        function confirmDeleteAccount() {
            // Browser might be blocking popups, so we bypass confirm() and just submit
            document.getElementById('deleteAccountForm').submit();
        }

        function toggleEditMode() {
            const view = document.getElementById('profileView');
            const edit = document.getElementById('profileEdit');
            const action = document.getElementById('voteActionContainer');
            
            if (edit.style.display === 'none') {
                view.style.display = 'none';
                action.style.display = 'none';
                edit.style.display = 'block';
            } else {
                edit.style.display = 'none';
                view.style.display = 'block';
                action.style.display = 'block';
            }
        }
    </script>

    <div class="footer">
        <p>&copy; 2026 VoteSecure - Online Voting System</p>
    </div>
</body>
</html>
