package com.pcia.controller;

import java.io.IOException;
import java.util.List;

import com.pcia.algorithm.DependencyGraph;
import com.pcia.dao.DependencyDAO;
import com.pcia.dao.ProjectDAO;
import com.pcia.dao.TaskDAO;
import com.pcia.model.Task;
import com.pcia.model.TaskDependency;
import com.pcia.model.User;
import com.pcia.util.AuditLogger;
import com.pcia.util.CSRFUtil;
import com.pcia.util.ValidationUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/dependencies")
public class DependencyServlet extends HttpServlet {

    private final DependencyDAO dependencyDAO = new DependencyDAO();
    private final TaskDAO taskDAO = new TaskDAO();
    private final ProjectDAO projectDAO = new ProjectDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        int companyId = currentUser.getCompanyId();

        request.setAttribute("projects", projectDAO.findByCompany(companyId));
        request.setAttribute("tasks", taskDAO.findByCompany(companyId));
        request.setAttribute("dependencies", dependencyDAO.findByCompany(companyId));
        request.getRequestDispatcher("/dependency-map.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if (!CSRFUtil.isValid(request)) {
            response.sendRedirect(request.getContextPath() + "/dependencies?error=csrf");
            return;
        }
        HttpSession session = request.getSession(false);
        User currentUser = (User) session.getAttribute("user");
        int companyId = currentUser.getCompanyId();
        String action = ValidationUtil.trim(request.getParameter("action"));

        if ("delete".equals(action)) {
            int depId = ValidationUtil.parseInt(request.getParameter("dependencyId"), -1);
            dependencyDAO.deleteDependency(depId, companyId);
            response.sendRedirect(request.getContextPath() + "/dependencies?success=deleted");
            return;
        }

        int taskId = ValidationUtil.parseInt(request.getParameter("taskId"), -1);
        int dependsOnTaskId = ValidationUtil.parseInt(request.getParameter("dependsOnTaskId"), -1);

        Task t1 = taskDAO.findByIdAndCompany(taskId, companyId);
        Task t2 = taskDAO.findByIdAndCompany(dependsOnTaskId, companyId);
        if (t1 == null || t2 == null) {
            response.sendRedirect(request.getContextPath() + "/dependencies?error=invalid");
            return;
        }
        if (taskId == dependsOnTaskId) {
            response.sendRedirect(request.getContextPath() + "/dependencies?error=self");
            return;
        }
        if (t1.getProjectId() != t2.getProjectId()) {
            response.sendRedirect(request.getContextPath() + "/dependencies?error=project");
            return;
        }

        List<TaskDependency> existing = dependencyDAO.findByProjectAndCompany(t1.getProjectId(), companyId);
        DependencyGraph graph = new DependencyGraph(existing);
        if (graph.wouldCreateCycle(taskId, dependsOnTaskId)) {
            response.sendRedirect(request.getContextPath() + "/dependencies?error=cycle");
            return;
        }

        if (dependencyDAO.addDependency(taskId, dependsOnTaskId)) {
            AuditLogger.log(currentUser.getUserId(), "DEPENDENCY_ADDED", "TASK", taskId,
                    "Task " + taskId + " depends on " + dependsOnTaskId);
            response.sendRedirect(request.getContextPath() + "/dependencies?success=added");
        } else {
            response.sendRedirect(request.getContextPath() + "/dependencies?error=duplicate");
        }
    }
}
