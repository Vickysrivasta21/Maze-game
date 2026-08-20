package com.mazegame.model;

import javafx.scene.paint.Color;

/**
 * Game me jitne bhi alag-alag type ke blocks hote hain (Wall, Hazard, etc.) unhe yaha define kiya gaya hai.
 * Har type ka apna color aur penalty cost hota hai.
 */
public enum CellType {
    EMPTY(1.0, Color.web("#1e1e2e"), "Empty"),
    WALL(Double.MAX_VALUE, Color.web("#374151"), "Wall"),
    HAZARD(5.0, Color.web("#dc2626"), "Hazard"),
    PORTAL(0.5, Color.web("#3b82f6"), "Portal"),
    START(1.0, Color.web("#10b981"), "Start"),
    GOAL(1.0, Color.web("#f59e0b"), "Goal");

    private final double cost;
    private final Color color;
    private final String displayName;

    CellType(double cost, Color color, String displayName) {
        this.cost = cost;
        this.color = color;
        this.displayName = displayName;
    }

    public double getCost() {
        return cost;
    }

    public Color getColor() {
        return color;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Check karta hai ki kya agent is block ke upar chal sakta hai (matlab kya yeh Wall nahi hai).
     */
    public boolean isTraversable() {
        return this != WALL;
    }
}
