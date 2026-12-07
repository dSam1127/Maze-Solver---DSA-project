package com.dsa.maze.analytics;

import com.dsa.maze.model.Grid;
import com.dsa.maze.model.SolverResult;
import com.dsa.maze.solver.MazeSolver;

public class ComparisonService {
    private static final int RUNS = 5;

    public ComparisonResult compare(Grid grid, MazeSolver a, MazeSolver b) {
        long totalA = 0;
        long totalB = 0;
        SolverResult resultA = null;
        SolverResult resultB = null;
        for (int i = 0; i < RUNS; i++) {
            resultA = a.solve(grid.copy());
            totalA += resultA.getExecutionTimeNanos();
            resultB = b.solve(grid.copy());
            totalB += resultB.getExecutionTimeNanos();
        }
        return new ComparisonResult(
                resultA,
                resultB,
                resultA.getNodesExplored() - resultB.getNodesExplored(),
                resultA.getPath().size() - resultB.getPath().size(),
                resultA.getTotalCost() - resultB.getTotalCost(),
                (totalA - totalB) / RUNS);
    }
}
