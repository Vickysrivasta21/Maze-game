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
 * Dijkstra's Algorithm.
 * Yeh har ek raste ki penalty cost jod kar sabse sasta (minimum cost) rasta nikalta hai.
 */
public class DijkstraPathfinder implements PathfindingStrategy {

    @Override
    public String getName() {
        return "Dijkstra's Algorithm";
    }

    @Override
    public PathResult execute(Grid grid, Cell start, Cell goal) {
        long startTime = System.nanoTime();

        grid.resetPathState();

        List<Cell> visitedOrder = new ArrayList<>();
        PriorityQueue<Cell> openSet = new PriorityQueue<>((a, b) ->
                Double.compare(a.getGCost(), b.getGCost()));
        Set<Cell> closedSet = new HashSet<>();

        start.setGCost(0);
        start.setHCost(0);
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
                    neighbor.setParent(current);
                    neighbor.setInFrontier(true);
                    openSet.add(neighbor);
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
}
