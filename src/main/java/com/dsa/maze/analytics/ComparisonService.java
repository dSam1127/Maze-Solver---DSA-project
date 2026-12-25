package com.dsa.maze.analytics;

import com.dsa.maze.model.Grid;
import com.dsa.maze.model.SolverResult;
import com.dsa.maze.solver.MazeSolver;

import java.util.Objects;

public class ComparisonService {
    private static final int DEFAULT_WARMUP_RUNS = 2;
    private static final int DEFAULT_MEASURED_RUNS = 5;

    private final int warmupRuns;
    private final int measuredRuns;

    public ComparisonService() {
        this(DEFAULT_WARMUP_RUNS, DEFAULT_MEASURED_RUNS);
    }

    public ComparisonService(int warmupRuns, int measuredRuns) {
        if (warmupRuns < 0) {
            throw new IllegalArgumentException("warmupRuns must be non-negative");
        }
        if (measuredRuns <= 0) {
            throw new IllegalArgumentException("measuredRuns must be positive");
        }
        this.warmupRuns = warmupRuns;
        this.measuredRuns = measuredRuns;
    }

    public ComparisonResult compare(Grid grid, MazeSolver a, MazeSolver b) {
        Objects.requireNonNull(grid, "Grid must not be null");
        Objects.requireNonNull(a, "First solver must not be null");
        Objects.requireNonNull(b, "Second solver must not be null");

        for (int i = 0; i < warmupRuns; i++) {
            a.solve(grid.copy());
            b.solve(grid.copy());
        }

        long totalA = 0;
        long totalB = 0;
        SolverResult resultA = null;
        SolverResult resultB = null;
        for (int i = 0; i < measuredRuns; i++) {
            Grid copyA = grid.copy();
            long startA = System.nanoTime();
            resultA = a.solve(copyA);
            totalA += System.nanoTime() - startA;

            Grid copyB = grid.copy();
            long startB = System.nanoTime();
            resultB = b.solve(copyB);
            totalB += System.nanoTime() - startB;
        }

        long avgTimeA = totalA / measuredRuns;
        long avgTimeB = totalB / measuredRuns;
        SolverResult averagedA = withExecutionTime(resultA, avgTimeA);
        SolverResult averagedB = withExecutionTime(resultB, avgTimeB);

        return new ComparisonResult(
                averagedA,
                averagedB,
                averagedA.getNodesExplored() - averagedB.getNodesExplored(),
                averagedA.getPath().size() - averagedB.getPath().size(),
                averagedA.getTotalCost() - averagedB.getTotalCost(),
                avgTimeA - avgTimeB);
    }

    private SolverResult withExecutionTime(SolverResult source, long executionTimeNanos) {
        return new SolverResult(
                source.getAlgorithmName(),
                source.isFound(),
                source.getVisitedOrder(),
                source.getPath(),
                source.getTotalCost(),
                executionTimeNanos);
    }
}
