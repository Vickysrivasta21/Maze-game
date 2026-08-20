# AI Maze Pathfinder

An intelligent and interactive maze generation and pathfinding visualizer built with **JavaFX**. This application allows users to generate complex mazes, customize them with obstacles and varying terrains (hazards and portals), and watch an autonomous AI agent navigate from start to finish using various pathfinding algorithms.

## Features

*   **Maze Generation:** Uses a Randomized Depth-First Search (Recursive Backtracker) to carve out mazes, with logic to inject random loops for multiple possible paths.
*   **Pathfinding Algorithms:** Supports multiple classical search algorithms:
    *   **A\* Search:** Optimal heuristic-based pathfinding (using Manhattan distance).
    *   **Dijkstra's Algorithm:** Finds the minimum-cost path factoring in hazards and portals.
    *   **Breadth-First Search (BFS):** Explores all nodes evenly to find the shortest path by steps.
    *   **Depth-First Search (DFS):** Deeply explores paths before backtracking.
*   **Smart Algorithm Selector:** Automatically analyzes the grid (wall density, number of weighted cells) and selects the most efficient pathfinding algorithm for the current maze.
*   **Interactive Brush Tools:** Users can left-click and drag on the grid to draw:
    *   🧱 **Walls:** Impassable terrain.
    *   ⚠️ **Hazards:** High-penalty terrain (Cost: 5).
    *   🌀 **Portals:** Low-cost shortcuts (Cost: 0.5).
    *   🧹 **Eraser:** Clears cells back to empty terrain.
*   **Dynamic Start/Goal:** Right-click anywhere on the grid to instantly reposition the Start and Goal cells.
*   **Real-time Visualization:** Watch the algorithms expand nodes (frontier/visited) and visualize the agent traversing the final path. Includes adjustable animation speed.
*   **Performance Metrics:** Tracks total traversal cost, steps taken, total nodes explored, and highly accurate execution time (in milliseconds).
*   **Premium Dark UI:** Fully programmatic UI featuring a sleek dark theme, glassmorphism overlays, animated floating text for costs, and glowing agent effects.

## Tech Stack

*   **Language:** Java (JDK 22+)
*   **UI Framework:** JavaFX
*   **Build Tool:** Maven

## Architecture & Workflow

1.  **Grid Initialization:** A 2D Grid is initialized, mapping out all coordinate cells. The `GameUI` handles the rendering of this grid onto a JavaFX `Canvas`.
2.  **Maze Carving (`MazeGenerator`):** When "Generate Maze" is clicked, the grid is filled with walls. The Recursive Backtracker carves out a perfect maze. Then, random walls are broken to create loops, and Hazards/Portals are scattered onto empty cells to create a weighted graph.
3.  **Pathfinding Strategy:** 
    *   The user selects an algorithm or uses Auto-Select (`SmartAlgorithmSelector`).
    *   The selected strategy implements the `PathfindingStrategy` interface and runs its logic (e.g., A* calculates `fCost = gCost + hCost`).
    *   The algorithm computes the shortest/cheapest path and returns a `PathResult` (containing the execution time, nodes visited, and the final path list).
4.  **Animation (`VisualizerTask`):** The `VisualizerTask` reads the `PathResult` and uses a JavaFX `Timeline` to sequentially highlight the explored cells. Once the goal is reached, it renders the final path and animates the agent moving along it, updating the metrics and floating cost text on the fly.
5.  **Completion:** A glassmorphism overlay fades in, summarizing whether the path was found and displaying the final metrics.

## How to Run

1.  Ensure you have **Java 22** and **Maven** installed.
2.  Clone the repository:
    ```bash
    git clone https://github.com/Vickysrivasta21/Maze-game.git
    cd Maze-game
    ```
3.  Compile and run the application via Maven:
    ```bash
    mvn clean compile javafx:run
    ```

## Controls

*   **Left-Click & Drag:** Draw obstacles (Walls, Hazards, Portals) using the selected brush from the sidebar.
*   **Right-Click:** Alternate between moving the Start position (S) and Goal position (G).
