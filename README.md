# Maze Solver — DSA Project (Java 17 & Swing)

An interactive application for visualizing and comparing pathfinding algorithms in weighted-terrain mazes, built with **Java 17**, **Java Swing**, **Maven**, and **JUnit 5**.

## Key Features
- **Algorithm Visualizer (4 Algorithms)**: Visualizes step-by-step cell exploration (`visitedOrder`) and the final path (`path`) for **BFS**, **DFS**, **Dijkstra**, and **A\*** (Manhattan heuristic).
- **Step Controls**: Supports `Play`, `Pause`, `Step Forward`, `Reset`, and a real-time animation speed slider.
- **Maze Generation & 4 Preset Maps**:
  - `MazeGenerator`: Iterative Recursive Backtracker (using `Deque`, non-recursive), rounds even dimensions up to odd, removes walls based on `loopRatio` to create multiple routes, and scatters `MUD`/`WATER` terrain based on `terrainRatio`.
  - `MapPresets`: 4 fixed demo scenarios (`Standard Maze`, `Dead-End Trap`, `Weighted Swamp`, `Blocked Maze`).
- **Interactive Map Editing**: Click or drag with the mouse to toggle `WALL` cells, paint `MUD` (3), `WATER` (5), or `EMPTY` (1) terrain, or drag `START`/`GOAL` directly on the grid.
- **Side-by-Side Comparison**: Runs synchronized animations for 2 algorithms on the same map and reports metric differences (`Nodes Explored`, `Path Length`, `Total Cost`, and averaged execution time in `ms`).
- **Manual Play & Fog of War**: Move the player manually with **WASD / Arrow keys**, toggle **Fog of War (radius 2)**, and compare the player's total cost against `Dijkstra`'s optimal path upon reaching the goal.

## Terrain Weights

| Cell Type | Weight | Walkable |
| :--- | :---: | :---: |
| `EMPTY` | `1` | Yes |
| `MUD` | `3` | Yes |
| `WATER` | `5` | Yes |
| `WALL` | `-1` | No |

> Movement cost is counted upon entering a cell (excluding the `START` cell), ensuring the total path cost equals `grid.pathCost(path)`.

## Project Structure

```text
src/
├── main/java/com/dsa/maze/
│   ├── Main.java                  # Swing application entry point on the EDT
│   ├── model/                     # Position, CellType, Grid, SolverResult
│   ├── solver/                    # MazeSolver, StubSolver, BFSSolver, DFSSolver, DijkstraSolver, AStarSolver
│   ├── generator/                 # MazeGenerator, MapPresets
│   ├── game/                      # GameEngine, GameState, GameListener, PlayerController
│   ├── analytics/                 # ComparisonService, ComparisonResult
│   └── ui/                        # MainFrame, MazePanel, ControlPanel, MetricsPanel, AnimationController, MockDataFactory
└── test/java/com/dsa/maze/        # JUnit 5 test suite (model, solver, generator, game, ui, analytics, EdgeCaseTester)
```

## Requirements & Running

- **Requirements**: JDK 17+, Maven 3.8+
- **Run the JUnit 5 test suite**:
  ```bash
  mvn test
  ```
- **Launch the Swing application**:
  ```bash
  mvn exec:java
  ```

## Manual Swing UI Testing Checklist
1. Launch the application, load each of the 4 preset maps (`Standard Maze`, `Dead-End Trap`, `Weighted Swamp`, `Blocked Maze`), and run all 4 algorithms (`BFS`, `DFS`, `Dijkstra`, `A*`).
2. On `Weighted Swamp`, enable **Compare 2 Algorithms** (`BFS` vs `A*`): confirm both panels animate in sync and `A*` detours around the swamp with a lower `Total Cost` than `BFS`.
3. On `Blocked Maze`, confirm the `Metrics` panel displays `No Path` and `Total Cost: N/A`.
4. Click `Play`, adjust the speed slider mid-run, click `Pause`, step through with `Step Forward`, and click `Reset` (keeping the current map while clearing previous results).
5. Draw walls/mud/water, attempt to place `WALL` over `START`/`GOAL` (must be blocked), and drag `START`/`GOAL` to other walkable cells; verify editing is disabled during `RUNNING` and `PAUSED`.
6. Generate a random `51×51` maze and verify smooth animation at high speed.
7. Enable `Fog of War (radius 2)` and click `Play Manually`, navigate to `GOAL` using **WASD / Arrow keys**, and confirm the completion dialog compares the player's cost with `Dijkstra`.
