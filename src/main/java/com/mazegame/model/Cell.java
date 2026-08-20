package com.mazegame.model;

/**
 * Yeh class grid ke ek single block ko dikhati hai, jisme uski position aur type save hoti hai.
 */
public class Cell implements Comparable<Cell> {

    private final int row;
    private final int col;
    private CellType type;

    private double gCost = Double.MAX_VALUE;
    private double hCost = 0.0;
    private Cell parent = null;
    private boolean visited = false;
    private boolean inFrontier = false;

    public Cell(int row, int col, CellType type) {
        this.row = row;
        this.col = col;
        this.type = type;
    }

    public Cell(int row, int col) {
        this(row, col, CellType.EMPTY);
    }


    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }


    public CellType getType() {
        return type;
    }

    public void setType(CellType type) {
        this.type = type;
    }

    public boolean isTraversable() {
        return type.isTraversable();
    }

    public double getTraversalCost() {
        return type.getCost();
    }


    public double getGCost() {
        return gCost;
    }

    public void setGCost(double gCost) {
        this.gCost = gCost;
    }

    public double getHCost() {
        return hCost;
    }

    public void setHCost(double hCost) {
        this.hCost = hCost;
    }

    /**
     * A* Algorithm ke liye total estimated cost nikalta hai.
     */
    public double getFCost() {
        return gCost + hCost;
    }


    public Cell getParent() {
        return parent;
    }

    public void setParent(Cell parent) {
        this.parent = parent;
    }


    public boolean isVisited() {
        return visited;
    }

    public void setVisited(boolean visited) {
        this.visited = visited;
    }

    public boolean isInFrontier() {
        return inFrontier;
    }

    public void setInFrontier(boolean inFrontier) {
        this.inFrontier = inFrontier;
    }


    /**
     * Puraane raste aur calculations ko reset karta hai, par cell ka type wahi rakhta hai.
     */
    public void resetPathState() {
        this.gCost = Double.MAX_VALUE;
        this.hCost = 0.0;
        this.parent = null;
        this.visited = false;
        this.inFrontier = false;
    }


    @Override
    public int compareTo(Cell other) {
        int cmp = Double.compare(this.getFCost(), other.getFCost());
        if (cmp == 0) {
            cmp = Double.compare(this.hCost, other.hCost);
        }
        return cmp;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Cell cell = (Cell) o;
        return row == cell.row && col == cell.col;
    }

    @Override
    public int hashCode() {
        return 31 * row + col;
    }

    @Override
    public String toString() {
        return "Cell[" + row + "," + col + " " + type + "]";
    }
}
