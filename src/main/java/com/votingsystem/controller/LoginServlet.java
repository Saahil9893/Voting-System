package com.votingsystem.controller;

import com.votingsystem.dao.ActivityLogDAO;
import com.votingsystem.dao.UserDAO;
import com.votingsystem.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Login Servlet - Handles user authentication.
 * GET:  Displays the login form
 * POST: Processes login credentials and creates session
 * 
 * After successful login, redirects based on user role:
 * - admin     -> /admin/dashboard
 * - candidate -> /candidate/dashboard
 * - voter     -> /vote
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();
    private ActivityLogDAO logDAO = new ActivityLogDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // If already logged in, redirect
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");
            redirectByRole(user, response, request);
            return;
        }
        request.getRequestDispatcher("/views/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String ipAddress = request.getRemoteAddr();

        try {
            // Validate inputs
            if (username == null || username.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {
                
                request.setAttribute("error", "Username and password are required.");
                request.getRequestDispatcher("/views/login.jsp").forward(request, response);
                return;
            }

            // Attempt authentication
            User user = userDAO.loginUser(username.trim(), password);

            if (user != null) {
                // Create session
                HttpSession session = request.getSession();
                session.setAttribute("user", user);
                session.setAttribute("userId", user.getId());
                session.setAttribute("username", user.getUsername());
                session.setAttribute("role", user.getRole());
                session.setMaxInactiveInterval(30 * 60); // 30 minutes

                // Log successful login
                logDAO.logActivity(user.getId(), "LOGIN_SUCCESS", 
                    "User logged in successfully", ipAddress, "INFO");

                // Redirect based on role
                redirectByRole(user, response, request);

            } else {
                // Log failed login attempt
                logDAO.logActivity(null, "LOGIN_FAILED", 
                    "Failed login attempt for username: " + username, ipAddress, "WARNING");

                request.setAttribute("error", "Invalid username or password.");
                request.setAttribute("username", username);
                request.getRequestDispatcher("/views/login.jsp").forward(request, response);
            }

        } catch (SQLException e) {
            System.err.println("[LoginServlet] Database error: " + e.getMessage());
            request.setAttribute("error", "An error occurred. Please try again later.");
            request.getRequestDispatcher("/views/login.jsp").forward(request, response);
        }
    }

    /**
     * Redirects user to appropriate dashboard based on their role.
     */
    private void redirectByRole(User user, HttpServletResponse response, HttpServletRequest request) throws IOException {
        String contextPath = request.getContextPath();
        switch (user.getRole()) {
            case "admin":
                response.sendRedirect(contextPath + "/admin/dashboard");
                break;
            case "candidate":
                response.sendRedirect(contextPath + "/candidate/dashboard");
                break;
            default:
                response.sendRedirect(contextPath + "/vote");
                break;
        }
    }
}
