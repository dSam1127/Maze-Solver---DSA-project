package com.dsa.maze.ui;

import com.dsa.maze.model.CellType;
import com.dsa.maze.model.Grid;
import com.dsa.maze.model.Position;
import com.dsa.maze.model.SolverResult;

import java.util.List;

public final class MockDataFactory {

    private MockDataFactory() {
    }

    public static Grid createSampleGrid() {
        Grid grid = new Grid(9, 9);
        for (int i = 0; i < 9; i++) {
            grid.setType(new Position(0, i), CellType.WALL);
            grid.setType(new Position(8, i), CellType.WALL);
            grid.setType(new Position(i, 0), CellType.WALL);
            grid.setType(new Position(i, 8), CellType.WALL);
        }
        grid.setType(new Position(2, 2), CellType.WALL);
        grid.setType(new Position(3, 2), CellType.WALL);
        grid.setType(new Position(4, 2), CellType.WALL);
        grid.setType(new Position(4, 4), CellType.WALL);
        grid.setType(new Position(5, 4), CellType.WALL);
        grid.setType(new Position(6, 4), CellType.WALL);

        grid.setType(new Position(1, 3), CellType.MUD);
        grid.setType(new Position(2, 3), CellType.MUD);
        grid.setType(new Position(3, 5), CellType.WATER);
        grid.setType(new Position(4, 5), CellType.WATER);

        grid.setStart(new Position(1, 1));
        grid.setGoal(new Position(7, 7));
        return grid;
    }

    public static SolverResult createSampleResult(Grid grid) {
        List<Position> visited = List.of(
                new Position(1, 1),
                new Position(1, 2),
                new Position(2, 1),
                new Position(1, 3),
                new Position(1, 4),
                new Position(1, 5),
                new Position(2, 5),
                new Position(2, 6),
                new Position(3, 6),
                new Position(4, 6),
                new Position(5, 6),
                new Position(6, 6),
                new Position(7, 6),
                new Position(7, 7)
        );
        List<Position> path = List.of(
                new Position(1, 1),
                new Position(1, 2),
                new Position(1, 3),
                new Position(1, 4),
                new Position(1, 5),
                new Position(2, 5),
                new Position(2, 6),
                new Position(3, 6),
                new Position(4, 6),
                new Position(5, 6),
                new Position(6, 6),
                new Position(7, 6),
                new Position(7, 7)
        );
        return new SolverResult("Mock", true, visited, path, grid.pathCost(path), 350_000L);
    }

    public static SolverResult createNotFoundResult(Grid grid) {
        return SolverResult.notFound("Mock", List.of(grid.getStart()), 120_000L);
    }
}
