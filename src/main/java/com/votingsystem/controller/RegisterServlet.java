package com.votingsystem.controller;

import com.votingsystem.dao.ActivityLogDAO;
import com.votingsystem.dao.CandidateDAO;
import com.votingsystem.dao.UserDAO;
import com.votingsystem.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Registration Servlet - Handles new user registration.
 * GET:  Displays the registration form
 * POST: Processes registration form submission (voter or candidate)
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();
    private CandidateDAO candidateDAO = new CandidateDAO();
    private ActivityLogDAO logDAO = new ActivityLogDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Forward to registration page
        request.getRequestDispatcher("/views/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Get form parameters
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String fullName = request.getParameter("fullName");
        String role = request.getParameter("role");
        String party = request.getParameter("party");
        String description = request.getParameter("description");

        String ipAddress = request.getRemoteAddr();

        // Default to voter if role is missing or invalid
        if (role == null || (!"voter".equals(role) && !"candidate".equals(role))) {
            role = "voter";
        }

        try {
            // Validation
            if (username == null || username.trim().isEmpty() ||
                email == null || email.trim().isEmpty() ||
                password == null || password.trim().isEmpty() ||
                fullName == null || fullName.trim().isEmpty()) {
                
                request.setAttribute("error", "All fields are required.");
                request.getRequestDispatcher("/views/register.jsp").forward(request, response);
                return;
            }

            // Candidate-specific validation
            if ("candidate".equals(role)) {
                if (party == null || party.trim().isEmpty() ||
                    description == null || description.trim().isEmpty()) {
                    request.setAttribute("error", "Party name and campaign description are required for candidates.");
                    preserveFormData(request, username, email, fullName);
                    request.getRequestDispatcher("/views/register.jsp").forward(request, response);
                    return;
                }
            }

            // Password confirmation check
            if (!password.equals(confirmPassword)) {
                request.setAttribute("error", "Passwords do not match.");
                preserveFormData(request, username, email, fullName);
                request.getRequestDispatcher("/views/register.jsp").forward(request, response);
                return;
            }

            // Password length check
            if (password.length() < 6) {
                request.setAttribute("error", "Password must be at least 6 characters.");
                preserveFormData(request, username, email, fullName);
                request.getRequestDispatcher("/views/register.jsp").forward(request, response);
                return;
            }

            // Check if username exists
            if (userDAO.usernameExists(username.trim())) {
                request.setAttribute("error", "Username already taken. Please choose another.");
                request.setAttribute("email", email);
                request.setAttribute("fullName", fullName);
                request.getRequestDispatcher("/views/register.jsp").forward(request, response);
                return;
            }

            // Check if email exists
            if (userDAO.emailExists(email.trim())) {
                request.setAttribute("error", "Email already registered. Please use another or login.");
                request.setAttribute("username", username);
                request.setAttribute("fullName", fullName);
                request.getRequestDispatcher("/views/register.jsp").forward(request, response);
                return;
            }

            // Create user object and register
            User user = new User(username.trim(), email.trim(), password, fullName.trim(), role);
            boolean success = userDAO.registerUser(user);

            if (success) {
                // Log the registration
                logDAO.logActivity(null, "REGISTRATION", 
                    "New " + role + " registered: " + username, ipAddress, "INFO");

                // If candidate, also create candidate record
                if ("candidate".equals(role)) {
                    // Get the newly created user to get their ID
                    User newUser = userDAO.getUserByUsername(username.trim());
                    if (newUser != null) {
                        candidateDAO.addCandidate(newUser.getId(), fullName.trim(), party.trim(), description.trim());
                    }
                }
                
                request.setAttribute("success", "Registration successful! Please login.");
                request.getRequestDispatcher("/views/login.jsp").forward(request, response);
            } else {
                request.setAttribute("error", "Registration failed. Please try again.");
                request.getRequestDispatcher("/views/register.jsp").forward(request, response);
            }

        } catch (SQLException e) {
            System.err.println("[RegisterServlet] Database error: " + e.getMessage());
            request.setAttribute("error", "An error occurred. Please try again later.");
            request.getRequestDispatcher("/views/register.jsp").forward(request, response);
        }
    }

    /** Helper to preserve form data on validation errors */
    private void preserveFormData(HttpServletRequest request, String username, String email, String fullName) {
        request.setAttribute("username", username);
        request.setAttribute("email", email);
        request.setAttribute("fullName", fullName);
    }
}
