package com.dsa.maze.solver;

import com.dsa.maze.model.Grid;
import com.dsa.maze.model.Position;
import com.dsa.maze.model.SolverResult;

import java.util.ArrayList;
import java.util.List;

public class StubSolver implements MazeSolver {
    @Override
    public String getName() {
        return "Stub";
    }

    @Override
    public SolverResult solve(Grid grid) {
        long begin = System.nanoTime();
        List<Position> visited = new ArrayList<>();
        visited.add(grid.getStart());
        visited.add(grid.getGoal());
        List<Position> path = List.of(grid.getStart(), grid.getGoal());
        return new SolverResult(getName(), true, visited, path, 0, System.nanoTime() - begin);
    }
}
