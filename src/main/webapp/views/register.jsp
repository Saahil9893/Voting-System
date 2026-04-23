<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Register - Online Voting System</title>
    <meta name="description" content="Register to participate in the Online Voting System.">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/style.css">
    <style>
        .candidate-fields {
            display: none;
            animation: slideDown 0.3s ease;
        }
        .candidate-fields.show { display: block; }
    </style>
</head>
<body>
    <nav class="navbar">
        <a href="<%= request.getContextPath() %>/" class="navbar-brand">
            <span class="logo-icon">🗳️</span>
            <span>VoteSecure</span>
        </a>
        <ul class="navbar-links">
            <li><a href="<%= request.getContextPath() %>/login">Login</a></li>
            <li><a href="<%= request.getContextPath() %>/register" class="active">Register</a></li>
            <li><a href="<%= request.getContextPath() %>/results">Live Results</a></li>
        </ul>
    </nav>

    <div class="auth-container">
        <div class="auth-card">
            <h1>Create Account</h1>
            <p class="subtitle">Register to participate in the election</p>

            <% if (request.getAttribute("error") != null) { %>
                <div class="alert alert-danger">❌ <%= request.getAttribute("error") %></div>
            <% } %>

            <form action="<%= request.getContextPath() %>/register" method="POST" id="registerForm">
                <div class="form-group">
                    <label for="fullName">Full Name</label>
                    <input type="text" id="fullName" name="fullName" class="form-control"
                           placeholder="Enter your full name" value="<%= request.getAttribute("fullName") != null ? request.getAttribute("fullName") : "" %>" required>
                </div>
                <div class="form-group">
                    <label for="username">Username</label>
                    <input type="text" id="username" name="username" class="form-control"
                           placeholder="Choose a username" value="<%= request.getAttribute("username") != null ? request.getAttribute("username") : "" %>" required>
                </div>
                <div class="form-group">
                    <label for="email">Email Address</label>
                    <input type="email" id="email" name="email" class="form-control"
                           placeholder="Enter your email" value="<%= request.getAttribute("email") != null ? request.getAttribute("email") : "" %>" required>
                </div>
                <div class="form-group">
                    <label for="password">Password</label>
                    <input type="password" id="password" name="password" class="form-control"
                           placeholder="Min 6 characters" required minlength="6">
                </div>
                <div class="form-group">
                    <label for="confirmPassword">Confirm Password</label>
                    <input type="password" id="confirmPassword" name="confirmPassword" class="form-control"
                           placeholder="Re-enter password" required>
                </div>

                <div class="form-group">
                    <label for="role">Register as</label>
                    <select id="role" name="role" class="form-control" onchange="toggleCandidateFields()">
                        <option value="voter">🗳️ Voter</option>
                        <option value="candidate">🎤 Candidate</option>
                    </select>
                </div>

                <div id="candidateFields" class="candidate-fields">
                    <div class="form-group">
                        <label for="party">Party / Organization Name</label>
                        <input type="text" id="party" name="party" class="form-control"
                               placeholder="e.g. Student Progressive Alliance">
                    </div>
                    <div class="form-group">
                        <label for="description">Campaign Description</label>
                        <textarea id="description" name="description" class="form-control"
                                  placeholder="Describe your goals and campaign..." rows="3"
                                  style="resize: vertical; min-height: 80px;"></textarea>
                    </div>
                </div>

                <button type="submit" class="btn btn-primary btn-full" id="registerBtn">
                    ✨ Create Account
                </button>
            </form>

            <div style="text-align: center; margin-top: 1.5rem;">
                <span style="color: var(--text-secondary);">Already have an account?</span>
                <a href="<%= request.getContextPath() %>/login" class="text-link"> Login here</a>
            </div>
        </div>
    </div>

    <div class="footer">
        <p>&copy; 2026 VoteSecure - Online Voting System | College MVC Project</p>
    </div>

    <script>
        function toggleCandidateFields() {
            var role = document.getElementById('role').value;
            var fields = document.getElementById('candidateFields');
            if (role === 'candidate') {
                fields.classList.add('show');
                document.getElementById('party').required = true;
                document.getElementById('description').required = true;
            } else {
                fields.classList.remove('show');
                document.getElementById('party').required = false;
                document.getElementById('description').required = false;
            }
        }

        document.getElementById('registerForm').addEventListener('submit', function(e) {
            var pw = document.getElementById('password').value;
            var cpw = document.getElementById('confirmPassword').value;
            if (pw !== cpw) {
                e.preventDefault();
                alert('Passwords do not match!');
            }
        });
    </script>
</body>
</html>
