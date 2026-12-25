package com.dsa.maze.ui;

import com.dsa.maze.model.Position;
import com.dsa.maze.model.SolverResult;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnimationControllerTest {

    private SolverResult sampleResult(String name, List<Position> visited, List<Position> path, boolean found) {
        return new SolverResult(name, found, visited, found ? path : List.of(), found ? path.size() - 1 : 0, 100L);
    }

    @Test
    void stepsThroughVisitedThenPathAndFiresCompletion() {
        SolverResult result = sampleResult(
                "BFS",
                List.of(new Position(0, 0), new Position(0, 1), new Position(1, 1)),
                List.of(new Position(0, 0), new Position(1, 1)),
                true
        );

        AtomicInteger ticks = new AtomicInteger();
        AtomicInteger completions = new AtomicInteger();
        AnimationController controller = AnimationController.createHeadless(
                ticks::incrementAndGet,
                completions::incrementAndGet
        );

        controller.load(result);
        assertEquals(0, controller.getCurrentStep());
        assertEquals(5, controller.getTotalSteps());
        assertTrue(controller.getVisibleVisited(0).isEmpty());
        assertTrue(controller.getVisiblePath(0).isEmpty());

        assertTrue(controller.stepForward());
        assertEquals(List.of(new Position(0, 0)), controller.getVisibleVisited(0));
        assertTrue(controller.getVisiblePath(0).isEmpty());

        assertTrue(controller.stepForward());
        assertTrue(controller.stepForward());
        assertEquals(3, controller.getVisibleVisited(0).size());
        assertTrue(controller.getVisiblePath(0).isEmpty());

        assertTrue(controller.stepForward());
        assertEquals(List.of(new Position(0, 0)), controller.getVisiblePath(0));
        assertEquals(0, completions.get());

        assertTrue(controller.stepForward());
        assertEquals(List.of(new Position(0, 0), new Position(1, 1)), controller.getVisiblePath(0));
        assertTrue(controller.isFinished());
        assertEquals(1, completions.get());

        assertFalse(controller.stepForward());
    }

    @Test
    void synchronizesTwoSolverResultsOfDifferentLengths() {
        SolverResult shorter = sampleResult(
                "A*",
                List.of(new Position(0, 0), new Position(0, 1)),
                List.of(new Position(0, 0), new Position(0, 1)),
                true
        );
        SolverResult longer = sampleResult(
                "Dijkstra",
                List.of(new Position(0, 0), new Position(1, 0), new Position(1, 1), new Position(0, 1)),
                List.of(new Position(0, 0), new Position(0, 1)),
                true
        );

        AnimationController controller = AnimationController.createHeadless(null, null);
        controller.load(shorter, longer);

        assertEquals(2, controller.getResultCount());
        assertEquals(6, controller.getTotalSteps());

        for (int i = 0; i < 4; i++) {
            assertTrue(controller.stepForward());
        }
        assertEquals(2, controller.getVisibleVisited(0).size());
        assertEquals(2, controller.getVisiblePath(0).size());
        assertEquals(4, controller.getVisibleVisited(1).size());
        assertTrue(controller.getVisiblePath(1).isEmpty());
        assertFalse(controller.isFinished());

        assertTrue(controller.stepForward());
        assertTrue(controller.stepForward());
        assertTrue(controller.isFinished());
        assertEquals(2, controller.getVisiblePath(1).size());
    }

    @Test
    void resetMidAnimationStopsPlaybackAndClearsProgressCleanly() {
        SolverResult result = sampleResult(
                "DFS",
                List.of(new Position(0, 0), new Position(0, 1), new Position(0, 2)),
                List.of(new Position(0, 0), new Position(0, 1), new Position(0, 2)),
                true
        );

        AnimationController controller = AnimationController.createHeadless(null, null);
        controller.load(result);
        controller.play();
        assertTrue(controller.isPlaying());

        controller.getStepLogic().advance(2);
        assertEquals(2, controller.getCurrentStep());

        controller.reset();
        assertFalse(controller.isPlaying());
        assertFalse(controller.isFinished());
        assertEquals(0, controller.getCurrentStep());
        assertTrue(controller.getVisibleVisited(0).isEmpty());
        assertTrue(controller.getVisiblePath(0).isEmpty());

        assertTrue(controller.stepForward());
        assertEquals(1, controller.getCurrentStep());
    }

    @Test
    void handlesNotFoundEmptyResultsAndValidatesLimits() {
        SolverResult emptyNotFound = SolverResult.notFound("BFS", List.of(), 10L);
        AtomicInteger completions = new AtomicInteger();
        AnimationController controller = AnimationController.createHeadless(null, completions::incrementAndGet);

        controller.load(emptyNotFound);
        assertEquals(0, controller.getTotalSteps());
        assertTrue(controller.isFinished());
        controller.play();
        assertEquals(1, completions.get());

        controller.setDelayMs(1);
        assertEquals(AnimationController.MIN_DELAY_MS, controller.getDelayMs());
        controller.setDelayMs(10_000);
        assertEquals(AnimationController.MAX_DELAY_MS, controller.getDelayMs());

        assertThrows(IllegalArgumentException.class, () -> controller.load(List.of()));
        assertThrows(IllegalArgumentException.class, () -> controller.load(List.of(emptyNotFound, emptyNotFound, emptyNotFound)));
        assertThrows(IllegalArgumentException.class, () -> controller.setStepsPerTick(0));
        assertThrows(IndexOutOfBoundsException.class, () -> controller.getVisibleVisited(1));
    }
}
