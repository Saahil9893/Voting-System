package com.votingsystem.controller;

import com.votingsystem.dao.ActivityLogDAO;
import com.votingsystem.dao.CandidateDAO;
import com.votingsystem.dao.UserDAO;
import com.votingsystem.dao.VoteDAO;
import com.votingsystem.model.ActivityLog;
import com.votingsystem.model.Candidate;
import com.votingsystem.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Admin Dashboard Servlet - Handles the admin control panel.
 * Shows total votes, candidate standings, fraud detection, and activity logs.
 * Access restricted to users with 'admin' role.
 */
@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private CandidateDAO candidateDAO = new CandidateDAO();
    private UserDAO userDAO = new UserDAO();
    private VoteDAO voteDAO = new VoteDAO();
    private ActivityLogDAO logDAO = new ActivityLogDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Prevent browser caching so delete/update actions always show fresh data
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);
        
        // Check authentication and admin role
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");
        if (!"admin".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/vote");
            return;
        }

        try {
            // Get dashboard data
            List<Candidate> candidates = candidateDAO.getAllCandidates();
            int totalVotes = voteDAO.getTotalVotesCast();
            int totalVoters = userDAO.getTotalVoters();
            int duplicateAttempts = logDAO.getDuplicateVoteAttempts();
            List<ActivityLog> suspiciousLogs = logDAO.getSuspiciousLogs();
            List<ActivityLog> allLogs = logDAO.getAllLogs();
            List<User> allUsers = userDAO.getAllUsers();

            // Set attributes for JSP
            request.setAttribute("candidates", candidates);
            request.setAttribute("totalVotes", totalVotes);
            request.setAttribute("totalVoters", totalVoters);
            request.setAttribute("duplicateAttempts", duplicateAttempts);
            request.setAttribute("suspiciousLogs", suspiciousLogs);
            request.setAttribute("allLogs", allLogs);
            request.setAttribute("allUsers", allUsers);

            // Pass flash messages from session (set after POST redirect)
            if (session.getAttribute("dashboardSuccess") != null) {
                request.setAttribute("success", session.getAttribute("dashboardSuccess"));
                session.removeAttribute("dashboardSuccess");
            }
            if (session.getAttribute("dashboardError") != null) {
                request.setAttribute("error", session.getAttribute("dashboardError"));
                session.removeAttribute("dashboardError");
            }
            
            // Calculate voter turnout percentage
            double turnout = totalVoters > 0 ? ((double) totalVotes / totalVoters * 100) : 0;
            request.setAttribute("turnout", String.format("%.1f", turnout));

            request.getRequestDispatcher("/views/admin-dashboard.jsp").forward(request, response);

        } catch (SQLException e) {
            System.err.println("[AdminDashboardServlet] Database error: " + e.getMessage());
            request.setAttribute("error", "Error loading dashboard data.");
            request.getRequestDispatcher("/views/admin-dashboard.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Check authentication and admin role
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");
        if (!"admin".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/vote");
            return;
        }

        String action = request.getParameter("action");

        if ("deleteUser".equals(action)) {
            String userIdStr = request.getParameter("userId");
            try {
                int userId = Integer.parseInt(userIdStr);

                // Prevent admin from deleting themselves
                if (userId == user.getId()) {
                    session.setAttribute("dashboardError", "You cannot delete your own admin account!");
                    response.sendRedirect(request.getContextPath() + "/admin/dashboard");
                    return;
                }

                boolean deleted = userDAO.deleteUser(userId);
                if (deleted) {
                    // Log the deletion
                    logDAO.logActivity(user.getId(), "USER_DELETED",
                        "Admin deleted user ID: " + userId, request.getRemoteAddr(), "WARNING");
                    session.setAttribute("dashboardSuccess", "User deleted successfully.");
                } else {
                    session.setAttribute("dashboardError", "Cannot delete admin users.");
                }

            } catch (NumberFormatException e) {
                session.setAttribute("dashboardError", "Invalid user ID.");
            } catch (SQLException e) {
                System.err.println("[AdminDashboardServlet] Delete error: " + e.getMessage());
                session.setAttribute("dashboardError", "Database error while deleting user.");
            }
        }

        response.sendRedirect(request.getContextPath() + "/admin/dashboard");
    }
}
