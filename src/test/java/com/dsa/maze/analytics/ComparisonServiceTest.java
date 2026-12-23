package com.dsa.maze.analytics;

import com.dsa.maze.model.CellType;
import com.dsa.maze.model.Grid;
import com.dsa.maze.model.Position;
import com.dsa.maze.model.SolverResult;
import com.dsa.maze.solver.MazeSolver;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ComparisonServiceTest {

    @Test
    void compareRunsWarmupAndMeasuredIterationsAndComputesConsistentDiffs() {
        Grid grid = new Grid(3, 3);
        AtomicInteger callsA = new AtomicInteger();
        AtomicInteger callsB = new AtomicInteger();

        MazeSolver solverA = new MazeSolver() {
            @Override
            public String getName() {
                return "AlgoA";
            }

            @Override
            public SolverResult solve(Grid g) {
                callsA.incrementAndGet();
                List<Position> visited = List.of(
                        new Position(0, 0), new Position(0, 1), new Position(0, 2), new Position(1, 2), new Position(2, 2)
                );
                List<Position> path = List.of(
                        new Position(0, 0), new Position(0, 1), new Position(0, 2), new Position(1, 2), new Position(2, 2)
                );
                return new SolverResult(getName(), true, visited, path, 8, 100L);
            }
        };

        MazeSolver solverB = new MazeSolver() {
            @Override
            public String getName() {
                return "AlgoB";
            }

            @Override
            public SolverResult solve(Grid g) {
                callsB.incrementAndGet();
                List<Position> visited = List.of(new Position(0, 0), new Position(1, 1), new Position(2, 2));
                List<Position> path = List.of(new Position(0, 0), new Position(1, 1), new Position(2, 2));
                return new SolverResult(getName(), true, visited, path, 4, 200L);
            }
        };

        ComparisonService service = new ComparisonService(2, 4);
        ComparisonResult result = service.compare(grid, solverA, solverB);

        assertEquals(6, callsA.get());
        assertEquals(6, callsB.get());
        assertEquals("AlgoA", result.first().getAlgorithmName());
        assertEquals("AlgoB", result.second().getAlgorithmName());
        assertEquals(2, result.exploredDiff());
        assertEquals(2, result.pathLengthDiff());
        assertEquals(4, result.costDiff());
        assertEquals(
                result.first().getExecutionTimeNanos() - result.second().getExecutionTimeNanos(),
                result.timeDiffNanos()
        );
        assertTrue(result.first().getExecutionTimeNanos() >= 0);
        assertTrue(result.second().getExecutionTimeNanos() >= 0);
    }

    @Test
    void compareProtectsOriginalGridFromMutation() {
        Grid grid = new Grid(3, 3);
        Position target = new Position(1, 1);

        MazeSolver mutatingSolver = new MazeSolver() {
            @Override
            public String getName() {
                return "Mutator";
            }

            @Override
            public SolverResult solve(Grid g) {
                g.setType(target, CellType.WALL);
                return new SolverResult(getName(), true, List.of(g.getStart()), List.of(g.getStart()), 0, 10L);
            }
        };

        ComparisonService service = new ComparisonService(1, 2);
        service.compare(grid, mutatingSolver, mutatingSolver);

        assertEquals(CellType.EMPTY, grid.getType(target));
    }

    @Test
    void validatesConstructorAndCompareArguments() {
        assertThrows(IllegalArgumentException.class, () -> new ComparisonService(-1, 5));
        assertThrows(IllegalArgumentException.class, () -> new ComparisonService(0, 0));

        ComparisonService service = new ComparisonService();
        Grid grid = new Grid(2, 2);
        MazeSolver dummy = new MazeSolver() {
            @Override
            public String getName() {
                return "Dummy";
            }

            @Override
            public SolverResult solve(Grid g) {
                return SolverResult.notFound(getName(), List.of(), 0L);
            }
        };

        assertThrows(NullPointerException.class, () -> service.compare(null, dummy, dummy));
        assertThrows(NullPointerException.class, () -> service.compare(grid, null, dummy));
        assertThrows(NullPointerException.class, () -> service.compare(grid, dummy, null));
    }
}
