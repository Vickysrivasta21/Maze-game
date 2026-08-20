package com.mazegame.view;

import com.mazegame.config.GameConstants;
import com.mazegame.model.Agent;
import com.mazegame.model.Cell;
import com.mazegame.model.CellType;
import com.mazegame.model.Grid;
import com.mazegame.service.MazeGenerator;
import com.mazegame.service.SmartAlgorithmSelector;
import com.mazegame.service.pathfinding.PathResult;
import com.mazegame.service.pathfinding.PathfindingStrategy;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

/**
 * Yeh game ki poori User Interface (UI) class hai.
 * Sidebar (controls, metrics), center canvas (maze grid), aur status bar yahi banata hai.
 */
public class GameUI {

    private final BorderPane root;

    private Canvas gridCanvas;
    private GridRenderer renderer;
    private VisualizerTask visualizer;

    private Grid grid;
    private Agent agent;
    private MazeGenerator mazeGenerator;
    private SmartAlgorithmSelector algorithmSelector;

    private enum BrushType { WALL, HAZARD, PORTAL, ERASER }
    private BrushType currentBrush = BrushType.WALL;
    private boolean movingStart = true;
    private boolean isDragging = false;

    private Label totalCostLabel;
    private Label stepsLabel;
    private Label nodesExploredLabel;
    private Label executionTimeLabel;
    private Label algoInfoLabel;
    private Label statusLabel;
    private ComboBox<String> algoSelector;

    private Button generateBtn;
    private Button runBtn;
    private Button clearBtn;
    private Button resetBtn;

    private Slider speedSlider;

    private StackPane canvasContainer;
    private VBox completionOverlay;
    private Pane overlayPane;

    public GameUI() {
        this.root = new BorderPane();
        root.getStyleClass().add("root-pane");

        initModels();
        buildUI();
        renderGrid();
    }

    public BorderPane getRoot() {
        return root;
    }


    private void initModels() {
        grid = new Grid(GameConstants.DEFAULT_ROWS, GameConstants.DEFAULT_COLS);
        agent = new Agent(grid.getStartCell());
        mazeGenerator = new MazeGenerator();
        algorithmSelector = new SmartAlgorithmSelector();
    }


    private void buildUI() {
        root.setLeft(buildSidebar());
        root.setCenter(buildCanvasArea());
        root.setBottom(buildStatusBar());
    }

    /**
     * Left sidebar banata hai jisme controls, metrics aur legend hote hain.
     */
    private ScrollPane buildSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.setPrefWidth(GameConstants.SIDEBAR_WIDTH);
        sidebar.setPadding(new Insets(18, 14, 18, 14));

        Label title = new Label("🧩 AI Maze Pathfinder");
        title.getStyleClass().add("app-title");
        Label subtitle = new Label("Smart Autonomous Navigation");
        subtitle.getStyleClass().add("app-subtitle");

        sidebar.getChildren().addAll(title, subtitle, createSeparator());

        Label algoSectionLabel = createSectionLabel("ALGORITHM");
        algoSelector = new ComboBox<>();
        algoSelector.getItems().addAll(
                "Auto-Select (Smart)",
                "A* Search",
                "Dijkstra's Algorithm",
                "BFS (Breadth-First)",
                "DFS (Depth-First)"
        );
        algoSelector.getSelectionModel().selectFirst();
        algoSelector.setMaxWidth(Double.MAX_VALUE);

        algoInfoLabel = new Label("Generate a maze to see selection");
        algoInfoLabel.getStyleClass().add("algo-info");
        algoInfoLabel.setWrapText(true);

        sidebar.getChildren().addAll(algoSectionLabel, algoSelector, algoInfoLabel, createSeparator());

        Label brushLabel = createSectionLabel("BRUSH TOOL");

