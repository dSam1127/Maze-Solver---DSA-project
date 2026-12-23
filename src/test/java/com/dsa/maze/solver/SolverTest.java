package com.dsa.maze.solver;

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

class SolverTest {

    private final BFSSolver bfs = new BFSSolver();
    private final DFSSolver dfs = new DFSSolver();

    @Test
    void solverNamesMatchSpecification() {
        assertEquals("BFS", bfs.getName());
        assertEquals("DFS", dfs.getName());
    }

    @Test
    void bfsFindsShortestStepPathAndRespectsContract() {
        Grid grid = new Grid(4, 5);
        grid.setStart(new Position(0, 0));
        grid.setGoal(new Position(3, 4));
        grid.setType(new Position(0, 2), CellType.WALL);
        grid.setType(new Position(1, 2), CellType.WALL);
        grid.setType(new Position(2, 2), CellType.WALL);
        grid.setType(new Position(3, 2), CellType.MUD);

        SolverResult result = bfs.solve(grid);

        assertValidFoundResult(grid, result);
        assertEquals(8, result.getPath().size());
        assertEquals(9, result.getTotalCost());
    }

    @Test
    void dfsFollowsGridDirectionsOrderDeterministically() {
        Grid grid = new Grid(3, 3);
        grid.setStart(new Position(1, 1));
        grid.setGoal(new Position(0, 1));

        SolverResult result = dfs.solve(grid);

        assertValidFoundResult(grid, result);
        assertEquals(List.of(new Position(1, 1), new Position(0, 1)), result.getVisitedOrder());
        assertEquals(List.of(new Position(1, 1), new Position(0, 1)), result.getPath());
    }

    @Test
    void dfsFindsValidPathAroundWalls() {
        Grid grid = new Grid(5, 5);
        grid.setStart(new Position(0, 0));
        grid.setGoal(new Position(4, 4));
        grid.setType(new Position(0, 1), CellType.WALL);
        grid.setType(new Position(1, 1), CellType.WALL);
        grid.setType(new Position(2, 1), CellType.WALL);
        grid.setType(new Position(3, 1), CellType.WALL);
        grid.setType(new Position(4, 2), CellType.WATER);

        SolverResult result = dfs.solve(grid);

        assertValidFoundResult(grid, result);
    }

    @Test
    void handlesStartEqualsGoalForBothSolvers() {
        Grid grid = new Grid(3, 3);
        Position pos = new Position(1, 1);
        grid.setStart(pos);
        grid.setGoal(pos);

        for (MazeSolver solver : List.of(bfs, dfs)) {
            SolverResult result = solver.solve(grid);
            assertTrue(result.isFound());
            assertEquals(List.of(pos), result.getVisitedOrder());
            assertEquals(List.of(pos), result.getPath());
            assertEquals(0, result.getTotalCost());
            assertEquals(1, result.getNodesExplored());
        }
    }

    @Test
    void handlesUnreachableGoalAndAllWallGrid() {
        Grid blocked = new Grid(3, 3);
        blocked.setStart(new Position(0, 0));
        blocked.setGoal(new Position(2, 2));
        blocked.setType(new Position(0, 1), CellType.WALL);
        blocked.setType(new Position(1, 0), CellType.WALL);

        Grid allWall = new Grid(3, 3);
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                allWall.setType(new Position(r, c), CellType.WALL);
            }
        }

        for (MazeSolver solver : List.of(bfs, dfs)) {
            SolverResult blockedResult = solver.solve(blocked);
            assertFalse(blockedResult.isFound());
            assertTrue(blockedResult.getPath().isEmpty());
            assertEquals(0, blockedResult.getTotalCost());
            assertEquals(List.of(new Position(0, 0)), blockedResult.getVisitedOrder());

            SolverResult allWallResult = solver.solve(allWall);
            assertFalse(allWallResult.isFound());
            assertTrue(allWallResult.getPath().isEmpty());
            assertTrue(allWallResult.getVisitedOrder().isEmpty());
            assertEquals(0, allWallResult.getTotalCost());
        }
    }

    @Test
    void solversAreStatelessAndDoNotMutateInputGrid() {
        Grid grid = new Grid(4, 4);
        grid.setType(new Position(1, 1), CellType.MUD);
        grid.setType(new Position(2, 2), CellType.WATER);
        grid.setType(new Position(1, 2), CellType.WALL);
        Grid snapshot = grid.copy();

        for (MazeSolver solver : List.of(bfs, dfs)) {
            SolverResult first = solver.solve(grid);
            SolverResult second = solver.solve(grid);

            assertEquals(first.isFound(), second.isFound());
            assertEquals(first.getVisitedOrder(), second.getVisitedOrder());
            assertEquals(first.getPath(), second.getPath());
            assertEquals(first.getTotalCost(), second.getTotalCost());
            assertGridEquals(snapshot, grid);
            assertThrows(NullPointerException.class, () -> solver.solve(null));
        }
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

    private void assertGridEquals(Grid expected, Grid actual) {
        assertEquals(expected.getRows(), actual.getRows());
        assertEquals(expected.getCols(), actual.getCols());
        assertEquals(expected.getStart(), actual.getStart());
        assertEquals(expected.getGoal(), actual.getGoal());
        for (int r = 0; r < expected.getRows(); r++) {
            for (int c = 0; c < expected.getCols(); c++) {
                Position p = new Position(r, c);
                assertEquals(expected.getType(p), actual.getType(p));
            }
        }
    }
}
