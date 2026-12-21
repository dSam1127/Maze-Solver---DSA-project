package com.dsa.maze.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SolverResultTest {

    @Test
    void preservesValuesAndDefensiveImmutability() {
        List<Position> visited = new ArrayList<>(List.of(new Position(0, 0), new Position(0, 1)));
        List<Position> path = new ArrayList<>(List.of(new Position(0, 0), new Position(0, 1)));

        SolverResult result = new SolverResult("BFS", true, visited, path, 1, 2_500_000L);
        visited.add(new Position(1, 1));
        path.clear();

        assertEquals("BFS", result.getAlgorithmName());
        assertTrue(result.isFound());
        assertEquals(2, result.getNodesExplored());
        assertEquals(2, result.getPath().size());
        assertEquals(1, result.getTotalCost());
        assertEquals(2_500_000L, result.getExecutionTimeNanos());
        assertEquals(2.5, result.getExecutionTimeMillis(), 1e-9);
        assertThrows(UnsupportedOperationException.class, () -> result.getVisitedOrder().add(new Position(2, 2)));
        assertThrows(UnsupportedOperationException.class, () -> result.getPath().add(new Position(2, 2)));
    }

    @Test
    void notFoundFactorySetsEmptyPathAndZeroCost() {
        SolverResult result = SolverResult.notFound("DFS", List.of(new Position(0, 0)), 1_000L);

        assertEquals("DFS", result.getAlgorithmName());
        assertFalse(result.isFound());
        assertEquals(1, result.getNodesExplored());
        assertTrue(result.getPath().isEmpty());
        assertEquals(0, result.getTotalCost());
        assertEquals(1_000L, result.getExecutionTimeNanos());
    }

    @Test
    void normalizesNullCollectionsNegativeTimeAndNotFoundCost() {
        SolverResult result = new SolverResult(null, false, null, null, 42, -10L);

        assertEquals("", result.getAlgorithmName());
        assertFalse(result.isFound());
        assertTrue(result.getVisitedOrder().isEmpty());
        assertTrue(result.getPath().isEmpty());
        assertEquals(0, result.getNodesExplored());
        assertEquals(0, result.getTotalCost());
        assertEquals(0L, result.getExecutionTimeNanos());
    }
}
