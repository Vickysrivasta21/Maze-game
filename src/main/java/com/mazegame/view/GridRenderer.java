package com.mazegame.view;

import com.mazegame.config.GameConstants;
import com.mazegame.model.Cell;
import com.mazegame.model.CellType;
import com.mazegame.model.Grid;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * JavaFX Canvas par maze grid ko draw karta hai.
 * Alag-alag cells ko color karta hai aur agent ko glow effect ke saath banata hai.
 */
public class GridRenderer {

    private final Canvas canvas;
    private final GraphicsContext gc;
    private final int cellSize;

    public GridRenderer(Canvas canvas) {
        this.canvas = canvas;
        this.gc = canvas.getGraphicsContext2D();
        this.cellSize = GameConstants.CELL_SIZE;
    }

    /**
     * Grid ke size ke hisab se canvas ka size set karta hai.
     */
    public void resizeCanvas(Grid grid) {
        double width = grid.getCols() * cellSize;
        double height = grid.getRows() * cellSize;
        canvas.setWidth(width);
        canvas.setHeight(height);
    }

    /**
     * Poore grid ko shuru se draw karta hai.
     */
    public void renderFullGrid(Grid grid) {
        resizeCanvas(grid);
        gc.setFill(GameConstants.COLOR_BACKGROUND);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                renderCell(grid.getCell(r, c), false, false);
            }
        }
    }

    /**
     * Ek single cell ko uske type (Wall, Path, etc.) ke hisab se color karta hai.
     */
    public void renderCell(Cell cell, boolean isPath, boolean isAgent) {
        double x = cell.getCol() * cellSize;
        double y = cell.getRow() * cellSize;
        double inset = 1.0;
        double r = GameConstants.CELL_CORNER_RADIUS;

        Color fillColor;
        if (isAgent) {
            fillColor = GameConstants.COLOR_AGENT;
        } else if (isPath) {
            fillColor = GameConstants.COLOR_PATH;
        } else if (cell.isVisited() && cell.getType() != CellType.START && cell.getType() != CellType.GOAL) {
            fillColor = GameConstants.COLOR_VISITED;
        } else if (cell.isInFrontier() && cell.getType() != CellType.START && cell.getType() != CellType.GOAL) {
            fillColor = GameConstants.COLOR_FRONTIER;
        } else {
            fillColor = cell.getType().getColor();
        }

        gc.setFill(fillColor);
        gc.fillRoundRect(x + inset, y + inset, cellSize - 2 * inset, cellSize - 2 * inset, r, r);

        gc.setTextAlign(TextAlignment.CENTER);

        if (cell.getType() == CellType.START) {
            gc.setFill(Color.WHITE);
            gc.setFont(Font.font("System", FontWeight.BOLD, 13));
            gc.fillText("S", x + cellSize / 2.0, y + cellSize / 2.0 + 5);
        } else if (cell.getType() == CellType.GOAL) {
            gc.setFill(Color.web("#1a1a2e"));
            gc.setFont(Font.font("System", FontWeight.BOLD, 13));
            gc.fillText("G", x + cellSize / 2.0, y + cellSize / 2.0 + 5);
        } else if (cell.getType() == CellType.HAZARD && !cell.isVisited() && !isPath) {
            gc.setFill(Color.web("#fca5a5", 0.8));
            gc.setFont(Font.font("System", 10));
            gc.fillText("×", x + cellSize / 2.0, y + cellSize / 2.0 + 4);
        } else if (cell.getType() == CellType.PORTAL && !cell.isVisited() && !isPath) {
            gc.setFill(Color.web("#93c5fd", 0.8));
            gc.setFont(Font.font("System", 10));
            gc.fillText("◈", x + cellSize / 2.0, y + cellSize / 2.0 + 4);
        }

        if (isAgent) {
            gc.setFill(GameConstants.COLOR_AGENT_GLOW);
            gc.fillOval(x - 2, y - 2, cellSize + 4, cellSize + 4);
            gc.setFill(GameConstants.COLOR_AGENT);
            gc.fillOval(x + 4, y + 4, cellSize - 8, cellSize - 8);
            gc.setFill(Color.WHITE);
            gc.fillOval(x + cellSize / 2.0 - 3, y + cellSize / 2.0 - 3, 6, 6);
        }
    }

    /**
     * Jab algorithm cells ko check karta hai (visit karta hai), toh unhe draw karta hai.
     */
    public void renderVisitedCell(Cell cell) {
        clearCell(cell);
        renderCell(cell, false, false);
    }

    /**
     * Final raste (path) ka cell draw karta hai.
     */
    public void renderPathCell(Cell cell) {
        clearCell(cell);
        renderCell(cell, true, false);
    }

    /**
     * Agent ko ek specific cell par draw karta hai.
     */
    public void renderAgent(Cell cell) {
        clearCell(cell);
        renderCell(cell, false, true);
    }

    /**
     * Ek single cell ke area ko clear (saaf) karta hai taaki use dobara draw kiya ja sake.
     */
    public void clearCell(Cell cell) {
        double x = cell.getCol() * cellSize;
        double y = cell.getRow() * cellSize;
        gc.setFill(GameConstants.COLOR_BACKGROUND);
        gc.fillRect(x, y, cellSize, cellSize);
    }

    public int getCellSize() {
        return cellSize;
    }

    public Canvas getCanvas() {
        return canvas;
    }
}
