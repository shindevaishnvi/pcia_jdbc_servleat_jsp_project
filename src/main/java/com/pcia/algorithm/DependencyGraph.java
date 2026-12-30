package com.pcia.algorithm;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

import com.pcia.model.TaskDependency;

/**
 * Graph algorithms for PCIA dependency validation and downstream impact discovery.
 * Edge convention in task_dependencies:
 *   task_id depends on depends_on_task_id
 *   So downstream propagation direction is: depends_on_task_id -> task_id
 */
public final class DependencyGraph {

    private final Map<Integer, List<Integer>> downstreamAdj = new HashMap<>();

    public DependencyGraph(List<TaskDependency> dependencies) {
        for (TaskDependency d : dependencies) {
            addEdge(d.getDependsOnTaskId(), d.getTaskId());
        }
    }

    public void addEdge(int predecessorId, int successorId) {
        downstreamAdj.computeIfAbsent(predecessorId, k -> new ArrayList<>()).add(successorId);
        downstreamAdj.computeIfAbsent(successorId, k -> new ArrayList<>());
    }

    /**
     * DFS cycle detection: returns true if adding predecessor -> successor creates a cycle.
     */
    public boolean wouldCreateCycle(int taskId, int dependsOnTaskId) {
        if (taskId == dependsOnTaskId) {
            return true; // self-dependency
        }
        // Adding edge dependsOnTaskId -> taskId creates a cycle iff dependsOnTaskId is reachable from taskId
        Set<Integer> visited = new HashSet<>();
        Deque<Integer> stack = new ArrayDeque<>();
        stack.push(taskId);
        while (!stack.isEmpty()) {
            int curr = stack.pop();
            if (curr == dependsOnTaskId) {
                return true;
            }
            if (visited.add(curr)) {
                for (int next : downstreamAdj.getOrDefault(curr, Collections.emptyList())) {
                    if (!visited.contains(next)) {
                        stack.push(next);
                    }
                }
            }
        }
        return false;
    }

    /**
     * BFS downstream impact discovery.
     * Returns map of affectedTaskId -> depth level (0 = root/direct, >=1 = indirect downstream).
     */
    public Map<Integer, Integer> findAffectedDownstreamBFS(List<Integer> rootTaskIds) {
        Map<Integer, Integer> depths = new LinkedHashMap<>();
        Queue<Integer> queue = new ArrayDeque<>();
        for (int rootId : rootTaskIds) {
            if (!depths.containsKey(rootId)) {
                depths.put(rootId, 0);
                queue.add(rootId);
            }
        }
        while (!queue.isEmpty()) {
            int curr = queue.poll();
            int nextDepth = depths.get(curr) + 1;
            for (int next : downstreamAdj.getOrDefault(curr, Collections.emptyList())) {
                if (!depths.containsKey(next)) {
                    depths.put(next, nextDepth);
                    queue.add(next);
                }
            }
        }
        return depths;
    }

    /**
     * Kahn's algorithm topological sort of tasks present in the graph.
     */
    public List<Integer> topologicalSort(List<Integer> allTaskIds) {
        Map<Integer, Integer> inDegree = new HashMap<>();
        for (int id : allTaskIds) {
            inDegree.put(id, 0);
        }
        for (Map.Entry<Integer, List<Integer>> e : downstreamAdj.entrySet()) {
            for (int next : e.getValue()) {
                inDegree.put(next, inDegree.getOrDefault(next, 0) + 1);
            }
        }
        Queue<Integer> queue = new ArrayDeque<>();
        for (Map.Entry<Integer, Integer> e : inDegree.entrySet()) {
            if (e.getValue() == 0) {
                queue.add(e.getKey());
            }
        }
        List<Integer> order = new ArrayList<>();
        while (!queue.isEmpty()) {
            int curr = queue.poll();
            order.add(curr);
            for (int next : downstreamAdj.getOrDefault(curr, Collections.emptyList())) {
                int deg = inDegree.getOrDefault(next, 1) - 1;
                inDegree.put(next, deg);
                if (deg == 0) {
                    queue.add(next);
                }
            }
        }
        return order;
    }
}
