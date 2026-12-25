package com.dsa.maze.solver;

import com.dsa.maze.generator.MapPresets;
import com.dsa.maze.generator.MazeGenerator;
import com.dsa.maze.model.CellType;
import com.dsa.maze.model.Grid;
import com.dsa.maze.model.Position;
import com.dsa.maze.model.SolverResult;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeightedSolverAndPresetsTest {

    private final BFSSolver bfs = new BFSSolver();
    private final DFSSolver dfs = new DFSSolver();
    private final DijkstraSolver dijkstra = new DijkstraSolver();
    private final AStarSolver aStar = new AStarSolver();

    @Test
    void solverNamesMatchSpecification() {
        assertEquals("Dijkstra", dijkstra.getName());
        assertEquals("A*", aStar.getName());
    }

    @Test
    void dijkstraAndAStarFindOptimalDetourAroundExpensiveTerrain() {
        Grid grid = MapPresets.weightedSwamp();

        SolverResult bfsResult = bfs.solve(grid);
        SolverResult dijkstraResult = dijkstra.solve(grid);
        SolverResult aStarResult = aStar.solve(grid);

        assertValidFoundResult(grid, bfsResult);
        assertValidFoundResult(grid, dijkstraResult);
        assertValidFoundResult(grid, aStarResult);

        assertEquals(dijkstraResult.getTotalCost(), aStarResult.getTotalCost());
        assertTrue(dijkstraResult.getTotalCost() < bfsResult.getTotalCost());
        assertTrue(aStarResult.getNodesExplored() <= dijkstraResult.getNodesExplored());
    }

    @Test
    void presetsExposeFourDistinctDemoScenarios() {
        assertEquals(4, MapPresets.getPresetNames().size());
        for (String name : MapPresets.getPresetNames()) {
            Grid preset = MapPresets.byName(name);
            assertTrue(preset.getRows() > 0 && preset.getCols() > 0);
            assertTrue(preset.inBounds(preset.getStart()));
            assertTrue(preset.inBounds(preset.getGoal()));
        }
        assertThrows(IllegalArgumentException.class, () -> MapPresets.byName(null));
        assertThrows(IllegalArgumentException.class, () -> MapPresets.byName("Unknown"));

        Grid standard = MapPresets.standardMaze();
        for (MazeSolver solver : List.of(bfs, dfs, dijkstra, aStar)) {
            assertValidFoundResult(standard, solver.solve(standard));
        }

        Grid deadEnd = MapPresets.deadEndTrap();
        SolverResult dfsDeadEnd = dfs.solve(deadEnd);
        SolverResult bfsDeadEnd = bfs.solve(deadEnd);
        assertValidFoundResult(deadEnd, dfsDeadEnd);
        assertValidFoundResult(deadEnd, bfsDeadEnd);
        assertTrue(dfsDeadEnd.getNodesExplored() > bfsDeadEnd.getNodesExplored());

        Grid blocked = MapPresets.blockedMaze();
        for (MazeSolver solver : List.of(bfs, dfs, dijkstra, aStar)) {
            SolverResult res = solver.solve(blocked);
            assertFalse(res.isFound());
            assertTrue(res.getPath().isEmpty());
            assertEquals(0, res.getTotalCost());
        }
    }

    @Test
    void handlesStartEqualsGoalUnreachableAndAllWallGrids() {
        Grid sameEndpoints = new Grid(3, 3);
        Position center = new Position(1, 1);
        sameEndpoints.setStart(center);
        sameEndpoints.setGoal(center);

        Grid allWall = new Grid(3, 3);
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                allWall.setType(new Position(r, c), CellType.WALL);
            }
        }

        for (MazeSolver solver : List.of(dijkstra, aStar)) {
            SolverResult sameResult = solver.solve(sameEndpoints);
            assertTrue(sameResult.isFound());
            assertEquals(List.of(center), sameResult.getVisitedOrder());
            assertEquals(List.of(center), sameResult.getPath());
            assertEquals(0, sameResult.getTotalCost());

            SolverResult wallResult = solver.solve(allWall);
            assertFalse(wallResult.isFound());
            assertTrue(wallResult.getVisitedOrder().isEmpty());
            assertTrue(wallResult.getPath().isEmpty());
            assertEquals(0, wallResult.getTotalCost());

            assertThrows(NullPointerException.class, () -> solver.solve(null));
        }
    }

    @Test
    void crossCheckAllFourSolversAcrossSeededGeneratedMazes() {
        boolean foundStrictlyCheaperThanBfs = false;
        for (long seed = 1L; seed <= 15L; seed++) {
            Grid grid = new MazeGenerator(seed).generate(21, 21, 0.15, 0.35);
            Grid snapshot = grid.copy();

            SolverResult bfsRes = bfs.solve(grid);
            SolverResult dfsRes = dfs.solve(grid);
            SolverResult dijkstraRes = dijkstra.solve(grid);
            SolverResult aStarRes = aStar.solve(grid);

            assertValidFoundResult(grid, bfsRes);
            assertValidFoundResult(grid, dfsRes);
            assertValidFoundResult(grid, dijkstraRes);
            assertValidFoundResult(grid, aStarRes);

            assertEquals(dijkstraRes.getTotalCost(), aStarRes.getTotalCost());
            assertTrue(dijkstraRes.getTotalCost() <= bfsRes.getTotalCost());
            assertTrue(dijkstraRes.getTotalCost() <= dfsRes.getTotalCost());
            assertTrue(bfsRes.getPath().size() <= dfsRes.getPath().size());

            if (dijkstraRes.getTotalCost() < bfsRes.getTotalCost()) {
                foundStrictlyCheaperThanBfs = true;
            }
            assertGridUnchanged(snapshot, grid);
        }
        assertTrue(foundStrictlyCheaperThanBfs);
    }

    private void assertValidFoundResult(Grid grid, SolverResult result) {
        assertTrue(result.isFound());
        List<Position> visited = result.getVisitedOrder();
        List<Position> path = result.getPath();

        assertFalse(visited.isEmpty());
        assertEquals(grid.getStart(), visited.get(0));
        assertEquals(grid.getGoal(), visited.get(visited.size() - 1));
        assertEquals(visited.size(), result.getNodesExplored());

        Set<Position> uniqueVisited = new HashSet<>(visited);
        assertEquals(visited.size(), uniqueVisited.size());

        assertFalse(path.isEmpty());
        assertEquals(grid.getStart(), path.get(0));
        assertEquals(grid.getGoal(), path.get(path.size() - 1));
        for (int i = 0; i < path.size(); i++) {
            assertTrue(grid.isWalkable(path.get(i)));
            if (i > 0) {
                Position prev = path.get(i - 1);
                Position curr = path.get(i);
                int manhattan = Math.abs(prev.row() - curr.row()) + Math.abs(prev.col() - curr.col());
                assertEquals(1, manhattan);
            }
        }
        assertEquals(grid.pathCost(path), result.getTotalCost());
    }

    private void assertGridUnchanged(Grid expected, Grid actual) {
        for (int r = 0; r < expected.getRows(); r++) {
            for (int c = 0; c < expected.getCols(); c++) {
                Position p = new Position(r, c);
                assertEquals(expected.getType(p), actual.getType(p));
            }
        }
    }
}
