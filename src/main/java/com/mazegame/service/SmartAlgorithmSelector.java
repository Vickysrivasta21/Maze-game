package com.mazegame.service;

import com.mazegame.model.Cell;
import com.mazegame.model.CellType;
import com.mazegame.model.Grid;
import com.mazegame.service.pathfinding.*;

/**
 * Maze ko analyze karta hai aur khud best pathfinding algorithm select karta hai.
 * Yeh maze ki density, hazards/portals, aur size ko check karta hai.
 */
public class SmartAlgorithmSelector {

    /**
     * Algorithm selection ka result store karta hai (konsa algorithm chuna aur kyu).
     */
    public record SelectionResult(PathfindingStrategy strategy, String reason) {}

    /**
     * Maze board ko check karke sabse best pathfinding algorithm choose karta hai.
     */
    public SelectionResult select(Grid grid) {
        int totalCells = grid.getRows() * grid.getCols();
        int wallCount = 0;
        int hazardCount = 0;
        int portalCount = 0;
        int emptyCount = 0;
        int totalOpenNeighbors = 0;
        int openCells = 0;

        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                Cell cell = grid.getCell(r, c);
                switch (cell.getType()) {
                    case WALL -> wallCount++;
                    case HAZARD -> hazardCount++;
                    case PORTAL -> portalCount++;
                    case EMPTY, START, GOAL -> emptyCount++;
                }
                if (cell.isTraversable()) {
                    openCells++;
                    totalOpenNeighbors += grid.getNeighbors(cell).size();
                }
            }
        }

        double wallDensity = (double) wallCount / totalCells;
        int weightedCells = hazardCount + portalCount;
        double weightedRatio = openCells > 0 ? (double) weightedCells / openCells : 0;
        double avgNeighbors = openCells > 0 ? (double) totalOpenNeighbors / openCells : 0;
        boolean hasWeightedCells = weightedCells > 0;
        boolean isSmallGrid = totalCells <= 225;

        if (wallDensity > 0.55 && avgNeighbors < 1.8) {
            return new SelectionResult(
                    new DFSPathfinder(),
                    String.format("DFS selected — Dense maze (%.0f%% walls, avg %.1f neighbors). "
                            + "Deep exploration is efficient for narrow corridors.", wallDensity * 100, avgNeighbors)
            );
        }

        if (!hasWeightedCells) {
            return new SelectionResult(
                    new BFSPathfinder(),
                    String.format("BFS selected — Unweighted grid (no hazards/portals). "
                            + "Guarantees shortest path in %d open cells.", openCells)
            );
        }

        if (hasWeightedCells && isSmallGrid) {
            return new SelectionResult(
                    new DijkstraPathfinder(),
                    String.format("Dijkstra selected — Weighted grid (%d hazards, %d portals) "
                            + "on small %dx%d grid. Optimal cost-based search.",
                            hazardCount, portalCount, grid.getRows(), grid.getCols())
            );
        }

        return new SelectionResult(
                new AStarPathfinder(),
                String.format("A* selected — Weighted grid (%d hazards, %d portals) "
                        + "on %dx%d grid. Heuristic-guided for optimal speed.",
                        hazardCount, portalCount, grid.getRows(), grid.getCols())
        );
    }
}
