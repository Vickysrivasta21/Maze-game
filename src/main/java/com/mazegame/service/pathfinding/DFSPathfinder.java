package com.mazegame.service.pathfinding;

import com.mazegame.model.Cell;
import com.mazegame.model.Grid;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Depth-First Search (DFS).
 * Yeh ek raste par tab tak aage badhta hai jab tak rasta band na ho jaye. 
 * Yeh sabse chhota rasta nahi nikalta, bas explore karta hai.
 */
public class DFSPathfinder implements PathfindingStrategy {

    @Override
    public String getName() {
        return "DFS (Depth-First)";
    }

    @Override
    public PathResult execute(Grid grid, Cell start, Cell goal) {
        long startTime = System.nanoTime();

        grid.resetPathState();

        List<Cell> visitedOrder = new ArrayList<>();
        Deque<Cell> stack = new ArrayDeque<>();
        Set<Cell> visited = new HashSet<>();

        start.setGCost(0);
        stack.push(start);

        while (!stack.isEmpty()) {
            Cell current = stack.pop();

            if (visited.contains(current)) {
                continue;
            }

            visited.add(current);
            current.setVisited(true);
            visitedOrder.add(current);

            if (current.equals(goal)) {
                double elapsed = (System.nanoTime() - startTime) / 1_000_000.0;
                List<Cell> path = reconstructPath(current);
                double totalCost = calculatePathCost(path);
                return new PathResult(path, visitedOrder, totalCost,
                        visitedOrder.size(), elapsed, true);
            }

            for (Cell neighbor : grid.getNeighbors(current)) {
                if (!visited.contains(neighbor)) {
                    neighbor.setInFrontier(true);
                    neighbor.setParent(current);
                    stack.push(neighbor);
                }
            }
        }

        double elapsed = (System.nanoTime() - startTime) / 1_000_000.0;
        return PathResult.noPath(visitedOrder, elapsed);
    }

    private List<Cell> reconstructPath(Cell goal) {
        List<Cell> path = new ArrayList<>();
        Cell current = goal;
        while (current != null) {
            path.add(current);
            current = current.getParent();
        }
        Collections.reverse(path);
        return path;
    }

    private double calculatePathCost(List<Cell> path) {
        double cost = 0;
        for (Cell cell : path) {
            cost += cell.getTraversalCost();
        }
        return cost;
    }
}
