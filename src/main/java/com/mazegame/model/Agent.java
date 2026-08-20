package com.mazegame.model;

/**
 * Yeh class hamaare AI agent ko define karti hai jo maze me chalta hai, 
 * aur yeh uski position, steps aur total penalty cost ko track karti hai.
 */
public class Agent {

    private Cell currentCell;
    private double totalCost;
    private int stepsCount;

    public Agent(Cell startCell) {
        this.currentCell = startCell;
        this.totalCost = 0.0;
        this.stepsCount = 0;
    }

    /**
     * Agent ko agle block me move karta hai aur waha ki penalty cost add karta hai.
     */
    public void moveTo(Cell next) {
        this.currentCell = next;
        this.totalCost += next.getTraversalCost();
        this.stepsCount++;
    }

    public Cell getCurrentCell() {
        return currentCell;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public int getStepsCount() {
        return stepsCount;
    }

    /**
     * Agent ko wapas starting point par reset karta hai.
     */
    public void reset(Cell startCell) {
        this.currentCell = startCell;
        this.totalCost = 0.0;
        this.stepsCount = 0;
    }
}
