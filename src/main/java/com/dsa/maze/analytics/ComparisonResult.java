package com.dsa.maze.analytics;

import com.dsa.maze.model.SolverResult;

public record ComparisonResult(SolverResult first, SolverResult second, int exploredDiff,
                               int pathLengthDiff, int costDiff, long timeDiffNanos) {
}