        ToggleGroup brushGroup = new ToggleGroup();
        RadioButton wallRb = createBrushRadio("🧱  Wall", brushGroup, true);
        RadioButton hazardRb = createBrushRadio("⚠  Hazard (Cost: 5)", brushGroup, false);
        RadioButton portalRb = createBrushRadio("🌀  Portal (Cost: 0.5)", brushGroup, false);
        RadioButton eraserRb = createBrushRadio("🧹  Eraser", brushGroup, false);

        wallRb.setOnAction(e -> currentBrush = BrushType.WALL);
        hazardRb.setOnAction(e -> currentBrush = BrushType.HAZARD);
        portalRb.setOnAction(e -> currentBrush = BrushType.PORTAL);
        eraserRb.setOnAction(e -> currentBrush = BrushType.ERASER);

        VBox brushBox = new VBox(5, wallRb, hazardRb, portalRb, eraserRb);
        sidebar.getChildren().addAll(brushLabel, brushBox, createSeparator());

        Label speedLabel = createSectionLabel("ANIMATION SPEED");
        speedSlider = new Slider(GameConstants.MIN_ANIMATION_SPEED_MS,
                GameConstants.MAX_ANIMATION_SPEED_MS,
                GameConstants.DEFAULT_ANIMATION_SPEED_MS);
        speedSlider.getStyleClass().add("speed-slider");

        HBox speedRow = new HBox(8);
        speedRow.setAlignment(Pos.CENTER_LEFT);
        Label fastLabel = new Label("Fast");
        fastLabel.getStyleClass().add("speed-label");
        Label slowLabel = new Label("Slow");
        slowLabel.getStyleClass().add("speed-label");
        HBox.setHgrow(speedSlider, Priority.ALWAYS);
        speedRow.getChildren().addAll(fastLabel, speedSlider, slowLabel);

        sidebar.getChildren().addAll(speedLabel, speedRow, createSeparator());

        Label actionsLabel = createSectionLabel("ACTIONS");

        generateBtn = createActionButton("🎲  Generate Maze", "action-btn");
        runBtn = createActionButton("▶  Run Agent", "action-btn", "run-btn");
        clearBtn = createActionButton("🧹  Clear Path", "action-btn");
        resetBtn = createActionButton("🔄  Reset Grid", "action-btn", "reset-btn");

        generateBtn.setOnAction(e -> onGenerateMaze());
        runBtn.setOnAction(e -> onRunAgent());
        clearBtn.setOnAction(e -> onClearPath());
        resetBtn.setOnAction(e -> onResetGrid());

        sidebar.getChildren().addAll(actionsLabel, generateBtn, runBtn, clearBtn, resetBtn, createSeparator());

        Label metricsLabel = createSectionLabel("METRICS");
        VBox metricsPanel = new VBox(6);
        metricsPanel.getStyleClass().add("metrics-panel");

        totalCostLabel = createMetricValue("—");
        stepsLabel = createMetricValue("—");
        nodesExploredLabel = createMetricValue("—");
        executionTimeLabel = createMetricValue("—");

        metricsPanel.getChildren().addAll(
                createMetricRow("Total Cost:", totalCostLabel),
                createMetricRow("Steps Taken:", stepsLabel),
                createMetricRow("Nodes Explored:", nodesExploredLabel),
                createMetricRow("Time (ms):", executionTimeLabel)
        );

        sidebar.getChildren().addAll(metricsLabel, metricsPanel, createSeparator());

        VBox legendPanel = new VBox(4);
        legendPanel.getStyleClass().add("legend-panel");
        Label legendLabel = createSectionLabel("LEGEND");
        legendPanel.getChildren().add(legendLabel);
        legendPanel.getChildren().addAll(
                createLegendRow("#1e1e2e", "Empty (Cost: 1)"),
                createLegendRow("#374151", "Wall (Impassable)"),
                createLegendRow("#dc2626", "Hazard (Cost: 5)"),
                createLegendRow("#3b82f6", "Portal (Cost: 0.5)"),
                createLegendRow("#10b981", "Start"),
                createLegendRow("#f59e0b", "Goal")
        );
        sidebar.getChildren().add(legendPanel);

