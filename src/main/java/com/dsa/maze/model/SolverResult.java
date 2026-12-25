package com.dsa.maze.model;

import java.util.List;

public class SolverResult {
    private final String algorithmName;
    private final boolean found;
    private final List<Position> visitedOrder;
    private final List<Position> path;
    private final int totalCost;
    private final long executionTimeNanos;

    public SolverResult(String algorithmName, boolean found, List<Position> visitedOrder,
                        List<Position> path, int totalCost, long executionTimeNanos) {
        this.algorithmName = algorithmName == null ? "" : algorithmName;
        this.found = found;
        this.visitedOrder = visitedOrder == null ? List.of() : List.copyOf(visitedOrder);
        this.path = path == null ? List.of() : List.copyOf(path);
        this.totalCost = found ? totalCost : 0;
        this.executionTimeNanos = Math.max(0L, executionTimeNanos);
    }

    public static SolverResult notFound(String algorithmName, List<Position> visitedOrder, long executionTimeNanos) {
        return new SolverResult(algorithmName, false, visitedOrder, List.of(), 0, executionTimeNanos);
    }

    public String getAlgorithmName() {
        return algorithmName;
    }

    public boolean isFound() {
        return found;
    }

    public List<Position> getVisitedOrder() {
        return visitedOrder;
    }

    public List<Position> getPath() {
        return path;
    }

    public int getTotalCost() {
        return totalCost;
    }

    public int getNodesExplored() {
        return visitedOrder.size();
    }

    public long getExecutionTimeNanos() {
        return executionTimeNanos;
    }

    public double getExecutionTimeMillis() {
        return executionTimeNanos / 1_000_000.0;
    }
}
