package com.votingsystem.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

/**
 * Results Page Servlet - Serves the live results JSP page.
 * The actual data is loaded via AJAX from /api/results.
 */
@WebServlet("/results")
public class ResultsPageServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/views/results.jsp").forward(request, response);
    }
}
