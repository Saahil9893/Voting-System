package com.votingsystem.controller;

import com.votingsystem.dao.ActivityLogDAO;
import com.votingsystem.dao.UserDAO;
import com.votingsystem.dao.VoteDAO;
import com.votingsystem.dao.CandidateDAO;
import com.votingsystem.model.Candidate;
import com.votingsystem.model.User;
import com.votingsystem.model.Vote;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Profile Servlet - Displays user profile page.
 * Shows user information and voting status.
 */
@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

    private UserDAO userDAO = new UserDAO();
    private VoteDAO voteDAO = new VoteDAO();
    private CandidateDAO candidateDAO = new CandidateDAO();
    private ActivityLogDAO logDAO = new ActivityLogDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Prevent browser caching so delete/update actions always show fresh data
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        
        // Check authentication
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");

        try {
            // Get fresh user data from database
            User freshUser = userDAO.getUserById(user.getId());
            if (freshUser != null) {
                session.setAttribute("user", freshUser);
                request.setAttribute("user", freshUser);
            }

            // If user has voted, get vote details
            if (freshUser != null && freshUser.isHasVoted()) {
                Vote vote = voteDAO.getVoteByUserId(freshUser.getId());
                if (vote != null) {
                    Candidate votedCandidate = candidateDAO.getCandidateById(vote.getCandidateId());
                    request.setAttribute("votedCandidate", votedCandidate);
                    request.setAttribute("voteTime", vote.getVotedAt());
                }
            }

            request.getRequestDispatcher("/views/profile.jsp").forward(request, response);

        } catch (SQLException e) {
            System.err.println("[ProfileServlet] Database error: " + e.getMessage());
            request.setAttribute("error", "Error loading profile.");
            request.getRequestDispatcher("/views/profile.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Check authentication
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");
        
        String action = request.getParameter("action");
        
        if ("deleteAccount".equals(action)) {
            // Prevent admin from deleting their own account
            if ("admin".equals(user.getRole())) {
                request.setAttribute("error", "Admin accounts cannot be self-deleted.");
                doGet(request, response);
                return;
            }

            try {
                // Log the action before deleting
                logDAO.logActivity(user.getId(), "ACCOUNT_SELF_DELETED",
                    "User '" + user.getUsername() + "' deleted their own account.",
                    request.getRemoteAddr(), "WARNING");

                boolean deleted = userDAO.deleteUser(user.getId());
                if (deleted) {
                    // Invalidate session and redirect to login
                    session.invalidate();
                    response.sendRedirect(request.getContextPath() + "/login");
                    return;
                } else {
                    request.setAttribute("error", "Failed to delete account.");
                    doGet(request, response);
                    return;
                }
            } catch (SQLException e) {
                System.err.println("[ProfileServlet] Delete account error: " + e.getMessage());
                request.setAttribute("error", "Database error while deleting account.");
                doGet(request, response);
                return;
            }
        }

        try {
            if ("updateProfile".equals(action)) {
                String fullName = request.getParameter("fullName");
                String email = request.getParameter("email");
                String password = request.getParameter("password");
                String confirmPassword = request.getParameter("confirmPassword");
                
                boolean updated = false;

                // Update Full Name
                if (fullName != null && !fullName.trim().isEmpty() && !fullName.equals(user.getFullName())) {
                    userDAO.updateFullName(user.getId(), fullName.trim());
                    updated = true;
                }

                // Update Email
                if (email != null && !email.trim().isEmpty() && !email.equals(user.getEmail())) {
                    // Check if email already exists
                    if (!userDAO.emailExists(email.trim())) {
                        userDAO.updateEmail(user.getId(), email.trim());
                        updated = true;
                    } else {
                        request.setAttribute("error", "Email already in use.");
                        doGet(request, response);
                        return;
                    }
                }

                // Update Password
                if (password != null && !password.trim().isEmpty()) {
                    if (password.equals(confirmPassword) && password.length() >= 6) {
                        userDAO.updatePassword(user.getId(), password);
                        updated = true;
                    } else {
                        request.setAttribute("error", "Passwords do not match or are too short (min 6 chars).");
                        doGet(request, response);
                        return;
                    }
                }

                if (updated) {
                    request.setAttribute("success", "Profile updated successfully!");
                } else {
                    request.setAttribute("info", "No changes were made.");
                }
            }
            
            // Reload page data
            doGet(request, response);
            
        } catch (SQLException e) {
            System.err.println("[ProfileServlet] Update error: " + e.getMessage());
            request.setAttribute("error", "Failed to update profile.");
            doGet(request, response);
        }
    }
}
