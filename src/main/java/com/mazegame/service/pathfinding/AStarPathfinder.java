package com.mazegame.service.pathfinding;

import com.mazegame.model.Cell;
import com.mazegame.model.Grid;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * A* Search Algorithm.
 * Yeh algorithm heuristic (andaze) ka use karke sabse chhota aur sasta rasta dhundhta hai.
 */
public class AStarPathfinder implements PathfindingStrategy {

    @Override
    public String getName() {
        return "A* Search";
    }

    @Override
    public PathResult execute(Grid grid, Cell start, Cell goal) {
        long startTime = System.nanoTime();

        grid.resetPathState();

        List<Cell> visitedOrder = new ArrayList<>();
        PriorityQueue<Cell> openSet = new PriorityQueue<>();
        Set<Cell> closedSet = new HashSet<>();

        start.setGCost(0);
        start.setHCost(heuristic(start, goal));
        start.setInFrontier(true);
        openSet.add(start);

        while (!openSet.isEmpty()) {
            Cell current = openSet.poll();
            current.setInFrontier(false);

            if (closedSet.contains(current)) {
                continue;
            }

            closedSet.add(current);
            current.setVisited(true);
            visitedOrder.add(current);

            if (current.equals(goal)) {
                double elapsed = (System.nanoTime() - startTime) / 1_000_000.0;
                List<Cell> path = reconstructPath(current);
                double totalCost = current.getGCost();
                return new PathResult(path, visitedOrder, totalCost,
                        visitedOrder.size(), elapsed, true);
            }

            for (Cell neighbor : grid.getNeighbors(current)) {
                if (closedSet.contains(neighbor)) {
                    continue;
                }

                double tentativeG = current.getGCost() + neighbor.getTraversalCost();

                if (tentativeG < neighbor.getGCost()) {
                    neighbor.setGCost(tentativeG);
                    neighbor.setHCost(heuristic(neighbor, goal));
                    neighbor.setParent(current);
                    neighbor.setInFrontier(true);
                    openSet.add(neighbor);
                }
            }
        }

        double elapsed = (System.nanoTime() - startTime) / 1_000_000.0;
        return PathResult.noPath(visitedOrder, elapsed);
    }

    /**
     * Manhattan distance (Seedhi doori) nikalta hai goal tak andaza lagane ke liye.
     */
    private double heuristic(Cell a, Cell b) {
        return Math.abs(a.getRow() - b.getRow()) + Math.abs(a.getCol() - b.getCol());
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
}
