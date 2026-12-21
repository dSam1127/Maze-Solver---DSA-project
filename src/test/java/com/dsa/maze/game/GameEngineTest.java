package com.dsa.maze.game;

import com.dsa.maze.analytics.ComparisonResult;
import com.dsa.maze.analytics.ComparisonService;
import com.dsa.maze.generator.MapPresets;
import com.dsa.maze.generator.MazeGenerator;
import com.dsa.maze.model.CellType;
import com.dsa.maze.model.Grid;
import com.dsa.maze.model.Position;
import com.dsa.maze.model.SolverResult;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameEngineTest {

    @Test
    void initializesWithDefaultSolversAndReadyState() {
        GameEngine engine = new GameEngine();

        assertEquals(GameState.READY, engine.getState());
        assertEquals(List.of("BFS", "DFS", "Dijkstra", "A*"), engine.getAvailableSolverNames());
        assertTrue(engine.canEditGrid());
        assertTrue(engine.canStepForward());
    }

    @Test
    void enforcesStateTransitionsAndDrawingRules() {
        Grid grid = new Grid(5, 5);
        grid.setStart(new Position(0, 0));
        grid.setGoal(new Position(4, 4));
        GameEngine engine = new GameEngine(grid, new ComparisonService(0, 1));

        List<GameState> observedStates = new ArrayList<>();
        engine.addListener(new GameListener() {
            @Override
            public void onGridChanged(Grid updated) {
            }

            @Override
            public void onStateChanged(GameState state) {
                observedStates.add(state);
            }

            @Override
            public void onResult(SolverResult result) {
            }

            @Override
            public void onComparison(ComparisonResult result) {
            }
        });

        assertFalse(engine.setCellType(new Position(0, 0), CellType.WALL));
        assertFalse(engine.setCellType(new Position(4, 4), CellType.WALL));
        assertEquals(CellType.EMPTY, engine.getGrid().getType(new Position(0, 0)));
        assertEquals(CellType.EMPTY, engine.getGrid().getType(new Position(4, 4)));

        assertTrue(engine.setCellType(new Position(2, 2), CellType.WALL));
        assertEquals(GameState.EDIT, engine.getState());
        assertEquals(CellType.WALL, engine.getGrid().getType(new Position(2, 2)));
        assertFalse(engine.moveStart(new Position(2, 2)));
        assertTrue(engine.moveStart(new Position(1, 0)));
        assertTrue(engine.moveGoal(new Position(3, 4)));

        engine.reset();
        assertEquals(GameState.READY, engine.getState());
        assertEquals(CellType.WALL, engine.getGrid().getType(new Position(2, 2)));
        assertEquals(new Position(1, 0), engine.getGrid().getStart());
        assertEquals(new Position(3, 4), engine.getGrid().getGoal());

        SolverResult result = engine.solve("BFS");
        assertTrue(result.isFound());
        assertEquals(GameState.RUNNING, engine.getState());
        assertFalse(engine.canEditGrid());
        assertFalse(engine.setCellType(new Position(1, 1), CellType.MUD));
        assertFalse(engine.canStepForward());

        assertTrue(engine.pause());
        assertEquals(GameState.PAUSED, engine.getState());
        assertTrue(engine.canStepForward());
        assertFalse(engine.canEditGrid());

        assertTrue(engine.resume());
        assertEquals(GameState.RUNNING, engine.getState());

        assertTrue(engine.markFinished());
        assertEquals(GameState.FINISHED, engine.getState());
        assertTrue(engine.canEditGrid());

        assertTrue(engine.setCellType(new Position(1, 1), CellType.MUD));
        assertEquals(GameState.EDIT, engine.getState());
        assertNull(engine.getLastResult());
        assertFalse(observedStates.isEmpty());
    }

    @Test
    void loadsPresetsAndGeneratesSeededMazes() {
        GameEngine engine = new GameEngine();

        engine.loadPreset(MapPresets.WEIGHTED_SWAMP);
        assertEquals(GameState.READY, engine.getState());
        ComparisonResult cmp = engine.compare("BFS", "Dijkstra");
        assertTrue(cmp.second().getTotalCost() < cmp.first().getTotalCost());
        assertNotNull(engine.getLastComparison());

        engine.generateMaze(new MazeGenerator(123L), 10, 10, 0.12, 0.2);
        assertEquals(GameState.READY, engine.getState());
        assertEquals(11, engine.getGrid().getRows());
        assertEquals(11, engine.getGrid().getCols());
        assertNull(engine.getLastComparison());
        assertThrows(IllegalArgumentException.class, () -> engine.getSolver("NonExistent"));
    }

    @Test
    void solveAsyncAndCompareAsyncNotifyListenersViaSwingWorker() throws InterruptedException {
        GameEngine engine = new GameEngine(MapPresets.weightedSwamp(), new ComparisonService(0, 2));
        CountDownLatch solveLatch = new CountDownLatch(1);
        CountDownLatch compareLatch = new CountDownLatch(1);
        AtomicReference<SolverResult> asyncResult = new AtomicReference<>();
        AtomicReference<ComparisonResult> asyncComparison = new AtomicReference<>();

        engine.addListener(new GameListener() {
            @Override
            public void onGridChanged(Grid grid) {
            }

            @Override
            public void onStateChanged(GameState state) {
            }

            @Override
            public void onResult(SolverResult result) {
                asyncResult.set(result);
                solveLatch.countDown();
            }

            @Override
            public void onComparison(ComparisonResult result) {
                asyncComparison.set(result);
                compareLatch.countDown();
            }
        });

        engine.solveAsync("A*");
        assertTrue(solveLatch.await(5, TimeUnit.SECONDS));
        assertNotNull(asyncResult.get());
        assertTrue(asyncResult.get().isFound());
        assertEquals("A*", asyncResult.get().getAlgorithmName());

        engine.compareAsync("BFS", "A*");
        assertTrue(compareLatch.await(5, TimeUnit.SECONDS));
        assertNotNull(asyncComparison.get());
        assertTrue(asyncComparison.get().second().getTotalCost() < asyncComparison.get().first().getTotalCost());
    }
}
