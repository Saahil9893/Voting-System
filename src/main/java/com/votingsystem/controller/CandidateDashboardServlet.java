package com.votingsystem.controller;

import com.votingsystem.dao.CandidateDAO;
import com.votingsystem.model.Candidate;
import com.votingsystem.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Candidate Dashboard Servlet - Shows individual candidate stats.
 * Displays the logged-in candidate's vote count, ranking, and position.
 * Access restricted to users with 'candidate' role.
 */
@WebServlet("/candidate/dashboard")
public class CandidateDashboardServlet extends HttpServlet {

    private CandidateDAO candidateDAO = new CandidateDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Check authentication
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");
        if (!"candidate".equals(user.getRole())) {
            response.sendRedirect(request.getContextPath() + "/vote");
            return;
        }

        try {
            // Get the candidate record linked to this user
            Candidate candidate = candidateDAO.getCandidateByUserId(user.getId());
            
            if (candidate != null) {
                int rank = candidateDAO.getCandidateRank(candidate.getId());
                int totalVotes = candidateDAO.getTotalVotes();
                int totalCandidates = candidateDAO.getAllCandidates().size();
                
                request.setAttribute("candidate", candidate);
                request.setAttribute("rank", rank);
                request.setAttribute("totalVotes", totalVotes);
                request.setAttribute("totalCandidates", totalCandidates);
                
                // Calculate vote percentage
                double percentage = totalVotes > 0 ? ((double) candidate.getVoteCount() / totalVotes * 100) : 0;
                request.setAttribute("percentage", String.format("%.1f", percentage));
            } else {
                request.setAttribute("error", "No candidate profile found for your account.");
            }

            request.getRequestDispatcher("/views/candidate-dashboard.jsp").forward(request, response);

        } catch (SQLException e) {
            System.err.println("[CandidateDashboardServlet] Database error: " + e.getMessage());
            request.setAttribute("error", "Error loading dashboard.");
            request.getRequestDispatcher("/views/candidate-dashboard.jsp").forward(request, response);
        }
    }
}
