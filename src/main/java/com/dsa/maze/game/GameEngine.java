package com.dsa.maze.game;

import com.dsa.maze.analytics.ComparisonResult;
import com.dsa.maze.analytics.ComparisonService;
import com.dsa.maze.generator.MapPresets;
import com.dsa.maze.generator.MazeGenerator;
import com.dsa.maze.model.CellType;
import com.dsa.maze.model.Grid;
import com.dsa.maze.model.Position;
import com.dsa.maze.model.SolverResult;
import com.dsa.maze.solver.AStarSolver;
import com.dsa.maze.solver.BFSSolver;
import com.dsa.maze.solver.DFSSolver;
import com.dsa.maze.solver.DijkstraSolver;
import com.dsa.maze.solver.MazeSolver;

import javax.swing.SwingWorker;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicLong;

public class GameEngine {

    private final Map<String, MazeSolver> solvers = new LinkedHashMap<>();
    private final ComparisonService comparisonService;
    private final List<GameListener> listeners = new CopyOnWriteArrayList<>();
    private final AtomicLong requestSequence = new AtomicLong(0L);
    private final PlayerController playerController = new PlayerController();

    private Grid grid;
    private GameState state;
    private SolverResult lastResult;
    private ComparisonResult lastComparison;
    private SwingWorker<?, ?> activeWorker;
    private boolean fogOfWarEnabled;

    public GameEngine() {
        this(MapPresets.standardMaze(), new ComparisonService());
    }

    public GameEngine(Grid initialGrid, ComparisonService comparisonService) {
        Objects.requireNonNull(initialGrid, "Initial grid must not be null");
        Objects.requireNonNull(comparisonService, "ComparisonService must not be null");
        this.grid = initialGrid.copy();
        this.comparisonService = comparisonService;
        this.state = GameState.READY;
        registerDefaultSolvers();
    }

    private void registerDefaultSolvers() {
        registerSolver(new BFSSolver());
        registerSolver(new DFSSolver());
        registerSolver(new DijkstraSolver());
        registerSolver(new AStarSolver());
    }

    public void registerSolver(MazeSolver solver) {
        Objects.requireNonNull(solver, "Solver must not be null");
        solvers.put(solver.getName(), solver);
    }

    public List<String> getAvailableSolverNames() {
        return List.copyOf(solvers.keySet());
    }

    public MazeSolver getSolver(String name) {
        MazeSolver solver = solvers.get(name);
        if (solver == null) {
            throw new IllegalArgumentException("Unknown solver: " + name);
        }
        return solver;
    }

    public Map<String, MazeSolver> getSolvers() {
        return Collections.unmodifiableMap(solvers);
    }

