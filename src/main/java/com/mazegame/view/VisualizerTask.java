package com.mazegame.view;

import com.mazegame.config.GameConstants;
import com.mazegame.model.Agent;
import com.mazegame.model.Cell;
import com.mazegame.model.CellType;
import com.mazegame.model.Grid;
import com.mazegame.service.pathfinding.PathResult;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Pathfinding algorithm ke result ko step-by-step animate karta hai.
 * JavaFX Timeline ka use karke agent ki movement aur cells ko draw karta hai.
 */
public class VisualizerTask {

    private final GridRenderer renderer;
    private final Grid grid;
    private final Agent agent;
    private Timeline timeline;
    private boolean isRunning = false;

    private Consumer<Integer> onNodesExploredUpdate;
    private BiConsumer<Double, Cell> onCostDeducted;
    private Consumer<Integer> onStepUpdate;
    private Runnable onComplete;
    private Consumer<Boolean> onPathResult;

    public VisualizerTask(GridRenderer renderer, Grid grid, Agent agent) {
        this.renderer = renderer;
        this.grid = grid;
        this.agent = agent;
    }


    public void setOnNodesExploredUpdate(Consumer<Integer> callback) {
        this.onNodesExploredUpdate = callback;
    }

    public void setOnCostDeducted(BiConsumer<Double, Cell> callback) {
        this.onCostDeducted = callback;
    }

    public void setOnStepUpdate(Consumer<Integer> callback) {
        this.onStepUpdate = callback;
    }

    public void setOnComplete(Runnable callback) {
        this.onComplete = callback;
    }

    public void setOnPathResult(Consumer<Boolean> callback) {
        this.onPathResult = callback;
    }

    /**
     * Pathfinding ke result ka animation start karta hai.
     */
    public void visualize(PathResult result, int delayMs) {
        cancel();

        List<Cell> visitedOrder = result.visitedOrder();
        List<Cell> path = result.path();
        isRunning = true;

        timeline = new Timeline();
        timeline.setCycleCount(1);

        int frameIndex = 0;

        for (int i = 0; i < visitedOrder.size(); i++) {
            final int idx = i;
            KeyFrame kf = new KeyFrame(Duration.millis((long) frameIndex * delayMs), e -> {
                Cell cell = visitedOrder.get(idx);
                renderer.renderVisitedCell(cell);
                if (onNodesExploredUpdate != null) {
                    onNodesExploredUpdate.accept(idx + 1);
                }
            });
            timeline.getKeyFrames().add(kf);
            frameIndex++;
        }

        frameIndex += 5;

        if (result.pathFound()) {
            for (int i = 0; i < path.size(); i++) {
                final int idx = i;
                KeyFrame kf = new KeyFrame(Duration.millis((long) frameIndex * delayMs), e -> {
                    renderer.renderPathCell(path.get(idx));
                });
                timeline.getKeyFrames().add(kf);
                frameIndex++;
            }

            frameIndex += 5;

            for (int i = 0; i < path.size(); i++) {
                final int idx = i;
                KeyFrame kf = new KeyFrame(Duration.millis((long) frameIndex * delayMs), e -> {
                    if (idx > 0) {
                        renderer.renderPathCell(path.get(idx - 1));
                    }

                    Cell current = path.get(idx);
                    double stepCost = current.getTraversalCost();
                    agent.moveTo(current);
                    renderer.renderAgent(current);

                    if (onCostDeducted != null) {
                        onCostDeducted.accept(stepCost, current);
                    }
                    if (onStepUpdate != null) {
                        onStepUpdate.accept(agent.getStepsCount());
                    }
                });
                timeline.getKeyFrames().add(kf);
                frameIndex++;
            }
        }

        final boolean found = result.pathFound();
        final double totalCost = result.totalCost();
        final double execTime = result.executionTimeMs();

        KeyFrame finalFrame = new KeyFrame(Duration.millis((long) frameIndex * delayMs + 300), e -> {
            isRunning = false;

            if (onPathResult != null) {
                onPathResult.accept(found);
            }
            if (onComplete != null) {
                onComplete.run();
            }
        });
        timeline.getKeyFrames().add(finalFrame);

        timeline.play();
    }

    /**
     * Chal rahi animation ko beech me hi rok deta (cancel kar deta) hai.
     */
    public void cancel() {
        if (timeline != null) {
            timeline.stop();
            timeline.getKeyFrames().clear();
            timeline = null;
        }
        isRunning = false;
    }

    public boolean isRunning() {
        return isRunning;
    }
}
