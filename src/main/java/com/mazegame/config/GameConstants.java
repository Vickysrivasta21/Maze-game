package com.mazegame.config;

import javafx.scene.paint.Color;

/**
 * Yeh file game ki basic settings aur constant values store karti hai.
 */
public final class GameConstants {

    private GameConstants() {
    }

    public static final int DEFAULT_ROWS = 20;
    public static final int DEFAULT_COLS = 20;

    public static final int CELL_SIZE = 24;
    public static final double GRID_LINE_WIDTH = 1.0;
    public static final double CELL_CORNER_RADIUS = 4.0;

    public static final int DEFAULT_ANIMATION_SPEED_MS = 40;
    public static final int MIN_ANIMATION_SPEED_MS = 5;
    public static final int MAX_ANIMATION_SPEED_MS = 300;

    public static final Color COLOR_BACKGROUND = Color.web("#0f0f1a");
    public static final Color COLOR_GRID_LINE = Color.web("#2a2a3e");
    public static final Color COLOR_VISITED = Color.web("#1e40af");
    public static final Color COLOR_FRONTIER = Color.web("#fbbf24");
    public static final Color COLOR_PATH = Color.web("#00d4aa");
    public static final Color COLOR_AGENT = Color.web("#e879f9");
    public static final Color COLOR_AGENT_GLOW = Color.web("#c026d3", 0.4);
    public static final Color COLOR_HOVER = Color.web("#ffffff", 0.15);
    public static final Color COLOR_HOVER_BORDER = Color.web("#00d4aa", 0.6);

    public static final Color COLOR_COST_HIGH = Color.web("#ef4444");
    public static final Color COLOR_COST_LOW = Color.web("#22c55e");
    public static final Color COLOR_COST_NORMAL = Color.web("#ffffff");

    public static final double WINDOW_SCREEN_RATIO = 0.85;
    public static final String WINDOW_TITLE = "AI Maze Pathfinder";

    public static final double SIDEBAR_WIDTH = 260;
}
