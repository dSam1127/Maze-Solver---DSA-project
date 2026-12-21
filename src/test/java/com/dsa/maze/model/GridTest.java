package com.dsa.maze.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GridTest {

    @Test
    void constructorInitializesEmptyCellsAndDefaultEndpoints() {
        Grid grid = new Grid(4, 5);

        assertEquals(4, grid.getRows());
        assertEquals(5, grid.getCols());
        assertEquals(new Position(0, 0), grid.getStart());
        assertEquals(new Position(3, 4), grid.getGoal());
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 5; c++) {
                assertEquals(CellType.EMPTY, grid.getType(new Position(r, c)));
            }
        }
    }

    @Test
    void constructorRejectsNonPositiveDimensions() {
        assertThrows(IllegalArgumentException.class, () -> new Grid(0, 5));
        assertThrows(IllegalArgumentException.class, () -> new Grid(5, 0));
        assertThrows(IllegalArgumentException.class, () -> new Grid(-2, 3));
        assertThrows(IllegalArgumentException.class, () -> new Grid(3, -1));
    }

    @Test
    void cellTypeWeightsAndWalkabilityMatchContract() {
        assertEquals(1, CellType.EMPTY.getWeight());
        assertEquals(3, CellType.MUD.getWeight());
        assertEquals(5, CellType.WATER.getWeight());
        assertEquals(-1, CellType.WALL.getWeight());

        assertTrue(CellType.EMPTY.isWalkable());
        assertTrue(CellType.MUD.isWalkable());
        assertTrue(CellType.WATER.isWalkable());
        assertFalse(CellType.WALL.isWalkable());
    }

    @Test
    void inBoundsAndWalkabilityHandleNullAndBoundaryCoordinates() {
        Grid grid = new Grid(3, 3);
        grid.setType(new Position(1, 1), CellType.WALL);

        assertFalse(grid.inBounds(null));
        assertFalse(grid.inBounds(new Position(-1, 0)));
        assertFalse(grid.inBounds(new Position(0, -1)));
        assertFalse(grid.inBounds(new Position(3, 0)));
        assertFalse(grid.inBounds(new Position(0, 3)));
        assertTrue(grid.inBounds(new Position(2, 2)));

        assertFalse(grid.isWalkable(null));
        assertFalse(grid.isWalkable(new Position(1, 1)));
        assertFalse(grid.isWalkable(new Position(3, 3)));
        assertTrue(grid.isWalkable(new Position(0, 0)));
    }

    @Test
    void mutatorsValidateBoundsAndNonNullCellType() {
        Grid grid = new Grid(3, 3);

        assertThrows(IllegalArgumentException.class, () -> grid.getType(null));
        assertThrows(IllegalArgumentException.class, () -> grid.getType(new Position(3, 0)));
        assertThrows(IllegalArgumentException.class, () -> grid.setType(new Position(-1, 0), CellType.MUD));
        assertThrows(NullPointerException.class, () -> grid.setType(new Position(0, 0), null));
        assertThrows(IllegalArgumentException.class, () -> grid.setStart(new Position(5, 5)));
        assertThrows(IllegalArgumentException.class, () -> grid.setGoal(null));
        assertThrows(IllegalArgumentException.class, () -> grid.neighbors(null));
        assertThrows(IllegalArgumentException.class, () -> grid.neighbors(new Position(3, 0)));
    }

    @Test
    void neighborsFollowUpRightDownLeftOrderAndExcludeWalls() {
        Grid grid = new Grid(3, 3);
        grid.setType(new Position(1, 2), CellType.WALL);

        List<Position> neighbors = grid.neighbors(new Position(1, 1));

        assertEquals(List.of(
                new Position(0, 1),
                new Position(2, 1),
                new Position(1, 0)
        ), neighbors);
    }

    @Test
    void pathCostExcludesStartAndSumsEnteredCellWeights() {
        Grid grid = new Grid(3, 3);
        grid.setType(new Position(0, 0), CellType.WATER);
        grid.setType(new Position(0, 1), CellType.EMPTY);
        grid.setType(new Position(1, 1), CellType.MUD);
        grid.setType(new Position(1, 2), CellType.WATER);

        List<Position> path = List.of(
                new Position(0, 0),
                new Position(0, 1),
                new Position(1, 1),
                new Position(1, 2)
        );

        assertEquals(9, grid.pathCost(path));
        assertEquals(0, grid.pathCost(List.of(new Position(0, 0))));
        assertEquals(0, grid.pathCost(List.of()));
        assertEquals(0, grid.pathCost(null));
    }

    @Test
    void copyCreatesIndependentDeepClone() {
        Grid original = new Grid(3, 3);
        original.setType(new Position(1, 1), CellType.MUD);
        original.setStart(new Position(0, 1));
        original.setGoal(new Position(2, 1));

        Grid clone = original.copy();
        clone.setType(new Position(1, 1), CellType.WALL);
        clone.setStart(new Position(0, 0));
        clone.setGoal(new Position(2, 2));

        assertEquals(CellType.MUD, original.getType(new Position(1, 1)));
        assertEquals(new Position(0, 1), original.getStart());
        assertEquals(new Position(2, 1), original.getGoal());
    }
}
