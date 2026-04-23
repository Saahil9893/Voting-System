package com.votingsystem.controller;

import com.votingsystem.dao.ActivityLogDAO;
import com.votingsystem.dao.CandidateDAO;
import com.votingsystem.dao.VoteDAO;
import com.votingsystem.model.Candidate;
import com.votingsystem.model.User;
import com.votingsystem.model.Vote;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Vote Servlet - Handles the voting page and vote submission.
 * GET:  Displays candidates and voting form
 * POST: Processes vote submission with duplicate prevention
 */
@WebServlet("/vote")
public class VoteServlet extends HttpServlet {

    private CandidateDAO candidateDAO = new CandidateDAO();
    private VoteDAO voteDAO = new VoteDAO();
    private ActivityLogDAO logDAO = new ActivityLogDAO();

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

        try {
            // Get candidates list
            List<Candidate> candidates = candidateDAO.getAllCandidates();
            request.setAttribute("candidates", candidates);

            // Check if user has already voted
            boolean hasVoted = voteDAO.hasUserVoted(user.getId());
            request.setAttribute("hasVoted", hasVoted);

            // If voted, get the vote details
            if (hasVoted) {
                Vote existingVote = voteDAO.getVoteByUserId(user.getId());
                if (existingVote != null) {
                    Candidate votedCandidate = candidateDAO.getCandidateById(existingVote.getCandidateId());
                    request.setAttribute("votedCandidate", votedCandidate);
                }
            }

            request.getRequestDispatcher("/views/vote.jsp").forward(request, response);

        } catch (SQLException e) {
            System.err.println("[VoteServlet] Database error: " + e.getMessage());
            request.setAttribute("error", "Error loading candidates. Please try again.");
            request.getRequestDispatcher("/views/vote.jsp").forward(request, response);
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
        String ipAddress = request.getRemoteAddr();
        String candidateIdStr = request.getParameter("candidateId");

        try {
            // Validate candidate selection
            if (candidateIdStr == null || candidateIdStr.trim().isEmpty()) {
                request.setAttribute("error", "Please select a candidate to vote for.");
                doGet(request, response);
                return;
            }

            int candidateId = Integer.parseInt(candidateIdStr);

            // Check for duplicate vote (backend enforcement)
            if (voteDAO.hasUserVoted(user.getId())) {
                // Log the duplicate attempt
                logDAO.logActivity(user.getId(), "DUPLICATE_VOTE_ATTEMPT", 
                    "User attempted to vote again. Candidate ID: " + candidateId, 
                    ipAddress, "CRITICAL");
                
                request.setAttribute("error", "You have already voted! Duplicate voting is not allowed.");
                doGet(request, response);
                return;
            }

            // Cast the vote (transaction-safe)
            Vote vote = new Vote(user.getId(), candidateId, ipAddress);
            boolean success = voteDAO.castVote(vote);

            if (success) {
                // Update session to reflect voted status
                user.setHasVoted(true);
                session.setAttribute("user", user);

                // Log successful vote
                logDAO.logActivity(user.getId(), "VOTE_CAST", 
                    "Vote cast for candidate ID: " + candidateId, ipAddress, "INFO");

                request.setAttribute("success", "Your vote has been recorded successfully!");
            } else {
                request.setAttribute("error", "Failed to cast vote. Please try again.");
            }

            doGet(request, response);

        } catch (NumberFormatException e) {
            request.setAttribute("error", "Invalid candidate selection.");
            doGet(request, response);
        } catch (SQLException e) {
            // Check if it's a duplicate key violation
            if (e.getMessage().contains("Duplicate entry") || e.getErrorCode() == 1062) {
                logDAO.logActivity(user.getId(), "DUPLICATE_VOTE_ATTEMPT", 
                    "Database-level duplicate vote prevention triggered", ipAddress, "CRITICAL");
                request.setAttribute("error", "You have already voted! The system prevents duplicate voting.");
            } else {
                System.err.println("[VoteServlet] Database error: " + e.getMessage());
                request.setAttribute("error", "An error occurred while processing your vote.");
            }
            doGet(request, response);
        }
    }
}