        Label instructions = new Label("Left-click: Draw  |  Right-click: Move Start/Goal");
        instructions.getStyleClass().add("instructions-label");
        instructions.setWrapText(true);
        sidebar.getChildren().add(instructions);

        ScrollPane scrollPane = new ScrollPane(sidebar);
        scrollPane.getStyleClass().add("sidebar");
        scrollPane.setPrefWidth(GameConstants.SIDEBAR_WIDTH);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        return scrollPane;
    }

    /**
     * Center area banata hai jisme grid canvas aur completion overlay hota hai.
     */
    private StackPane buildCanvasArea() {
        gridCanvas = new Canvas();
        renderer = new GridRenderer(gridCanvas);

        overlayPane = new Pane();
        overlayPane.setPickOnBounds(false);
        overlayPane.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        overlayPane.prefWidthProperty().bind(gridCanvas.widthProperty());
        overlayPane.prefHeightProperty().bind(gridCanvas.heightProperty());

        canvasContainer = new StackPane(gridCanvas, overlayPane);
        canvasContainer.getStyleClass().add("canvas-container");
        canvasContainer.setAlignment(Pos.CENTER);

        completionOverlay = buildCompletionOverlay();
        completionOverlay.setVisible(false);
        completionOverlay.setOpacity(0);
        canvasContainer.getChildren().add(completionOverlay);

        gridCanvas.setOnMousePressed(this::handleMousePress);
        gridCanvas.setOnMouseDragged(this::handleMouseDrag);
        gridCanvas.setOnMouseReleased(e -> isDragging = false);
        gridCanvas.setOnMouseMoved(this::handleMouseMove);

        return canvasContainer;
    }

    /**
     * Pathfinding khatam hone ke baad jo result popup (overlay) dikhta hai, use banata hai.
     */
    private VBox buildCompletionOverlay() {
        VBox overlay = new VBox(10);
        overlay.setAlignment(Pos.CENTER);
        overlay.setMaxWidth(300);
        overlay.setMaxHeight(160);
        overlay.getStyleClass().add("completion-overlay");
        overlay.setMouseTransparent(false);
        return overlay;
    }

    /**
     * Result overlay (popup) ko path aur time details ke sath screen par dikhata hai.
     */
    private void showCompletionOverlay(boolean pathFound, double totalCost, int steps, double timeMs) {
        completionOverlay.getChildren().clear();

        Label resultLabel;
        if (pathFound) {
            resultLabel = new Label("✅ PATH FOUND!");
            resultLabel.getStyleClass().add("completion-success");
        } else {
            resultLabel = new Label("❌ NO PATH FOUND");
            resultLabel.getStyleClass().add("completion-failure");
        }

        VBox statsBox = new VBox(4);
        statsBox.setAlignment(Pos.CENTER);

        if (pathFound) {
            Label costLine = new Label(String.format("Total Cost: %.1f  |  Steps: %d", totalCost, steps));
            costLine.getStyleClass().add("completion-stats");
            Label timeLine = new Label(String.format("Computed in %.2f ms", timeMs));
            timeLine.getStyleClass().add("completion-stats");
            statsBox.getChildren().addAll(costLine, timeLine);
        } else {
            Label blocked = new Label("The goal is unreachable from the start position.");
            blocked.getStyleClass().add("completion-stats");
            blocked.setWrapText(true);
            statsBox.getChildren().add(blocked);
        }

        Button dismissBtn = new Button("Dismiss");
        dismissBtn.getStyleClass().addAll("action-btn");
        dismissBtn.setOnAction(e -> hideCompletionOverlay());

        completionOverlay.getChildren().addAll(resultLabel, statsBox, dismissBtn);
        completionOverlay.setVisible(true);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(400), completionOverlay);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }

    private void hideCompletionOverlay() {
        FadeTransition fadeOut = new FadeTransition(Duration.millis(300), completionOverlay);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        fadeOut.setOnFinished(e -> completionOverlay.setVisible(false));
        fadeOut.play();
    }

    /**
     * Niche wala status bar banata hai.
     */
    private HBox buildStatusBar() {
        HBox statusBar = new HBox(10);
        statusBar.getStyleClass().add("status-bar");
        statusBar.setPadding(new Insets(6, 14, 6, 14));
        statusBar.setAlignment(Pos.CENTER_LEFT);

        statusLabel = new Label("Ready — Draw obstacles or generate a maze");
        statusLabel.getStyleClass().add("status-text");

        statusBar.getChildren().add(statusLabel);
        return statusBar;
    }


    private void handleMousePress(MouseEvent event) {
        if (visualizer != null && visualizer.isRunning()) return;
        hideCompletionOverlay();

        int col = (int) (event.getX() / renderer.getCellSize());
        int row = (int) (event.getY() / renderer.getCellSize());
        if (!grid.isInBounds(row, col)) return;

        if (event.getButton() == MouseButton.PRIMARY) {
            isDragging = true;
            paintCell(row, col);
        } else if (event.getButton() == MouseButton.SECONDARY) {
            handleStartGoalMove(row, col);
        }
    }

    private void handleMouseDrag(MouseEvent event) {
        if (!isDragging || (visualizer != null && visualizer.isRunning())) return;
        if (event.getButton() != MouseButton.PRIMARY) return;

        int col = (int) (event.getX() / renderer.getCellSize());
        int row = (int) (event.getY() / renderer.getCellSize());
        if (!grid.isInBounds(row, col)) return;

        paintCell(row, col);
    }

    private void handleMouseMove(MouseEvent event) {
        int col = (int) (event.getX() / renderer.getCellSize());
        int row = (int) (event.getY() / renderer.getCellSize());
        if (grid.isInBounds(row, col)) {
            Cell cell = grid.getCell(row, col);
            statusLabel.setText(String.format("Cell [%d, %d] — %s (Cost: %s)  |  Brush: %s",
                    row, col, cell.getType().getDisplayName(),
                    cell.getType() == CellType.WALL ? "∞" : String.valueOf(cell.getTraversalCost()),
                    currentBrush.name()));
        }
    }

    private void paintCell(int row, int col) {
        Cell cell = grid.getCell(row, col);
        if (cell == null) return;
        if (cell.getType() == CellType.START || cell.getType() == CellType.GOAL) return;

        CellType brushType = switch (currentBrush) {
            case WALL -> CellType.WALL;
            case HAZARD -> CellType.HAZARD;
            case PORTAL -> CellType.PORTAL;
            case ERASER -> CellType.EMPTY;
        };

        cell.setType(brushType);
        renderer.clearCell(cell);
        renderer.renderCell(cell, false, false);
    }

    private void handleStartGoalMove(int row, int col) {
        Cell cell = grid.getCell(row, col);
        if (cell == null || cell.getType() == CellType.WALL) return;

        if (movingStart) {
            Cell oldStart = grid.getStartCell();
            grid.setStart(row, col);
            if (oldStart != null) {
                renderer.clearCell(oldStart);
                renderer.renderCell(oldStart, false, false);
            }
            renderer.clearCell(cell);
            renderer.renderCell(cell, false, false);
            agent.reset(cell);
            statusLabel.setText("Start moved to [" + row + ", " + col + "] — Right-click again to move Goal");
        } else {
            Cell oldGoal = grid.getGoalCell();
            grid.setGoal(row, col);
            if (oldGoal != null) {
                renderer.clearCell(oldGoal);
                renderer.renderCell(oldGoal, false, false);
            }
            renderer.clearCell(cell);
            renderer.renderCell(cell, false, false);
            statusLabel.setText("Goal moved to [" + row + ", " + col + "] — Right-click again to move Start");
        }
        movingStart = !movingStart;
    }


    private void onGenerateMaze() {
        if (visualizer != null && visualizer.isRunning()) {
            visualizer.cancel();
        }
        hideCompletionOverlay();
        mazeGenerator.generate(grid);
        agent.reset(grid.getStartCell());
        resetMetrics();
        renderGrid();

        String selected = algoSelector.getSelectionModel().getSelectedItem();
        if ("Auto-Select (Smart)".equals(selected)) {
            SmartAlgorithmSelector.SelectionResult result = algorithmSelector.select(grid);
            algoInfoLabel.setText(result.reason());
            statusLabel.setText("Maze generated — Algorithm auto-selected. Press ▶ Run Agent!");
        } else {
            algoInfoLabel.setText("Manual Selection: " + selected);
            statusLabel.setText("Maze generated — Press ▶ Run Agent!");
        }
    }

    private void onRunAgent() {
        if (visualizer != null && visualizer.isRunning()) return;
        hideCompletionOverlay();

        grid.resetPathState();
        agent.reset(grid.getStartCell());
        resetMetrics();
        renderGrid();

        PathfindingStrategy strategy;
        String selected = algoSelector.getSelectionModel().getSelectedItem();
        if ("Auto-Select (Smart)".equals(selected)) {
            SmartAlgorithmSelector.SelectionResult selection = algorithmSelector.select(grid);
            strategy = selection.strategy();
            algoInfoLabel.setText(selection.reason());
        } else {
            strategy = switch (selected) {
                case "A* Search" -> new com.mazegame.service.pathfinding.AStarPathfinder();
                case "Dijkstra's Algorithm" -> new com.mazegame.service.pathfinding.DijkstraPathfinder();
                case "BFS (Breadth-First)" -> new com.mazegame.service.pathfinding.BFSPathfinder();
                case "DFS (Depth-First)" -> new com.mazegame.service.pathfinding.DFSPathfinder();
                default -> new com.mazegame.service.pathfinding.AStarPathfinder();
            };
            algoInfoLabel.setText("Manual Selection: " + selected);
        }
        statusLabel.setText("Running: " + strategy.getName() + "...");

        PathResult result = strategy.execute(grid, grid.getStartCell(), grid.getGoalCell());

        visualizer = new VisualizerTask(renderer, grid, agent);
        visualizer.setOnNodesExploredUpdate(count ->
                nodesExploredLabel.setText(String.valueOf(count)));
        visualizer.setOnCostDeducted((cost, cell) -> {
            totalCostLabel.setText(String.format("%.1f", agent.getTotalCost()));
            if (cell.getType() == CellType.HAZARD || cell.getType() == CellType.PORTAL) {
                Color c = cell.getType() == CellType.HAZARD ? GameConstants.COLOR_COST_HIGH : GameConstants.COLOR_COST_LOW;
                showFloatingText(cell, String.format("+%.1f", cost), c);
            }
        });
        visualizer.setOnStepUpdate(steps ->
                stepsLabel.setText(String.valueOf(steps)));
        visualizer.setOnPathResult(found -> {
            executionTimeLabel.setText(String.format("%.2f", result.executionTimeMs()));
            showCompletionOverlay(found, agent.getTotalCost(),
                    agent.getStepsCount(), result.executionTimeMs());
        });
        visualizer.setOnComplete(() -> {
            setButtonsDisabled(false);
            if (result.pathFound()) {
                statusLabel.setText("✅ Path found — Cost: " + String.format("%.1f", agent.getTotalCost())
                        + " | Steps: " + agent.getStepsCount());
            } else {
                statusLabel.setText("❌ No path found — Goal is unreachable");
            }
        });

        setButtonsDisabled(true);

        int delayMs = (int) speedSlider.getValue();
        visualizer.visualize(result, delayMs);
    }

    private void onClearPath() {
        if (visualizer != null && visualizer.isRunning()) {
            visualizer.cancel();
        }
        hideCompletionOverlay();
        grid.resetPathState();
        agent.reset(grid.getStartCell());
        resetMetrics();
        renderGrid();
        setButtonsDisabled(false);
        statusLabel.setText("Path cleared — Draw obstacles or run again");
    }

    private void onResetGrid() {
        if (visualizer != null && visualizer.isRunning()) {
            visualizer.cancel();
        }
        hideCompletionOverlay();
        grid.resetAll();
        agent.reset(grid.getStartCell());
        resetMetrics();
        algoInfoLabel.setText("Generate a maze to see selection");
        renderGrid();
        setButtonsDisabled(false);
        statusLabel.setText("Grid reset — Draw obstacles or generate a maze");
    }


    public void showFloatingText(Cell cell, String text, Color color) {
        javafx.scene.text.Text label = new javafx.scene.text.Text(text);
        label.setFont(Font.font("System", FontWeight.BOLD, 14));
        label.setFill(color);
        label.setEffect(new javafx.scene.effect.DropShadow(3, Color.BLACK));
        
        double startX = cell.getCol() * renderer.getCellSize() + renderer.getCellSize() / 2.0 - 10;
        double startY = cell.getRow() * renderer.getCellSize();
        
        label.setX(startX);
        label.setY(startY);
        
        overlayPane.getChildren().add(label);
        
        javafx.animation.TranslateTransition tt = new javafx.animation.TranslateTransition(Duration.millis(800), label);
        tt.setByY(-30);
        
        javafx.animation.FadeTransition ft = new javafx.animation.FadeTransition(Duration.millis(800), label);
        ft.setFromValue(1.0);
        ft.setToValue(0.0);
        
        javafx.animation.ParallelTransition pt = new javafx.animation.ParallelTransition(tt, ft);
        pt.setOnFinished(e -> overlayPane.getChildren().remove(label));
        pt.play();
    }

    private void renderGrid() {
        renderer.renderFullGrid(grid);
    }

    private void resetMetrics() {
        totalCostLabel.setText("—");
        stepsLabel.setText("—");
        nodesExploredLabel.setText("—");
        executionTimeLabel.setText("—");
    }

    private void setButtonsDisabled(boolean disabled) {
        generateBtn.setDisable(disabled);
        runBtn.setDisable(disabled);
        resetBtn.setDisable(disabled);
        clearBtn.setDisable(false);
    }


    private Label createSectionLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("section-label");
        return label;
    }

    private Separator createSeparator() {
        Separator sep = new Separator();
        sep.getStyleClass().add("separator");
        return sep;
    }

    private RadioButton createBrushRadio(String text, ToggleGroup group, boolean selected) {
        RadioButton rb = new RadioButton(text);
        rb.setToggleGroup(group);
        rb.setSelected(selected);
        rb.getStyleClass().add("brush-radio");
        return rb;
    }

    private Button createActionButton(String text, String... styleClasses) {
        Button btn = new Button(text);
        btn.getStyleClass().addAll(styleClasses);
        btn.setMaxWidth(Double.MAX_VALUE);
        return btn;
    }

    private HBox createMetricRow(String labelText, Label valueLabel) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);
        Label label = new Label(labelText);
        label.getStyleClass().add("metric-label");
        row.getChildren().addAll(label, valueLabel);
        return row;
    }

    private Label createMetricValue(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("metric-value");
        return label;
    }

    private HBox createLegendRow(String colorHex, String text) {
        HBox row = new HBox(6);
        row.setAlignment(Pos.CENTER_LEFT);

        Region swatch = new Region();
        swatch.setPrefSize(14, 14);
        swatch.setMinSize(14, 14);
        swatch.setMaxSize(14, 14);
        swatch.setStyle("-fx-background-color: " + colorHex + "; -fx-background-radius: 3;");

        Label label = new Label(text);
        label.getStyleClass().add("legend-text");
        row.getChildren().addAll(swatch, label);
        return row;
    }
}
