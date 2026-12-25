package com.dsa.maze.analytics;

import com.dsa.maze.model.CellType;
import com.dsa.maze.model.Grid;
import com.dsa.maze.model.Position;
import com.dsa.maze.model.SolverResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GridEdgeCaseTest {

    private static Grid allWallGrid(int rows, int cols) {
        Grid grid = new Grid(rows, cols);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid.setType(new Position(r, c), CellType.WALL);
            }
        }
        return grid;
    }

    @Test
    void allWallGridHasNoWalkableCell() {
        Grid grid = allWallGrid(5, 5);
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                assertFalse(grid.isWalkable(new Position(r, c)));
            }
        }
    }

    @Test
    void allWallGridHasNoNeighbors() {
        Grid grid = allWallGrid(5, 5);
        assertTrue(grid.neighbors(new Position(2, 2)).isEmpty());
        assertTrue(grid.neighbors(grid.getStart()).isEmpty());
    }

    @Test
    void cornerCellHasOnlyRightAndDownNeighborsInFixedOrder() {
        Grid grid = new Grid(3, 3);
        List<Position> expected = List.of(new Position(0, 1), new Position(1, 0));
        assertEquals(expected, grid.neighbors(new Position(0, 0)));
    }

    @Test
    void pathCostOfSingleCellPathIsZero() {
        Grid grid = new Grid(3, 3);
        Position only = new Position(1, 1);
        assertEquals(0, grid.pathCost(List.of(only)));
    }

    @Test
    void pathCostCountsEnteredCellsAndSkipsStart() {
        Grid grid = new Grid(1, 4);
        grid.setType(new Position(0, 0), CellType.WATER);
        grid.setType(new Position(0, 1), CellType.MUD);
        grid.setType(new Position(0, 2), CellType.WATER);
        grid.setType(new Position(0, 3), CellType.EMPTY);
        List<Position> path = List.of(
                new Position(0, 0), new Position(0, 1),
                new Position(0, 2), new Position(0, 3));
        assertEquals(3 + 5 + 1, grid.pathCost(path));
    }

    @Test
    void notFoundResultHasEmptyPathAndZeroCost() {
        SolverResult result = SolverResult.notFound("Test", List.of(new Position(0, 0)), 1_000L);
        assertFalse(result.isFound());
        assertTrue(result.getPath().isEmpty());
        assertEquals(0, result.getTotalCost());
        assertEquals(1, result.getNodesExplored());
    }
}