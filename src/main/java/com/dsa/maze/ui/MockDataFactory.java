package com.dsa.maze.ui;

import com.dsa.maze.model.CellType;
import com.dsa.maze.model.Grid;
import com.dsa.maze.model.Position;
import com.dsa.maze.model.SolverResult;

import java.util.ArrayList;
import java.util.List;

public class MockDataFactory {

    public static Grid createSampleGrid() {
        int rows = 15;
        int cols = 15;
        Grid grid = new Grid(rows, cols);

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (r == 0 || r == rows - 1 || c == 0 || c == cols - 1) {
                    grid.setType(new Position(r, c), CellType.WALL);
                } else {
                    grid.setType(new Position(r, c), CellType.EMPTY);
                }
            }
        }

        for (int r = 2; r < 11; r++) {
            grid.setType(new Position(r, 4), CellType.WALL);
        }
        grid.setType(new Position(6, 4), CellType.EMPTY);

        for (int c = 6; c <= 10; c++) {
            grid.setType(new Position(5, c), CellType.MUD);
            grid.setType(new Position(8, c), CellType.WATER);
        }

        grid.setStart(new Position(1, 1));
        grid.setGoal(new Position(13, 13));
        return grid;
    }

    public static SolverResult createSampleResult(String algorithmName, Grid grid) {
        List<Position> visited = new ArrayList<>();
        Position start = grid.getStart();
        Position goal = grid.getGoal();

        for (int r = 1; r <= goal.row(); r++) {
            for (int c = 1; c <= goal.col(); c++) {
                Position p = new Position(r, c);
                if (grid.isWalkable(p)) {
                    visited.add(p);
                }
                if (p.equals(goal)) break;
            }
        }

        List<Position> path = new ArrayList<>();
        for (int r = start.row(); r <= goal.row(); r++) {
            Position p = new Position(r, start.col());
            if (grid.isWalkable(p)) path.add(p);
        }
        for (int c = start.col() + 1; c <= goal.col(); c++) {
            Position p = new Position(goal.row(), c);
            if (grid.isWalkable(p)) path.add(p);
        }

        int cost = grid.pathCost(path);
        return new SolverResult(algorithmName, true, visited, path, cost, visited.size(), 450_000L);
    }
}