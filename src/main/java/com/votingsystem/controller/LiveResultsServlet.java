package com.votingsystem.controller;

import com.votingsystem.dao.CandidateDAO;
import com.votingsystem.dao.VoteDAO;
import com.votingsystem.model.Candidate;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/api/results")
public class LiveResultsServlet extends HttpServlet {
    private CandidateDAO candidateDAO = new CandidateDAO();
    private VoteDAO voteDAO = new VoteDAO();
    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        PrintWriter out = response.getWriter();
        try {
            List<Candidate> candidates = candidateDAO.getAllCandidates();
            int totalVotes = voteDAO.getTotalVotesCast();
            JsonObject result = new JsonObject();
            result.addProperty("totalVotes", totalVotes);
            result.addProperty("timestamp", System.currentTimeMillis());
            JsonArray arr = new JsonArray();
            int rank = 1;
            for (Candidate c : candidates) {
                JsonObject cj = new JsonObject();
                cj.addProperty("id", c.getId());
                cj.addProperty("name", c.getName());
                cj.addProperty("party", c.getParty());
                cj.addProperty("voteCount", c.getVoteCount());
                cj.addProperty("rank", rank++);
                double pct = totalVotes > 0 ? ((double) c.getVoteCount() / totalVotes * 100) : 0;
                cj.addProperty("percentage", Math.round(pct * 10.0) / 10.0);
                arr.add(cj);
            }
            result.add("candidates", arr);
            result.addProperty("success", true);
            out.print(gson.toJson(result));
        } catch (SQLException e) {
            JsonObject error = new JsonObject();
            error.addProperty("success", false);
            error.addProperty("error", "Failed to load results");
            out.print(gson.toJson(error));
        }
        out.flush();
    }
}
