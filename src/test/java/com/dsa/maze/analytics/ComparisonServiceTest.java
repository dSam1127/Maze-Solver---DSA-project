package com.dsa.maze.analytics;

import com.dsa.maze.model.Grid;
import com.dsa.maze.model.Position;
import com.dsa.maze.model.SolverResult;
import com.dsa.maze.solver.MazeSolver;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ComparisonServiceTest {

    private static MazeSolver fixedSolver(String name, int visited, int pathLen, int cost, long nanos) {
        return new MazeSolver() {
            @Override
            public String getName() {
                return name;
            }

            @Override
            public SolverResult solve(Grid grid) {
                Position p = new Position(0, 0);
                List<Position> v = Collections.nCopies(visited, p);
                List<Position> path = Collections.nCopies(pathLen, p);
                return new SolverResult(name, pathLen > 0, v, path, cost, nanos);
            }
        };
    }

    @Test
    void diffsAreFirstMinusSecond() {
        MazeSolver a = fixedSolver("A", 10, 4, 7, 2_000L);
        MazeSolver b = fixedSolver("B", 6, 5, 9, 500L);
        ComparisonResult r = new ComparisonService().compare(new Grid(3, 3), a, b);
        assertEquals(4, r.exploredDiff());
        assertEquals(-1, r.pathLengthDiff());
        assertEquals(-2, r.costDiff());
        assertEquals(1_500L, r.timeDiffNanos());
    }

    @Test
    void notFoundSideDoesNotCrash() {
        MazeSolver a = fixedSolver("A", 3, 0, 0, 100L);
        MazeSolver b = fixedSolver("B", 3, 2, 4, 100L);
        ComparisonResult r = new ComparisonService().compare(new Grid(3, 3), a, b);
        assertEquals(-2, r.pathLengthDiff());
        assertEquals(-4, r.costDiff());
    }
}


