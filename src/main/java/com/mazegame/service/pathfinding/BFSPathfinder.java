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
 * Breadth-First Search (BFS).
 * Yeh bina kisi penalty cost ko dekhe sabse kam steps wala rasta dhundhta hai.
 */
public class BFSPathfinder implements PathfindingStrategy {

    @Override
    public String getName() {
        return "BFS (Breadth-First)";
    }

    @Override
    public PathResult execute(Grid grid, Cell start, Cell goal) {
        long startTime = System.nanoTime();

        grid.resetPathState();

        List<Cell> visitedOrder = new ArrayList<>();
        Deque<Cell> queue = new ArrayDeque<>();
        Set<Cell> visited = new HashSet<>();

        start.setGCost(0);
        start.setVisited(true);
        visited.add(start);
        queue.addLast(start);

        while (!queue.isEmpty()) {
            Cell current = queue.pollFirst();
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
                    visited.add(neighbor);
                    neighbor.setVisited(true);
                    neighbor.setInFrontier(true);
                    neighbor.setParent(current);
                    neighbor.setGCost(current.getGCost() + 1);
                    queue.addLast(neighbor);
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
