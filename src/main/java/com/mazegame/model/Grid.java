package com.mazegame.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Yeh class poore 2D game board ko handle karti hai jisme cells, start, aur goal positions hoti hain.
 */
public class Grid {

    private final int rows;
    private final int cols;
    private final Cell[][] cells;
    private Cell startCell;
    private Cell goalCell;

    private static final int[][] DIRECTIONS = {
        {-1, 0}, {1, 0}, {0, -1}, {0, 1}
    };

    public Grid(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.cells = new Cell[rows][cols];
        initializeCells();
    }

    /**
     * Shuru me saare cells ko khali (EMPTY) bana deta hai.
     */
    private void initializeCells() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                cells[r][c] = new Cell(r, c, CellType.EMPTY);
            }
        }
        setStart(0, 0);
        setGoal(rows - 1, cols - 1);
    }


    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }


    public Cell getCell(int row, int col) {
        if (isInBounds(row, col)) {
            return cells[row][col];
        }
        return null;
    }

    public boolean isInBounds(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }


    /**
     * Ek cell ke aas-paas wale valid blocks nikalta hai jaha jaa sakte hain.
     */
    public List<Cell> getNeighbors(Cell cell) {
        List<Cell> neighbors = new ArrayList<>(4);
        for (int[] dir : DIRECTIONS) {
            int nr = cell.getRow() + dir[0];
            int nc = cell.getCol() + dir[1];
            if (isInBounds(nr, nc)) {
                Cell neighbor = cells[nr][nc];
                if (neighbor.isTraversable()) {
                    neighbors.add(neighbor);
                }
            }
        }
        return neighbors;
    }

    /**
     * Ek cell ke chaaron taraf ke sabhi blocks nikalta hai, jo Maze Generator use karta hai.
     */
    public List<Cell> getAllNeighbors(Cell cell) {
        List<Cell> neighbors = new ArrayList<>(4);
        for (int[] dir : DIRECTIONS) {
            int nr = cell.getRow() + dir[0];
            int nc = cell.getCol() + dir[1];
            if (isInBounds(nr, nc)) {
                neighbors.add(cells[nr][nc]);
            }
        }
        return neighbors;
    }


    public Cell getStartCell() {
        return startCell;
    }

    public Cell getGoalCell() {
        return goalCell;
    }

    public void setStart(int row, int col) {
        if (startCell != null) {
            startCell.setType(CellType.EMPTY);
        }
        startCell = cells[row][col];
        startCell.setType(CellType.START);
    }

    public void setGoal(int row, int col) {
        if (goalCell != null) {
            goalCell.setType(CellType.EMPTY);
        }
        goalCell = cells[row][col];
        goalCell.setType(CellType.GOAL);
    }


    /**
     * Algorithms ka banaya hua rasta hatata hai, par actual maze waisa hi rehta hai.
     */
    public void resetPathState() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                cells[r][c].resetPathState();
            }
        }
    }

    /**
     * Poore board ko clear karke saare cells khali kar deta hai.
     */
    public void resetAll() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                cells[r][c].setType(CellType.EMPTY);
                cells[r][c].resetPathState();
            }
        }
        setStart(0, 0);
        setGoal(rows - 1, cols - 1);
    }

    /**
     * Poore board ko walls se bhar deta hai taaki naya maze banaya ja sake.
     */
    public void fillWithWalls() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                cells[r][c].setType(CellType.WALL);
                cells[r][c].resetPathState();
            }
        }
        startCell = null;
        goalCell = null;
    }
}
