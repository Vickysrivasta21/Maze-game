package com.mazegame.service;

import com.mazegame.model.Cell;
import com.mazegame.model.CellType;
import com.mazegame.model.Grid;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Yeh class random mazes banati hai DFS (Recursive Backtracker) algorithm ka use karke.
 * Shuru me poore grid me walls hoti hain, fir yeh raaste banati hai aur baad me
 * penalty cells (Hazards/Portals) daal deti hai.
 */
public class MazeGenerator {

    private static final Random RANDOM = new Random();

    private static final double HAZARD_DENSITY = 0.08;
    private static final double PORTAL_DENSITY = 0.05;

    /**
     * Diye gaye grid par random maze banata hai.
     * Start point top-left par aur Goal bottom-right par set karta hai.
     */
    public void generate(Grid grid) {
        int rows = grid.getRows();
        int cols = grid.getCols();

        grid.fillWithWalls();

        boolean[][] visited = new boolean[rows][cols];

        carveMaze(grid, visited, 0, 0);

        grid.setStart(0, 0);
        grid.setGoal(rows - 1, cols - 1);

        if (grid.isInBounds(rows - 1, cols - 2)) {
            grid.getCell(rows - 1, cols - 2).setType(CellType.EMPTY);
        }
        if (grid.isInBounds(rows - 2, cols - 1)) {
            grid.getCell(rows - 2, cols - 1).setType(CellType.EMPTY);
        }

        createMultiplePaths(grid);

        scatterSpecialCells(grid);
    }

    /**
     * Backtracking use karke random maze banata hai.
     * Diwaron (walls) ko tod kar aage badhta hai.
     */
    private void carveMaze(Grid grid, boolean[][] visited, int row, int col) {
        visited[row][col] = true;
        grid.getCell(row, col).setType(CellType.EMPTY);

        int[][] directions = {{-2, 0}, {2, 0}, {0, -2}, {0, 2}};
        List<int[]> dirList = new ArrayList<>(List.of(directions));
        Collections.shuffle(dirList, RANDOM);

        for (int[] dir : dirList) {
            int newRow = row + dir[0];
            int newCol = col + dir[1];

            if (grid.isInBounds(newRow, newCol) && !visited[newRow][newCol]) {
                int wallRow = row + dir[0] / 2;
                int wallCol = col + dir[1] / 2;
                grid.getCell(wallRow, wallCol).setType(CellType.EMPTY);

                carveMaze(grid, visited, newRow, newCol);
            }
        }
    }

    /**
     * Khali jagaho par random tarike se hazards aur portals daalta hai.
     * Start aur goal par special cells nahi dalta.
     */
    private void scatterSpecialCells(Grid grid) {
        List<Cell> emptyCells = new ArrayList<>();
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                Cell cell = grid.getCell(r, c);
                if (cell.getType() == CellType.EMPTY) {
                    emptyCells.add(cell);
                }
            }
        }

        Collections.shuffle(emptyCells, RANDOM);

        int hazardCount = (int) (emptyCells.size() * HAZARD_DENSITY);
        int portalCount = (int) (emptyCells.size() * PORTAL_DENSITY);
        int index = 0;

        for (int i = 0; i < hazardCount && index < emptyCells.size(); i++, index++) {
            emptyCells.get(index).setType(CellType.HAZARD);
        }
        for (int i = 0; i < portalCount && index < emptyCells.size(); i++, index++) {
            emptyCells.get(index).setType(CellType.PORTAL);
        }
    }

    /**
     * Maze banne ke baad, kuch diwaron ko randomly todta hai taaki
     * ek se zyada raaste aur loops ban sake.
     */
    private void createMultiplePaths(Grid grid) {
        int rows = grid.getRows();
        int cols = grid.getCols();
        int extraPaths = (int) (rows * cols * 0.04); 
        int attempts = 0;
        int removed = 0;
        
        while (removed < extraPaths && attempts < rows * cols) {
            int r = RANDOM.nextInt(rows - 2) + 1;
            int c = RANDOM.nextInt(cols - 2) + 1;
            
            Cell cell = grid.getCell(r, c);
            if (cell.getType() == CellType.WALL) {
                boolean horizontal = grid.getCell(r, c-1).getType() != CellType.WALL && grid.getCell(r, c+1).getType() != CellType.WALL;
                boolean vertical = grid.getCell(r-1, c).getType() != CellType.WALL && grid.getCell(r+1, c).getType() != CellType.WALL;
                
                if (horizontal ^ vertical) {
                    cell.setType(CellType.EMPTY);
                    removed++;
                }
            }
            attempts++;
        }
    }
}
