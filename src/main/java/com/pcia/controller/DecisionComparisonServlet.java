package com.pcia.controller;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;

import com.pcia.dao.ScenarioDAO;
import com.pcia.model.SimulationResult;
import com.pcia.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/decision-comparison")
public class DecisionComparisonServlet extends HttpServlet {

    private final ScenarioDAO scenarioDAO = new ScenarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        List<SimulationResult> results = scenarioDAO.findResultsByCompany(currentUser.getCompanyId());

        SimulationResult best = results.stream()
                .min(Comparator.comparingInt(SimulationResult::getPredictedDelayDays)
                        .thenComparing(SimulationResult::getPredictedCost)
                        .thenComparing(SimulationResult::getRiskScore))
                .orElse(null);

        request.setAttribute("results", results);
        request.setAttribute("recommendedScenario", best);
        request.getRequestDispatcher("/decision-comparison.jsp").forward(request, response);
    }
}