    public void addListener(GameListener listener) {
        Objects.requireNonNull(listener, "Listener must not be null");
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(GameListener listener) {
        listeners.remove(listener);
    }

    public Grid getGrid() {
        return grid.copy();
    }

    public GameState getState() {
        return state;
    }

    public SolverResult getLastResult() {
        return lastResult;
    }

    public ComparisonResult getLastComparison() {
        return lastComparison;
    }

    public boolean canEditGrid() {
        return state.canEditGrid();
    }

    public boolean canStepForward() {
        return state.canStepForward();
    }

    public void loadGrid(Grid newGrid) {
        Objects.requireNonNull(newGrid, "Grid must not be null");
        cancelActiveWorker();
        playerController.stop();
        this.grid = newGrid.copy();
        clearResults();
        setState(GameState.READY);
        notifyGridChanged();
    }

    public void loadPreset(String presetName) {
        loadGrid(MapPresets.byName(presetName));
    }

    public void generateMaze(int rows, int cols, double loopRatio, double terrainRatio) {
        generateMaze(new MazeGenerator(), rows, cols, loopRatio, terrainRatio);
    }

    public void generateMaze(MazeGenerator generator, int rows, int cols, double loopRatio, double terrainRatio) {
        Objects.requireNonNull(generator, "MazeGenerator must not be null");
        loadGrid(generator.generate(rows, cols, loopRatio, terrainRatio));
    }

    public boolean setCellType(Position pos, CellType type) {
        if (!state.canEditGrid() || pos == null || type == null || !grid.inBounds(pos)) {
            return false;
        }
        if (type == CellType.WALL && (pos.equals(grid.getStart()) || pos.equals(grid.getGoal()))) {
            return false;
        }
        if (grid.getType(pos) == type && state == GameState.EDIT && lastResult == null && lastComparison == null) {
            return false;
        }
        grid.setType(pos, type);
        clearResults();
        setState(GameState.EDIT);
        notifyGridChanged();
        return true;
    }

    public boolean moveStart(Position pos) {
        if (!state.canEditGrid() || pos == null || !grid.isWalkable(pos)) {
            return false;
        }
        if (pos.equals(grid.getStart()) && state == GameState.EDIT && lastResult == null && lastComparison == null) {
            return false;
        }
        grid.setStart(pos);
        clearResults();
        setState(GameState.EDIT);
        notifyGridChanged();
        return true;
    }

    public boolean moveGoal(Position pos) {
        if (!state.canEditGrid() || pos == null || !grid.isWalkable(pos)) {
            return false;
        }
        if (pos.equals(grid.getGoal()) && state == GameState.EDIT && lastResult == null && lastComparison == null) {
            return false;
        }
        grid.setGoal(pos);
        clearResults();
        setState(GameState.EDIT);
        notifyGridChanged();
        return true;
    }

    public void reset() {
        cancelActiveWorker();
        playerController.stop();
        clearResults();
        setState(GameState.READY);
    }

    public boolean pause() {
        if (state != GameState.RUNNING && state != GameState.READY) {
            return false;
        }
        setState(GameState.PAUSED);
        return true;
    }

    public boolean resume() {
        if (state != GameState.PAUSED) {
            return false;
        }
        setState(GameState.RUNNING);
        return true;
    }

    public boolean markFinished() {
        if (state != GameState.RUNNING && state != GameState.PAUSED && state != GameState.PLAYING) {
            return false;
        }
        setState(GameState.FINISHED);
        return true;
    }

    public boolean startPlaying() {
        return startPlaying(fogOfWarEnabled);
    }

    public boolean startPlaying(boolean fogOfWar) {
        if (!state.canEditGrid() || !grid.isWalkable(grid.getStart())) {
            return false;
        }
        cancelActiveWorker();
        clearResults();
        this.fogOfWarEnabled = fogOfWar;
        playerController.start(grid, fogOfWar);
        setState(GameState.PLAYING);
        if (playerController.isGoalReached()) {
            completeManualPlay();
        }
        return true;
    }

    public boolean movePlayer(PlayerController.Direction direction) {
        if (state != GameState.PLAYING) {
            return false;
        }
        boolean moved = playerController.move(direction);
        if (moved && playerController.isGoalReached()) {
            completeManualPlay();
        }
        return moved;
    }

    public void setFogOfWarEnabled(boolean enabled) {
        this.fogOfWarEnabled = enabled;
        playerController.setFogEnabled(enabled);
    }

    public boolean isFogOfWarEnabled() {
        return fogOfWarEnabled;
    }

    public PlayerController getPlayerController() {
        return playerController;
    }

    public Set<Position> getRevealedCells() {
        if (state == GameState.PLAYING && fogOfWarEnabled) {
            return playerController.getRevealedCells();
        }
        return null;
    }

    private void completeManualPlay() {
        SolverResult optimal = getSolver("Dijkstra").solve(grid.copy());
        this.lastResult = optimal;
        notifyResult(optimal);
        setState(GameState.FINISHED);
    }

    public SolverResult solve(String solverName) {
        return solve(getSolver(solverName));
    }

    public SolverResult solve(MazeSolver solver) {
        Objects.requireNonNull(solver, "Solver must not be null");
        cancelActiveWorker();
        playerController.stop();
        clearResults();
        setState(GameState.RUNNING);
        SolverResult result = solver.solve(grid.copy());
        this.lastResult = result;
        notifyResult(result);
        return result;
    }

    public ComparisonResult compare(String firstSolverName, String secondSolverName) {
        return compare(getSolver(firstSolverName), getSolver(secondSolverName));
    }

    public ComparisonResult compare(MazeSolver first, MazeSolver second) {
        Objects.requireNonNull(first, "First solver must not be null");
        Objects.requireNonNull(second, "Second solver must not be null");
        cancelActiveWorker();
        playerController.stop();
        clearResults();
        setState(GameState.RUNNING);
        ComparisonResult comparison = comparisonService.compare(grid.copy(), first, second);
        this.lastComparison = comparison;
        notifyComparison(comparison);
        return comparison;
    }

    public void solveAsync(String solverName) {
        solveAsync(getSolver(solverName));
    }

    public void solveAsync(MazeSolver solver) {
        Objects.requireNonNull(solver, "Solver must not be null");
        cancelActiveWorker();
        playerController.stop();
        clearResults();
        setState(GameState.RUNNING);

        long requestId = requestSequence.incrementAndGet();
        Grid snapshot = grid.copy();

        SwingWorker<SolverResult, Void> worker = new SwingWorker<>() {
            @Override
            protected SolverResult doInBackground() {
                return solver.solve(snapshot);
            }

            @Override
            protected void done() {
                if (isCancelled() || requestSequence.get() != requestId) {
                    return;
                }
                try {
                    SolverResult result = get();
                    lastResult = result;
                    notifyResult(result);
                } catch (CancellationException ignored) {
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    throw new IllegalStateException("Solver execution failed", e.getCause());
                }
            }
        };
        this.activeWorker = worker;
        worker.execute();
    }

    public void compareAsync(String firstSolverName, String secondSolverName) {
        compareAsync(getSolver(firstSolverName), getSolver(secondSolverName));
    }

    public void compareAsync(MazeSolver first, MazeSolver second) {
        Objects.requireNonNull(first, "First solver must not be null");
        Objects.requireNonNull(second, "Second solver must not be null");
        cancelActiveWorker();
        playerController.stop();
        clearResults();
        setState(GameState.RUNNING);

        long requestId = requestSequence.incrementAndGet();
        Grid snapshot = grid.copy();

        SwingWorker<ComparisonResult, Void> worker = new SwingWorker<>() {
            @Override
            protected ComparisonResult doInBackground() {
                return comparisonService.compare(snapshot, first, second);
            }

            @Override
            protected void done() {
                if (isCancelled() || requestSequence.get() != requestId) {
                    return;
                }
                try {
                    ComparisonResult comparison = get();
                    lastComparison = comparison;
                    notifyComparison(comparison);
                } catch (CancellationException ignored) {
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    throw new IllegalStateException("Comparison execution failed", e.getCause());
                }
            }
        };
        this.activeWorker = worker;
        worker.execute();
    }

    private void cancelActiveWorker() {
        requestSequence.incrementAndGet();
        if (activeWorker != null) {
            activeWorker.cancel(true);
            activeWorker = null;
        }
    }

    private void clearResults() {
        this.lastResult = null;
        this.lastComparison = null;
    }

    private void setState(GameState nextState) {
        this.state = nextState;
        notifyStateChanged(nextState);
    }

    private void notifyGridChanged() {
        Grid snapshot = grid.copy();
        for (GameListener listener : listeners) {
            listener.onGridChanged(snapshot);
        }
    }

    private void notifyStateChanged(GameState newState) {
        for (GameListener listener : listeners) {
            listener.onStateChanged(newState);
        }
    }

    private void notifyResult(SolverResult result) {
        for (GameListener listener : listeners) {
            listener.onResult(result);
        }
    }

    private void notifyComparison(ComparisonResult comparison) {
        for (GameListener listener : listeners) {
            listener.onComparison(comparison);
        }
    }
}
