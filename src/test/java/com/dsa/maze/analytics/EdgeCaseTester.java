package com.dsa.maze.analytics;

import com.dsa.maze.game.GameEngine;
import com.dsa.maze.game.GameState;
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
import com.dsa.maze.ui.AnimationController;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EdgeCaseTester {

    private final BFSSolver bfs = new BFSSolver();
    private final DFSSolver dfs = new DFSSolver();
    private final DijkstraSolver dijkstra = new DijkstraSolver();
    private final AStarSolver aStar = new AStarSolver();
    private final List<MazeSolver> allSolvers = List.of(bfs, dfs, dijkstra, aStar);

    @Test
    void startEqualsGoalOnSingleCellAndWeightedGrid() {
        Grid oneByOne = new Grid(1, 1);
        Grid weighted = new Grid(5, 5);
        Position center = new Position(2, 2);
        weighted.setType(center, CellType.WATER);
        weighted.setStart(center);
        weighted.setGoal(center);

        for (Grid grid : List.of(oneByOne, weighted)) {
            for (MazeSolver solver : allSolvers) {
                SolverResult result = solver.solve(grid);
                assertTrue(result.isFound(), solver.getName() + " should find path when start == goal");
                assertEquals(List.of(grid.getStart()), result.getPath());
                assertEquals(List.of(grid.getStart()), result.getVisitedOrder());
                assertEquals(0, result.getTotalCost());
                assertEquals(1, result.getNodesExplored());
            }
        }
    }

    @Test
    void unreachableGoalAndBlockedPresetReturnNotFoundWithZeroCost() {
        Grid blockedPreset = MapPresets.blockedMaze();

        Grid walledGoal = new Grid(5, 5);
        walledGoal.setStart(new Position(0, 0));
        walledGoal.setGoal(new Position(4, 4));
        walledGoal.setType(new Position(4, 4), CellType.WALL);

        for (Grid grid : List.of(blockedPreset, walledGoal)) {
            for (MazeSolver solver : allSolvers) {
                SolverResult result = solver.solve(grid);
                assertFalse(result.isFound(), solver.getName() + " must return notFound");
                assertTrue(result.getPath().isEmpty());
                assertEquals(0, result.getTotalCost());
                assertEquals(result.getVisitedOrder().size(), result.getNodesExplored());
            }
        }
    }

    @Test
    void allWallGridDoesNotThrowAndReturnsEmptyNotFound() {
        Grid allWall = new Grid(7, 7);
        for (int r = 0; r < 7; r++) {
            for (int c = 0; c < 7; c++) {
                allWall.setType(new Position(r, c), CellType.WALL);
            }
        }
        allWall.setStart(new Position(1, 1));
        allWall.setGoal(new Position(5, 5));

        for (MazeSolver solver : allSolvers) {
            SolverResult result = solver.solve(allWall);
            assertFalse(result.isFound());
            assertTrue(result.getPath().isEmpty());
            assertTrue(result.getVisitedOrder().isEmpty());
            assertEquals(0, result.getTotalCost());
            assertEquals(0, result.getNodesExplored());
        }
    }

    @Test
    void resetDuringActiveSingleAndDualAnimationRecoversCleanly() {
        Grid grid = MapPresets.weightedSwamp();
        SolverResult bfsRes = bfs.solve(grid);
        SolverResult aStarRes = aStar.solve(grid);

        AnimationController single = AnimationController.createHeadless(null, null);
        single.load(bfsRes);
        single.play();
        single.getStepLogic().advance(Math.max(1, bfsRes.getNodesExplored() / 2));
        assertTrue(single.getCurrentStep() > 0);

        single.reset();
        assertFalse(single.isPlaying());
        assertEquals(0, single.getCurrentStep());
        assertTrue(single.getVisibleVisited(0).isEmpty());
        assertTrue(single.getVisiblePath(0).isEmpty());
        assertTrue(single.stepForward());
        assertEquals(1, single.getCurrentStep());

        AnimationController dual = AnimationController.createHeadless(null, null);
        dual.load(bfsRes, aStarRes);
        dual.play();
        dual.getStepLogic().advance(5);
        assertEquals(5, dual.getCurrentStep());

        dual.reset();
        assertFalse(dual.isPlaying());
        assertEquals(0, dual.getCurrentStep());
        assertTrue(dual.getVisibleVisited(0).isEmpty());
        assertTrue(dual.getVisibleVisited(1).isEmpty());
        assertTrue(dual.stepForward());
        assertEquals(1, dual.getCurrentStep());
    }

    @Test
    void crossCheckOptimalityAndComparisonConsistencyAcrossFixedSeeds() {
        ComparisonService comparisonService = new ComparisonService(1, 3);

        for (long seed = 100L; seed < 120L; seed++) {
            Grid grid = new MazeGenerator(seed).generate(21, 21, 0.14, 0.30);

            SolverResult bfsRes = bfs.solve(grid);
            SolverResult dfsRes = dfs.solve(grid);
            SolverResult dijkstraRes = dijkstra.solve(grid);
            SolverResult aStarRes = aStar.solve(grid);

            assertTrue(bfsRes.isFound());
            assertTrue(dfsRes.isFound());
            assertTrue(dijkstraRes.isFound());
            assertTrue(aStarRes.isFound());

            assertEquals(dijkstraRes.getTotalCost(), aStarRes.getTotalCost());
            assertTrue(dijkstraRes.getTotalCost() <= bfsRes.getTotalCost());
            assertTrue(dijkstraRes.getTotalCost() <= dfsRes.getTotalCost());

            ComparisonResult cmp = comparisonService.compare(grid, dijkstra, aStar);
            assertEquals(0, cmp.costDiff());
            assertEquals(
                    cmp.first().getNodesExplored() - cmp.second().getNodesExplored(),
                    cmp.exploredDiff()
            );
            assertEquals(
                    cmp.first().getExecutionTimeNanos() - cmp.second().getExecutionTimeNanos(),
                    cmp.timeDiffNanos()
            );
        }
    }

    @Test
    void largeGrid51x51SolvesFastAndPreservesEngineInvariants() {
        Grid large = new MazeGenerator(2026L).generate(51, 51, 0.12, 0.25);

        for (MazeSolver solver : allSolvers) {
            SolverResult result = solver.solve(large);
            assertTrue(result.isFound());
            assertTrue(result.getExecutionTimeMillis() < 250.0,
                    solver.getName() + " took too long on 51x51: " + result.getExecutionTimeMillis() + " ms");
        }

        GameEngine engine = new GameEngine(large, new ComparisonService(0, 1));
        assertFalse(engine.setCellType(large.getStart(), CellType.WALL));
        assertFalse(engine.setCellType(large.getGoal(), CellType.WALL));
        engine.solve("A*");
        assertEquals(GameState.RUNNING, engine.getState());
        assertFalse(engine.setCellType(new Position(1, 2), CellType.MUD));
        engine.reset();
        assertEquals(GameState.READY, engine.getState());
    }
}
