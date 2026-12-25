package com.dsa.maze.ui;

import com.dsa.maze.analytics.ComparisonResult;
import com.dsa.maze.model.Grid;
import com.dsa.maze.model.Position;
import com.dsa.maze.model.SolverResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MetricsPanelAndMockDataTest {

    @Test
    void mockDataFactoryCreatesValidSampleGridAndResults() {
        Grid grid = MockDataFactory.createSampleGrid();
        SolverResult found = MockDataFactory.createSampleResult(grid);
        SolverResult notFound = MockDataFactory.createNotFoundResult(grid);

        assertEquals(9, grid.getRows());
        assertEquals(9, grid.getCols());
        assertTrue(found.isFound());
        assertEquals(grid.getStart(), found.getPath().get(0));
        assertEquals(grid.getGoal(), found.getPath().get(found.getPath().size() - 1));
        assertEquals(grid.pathCost(found.getPath()), found.getTotalCost());

        assertFalse(notFound.isFound());
        assertEquals(0, notFound.getTotalCost());
        assertTrue(notFound.getPath().isEmpty());
    }

    @Test
    void metricsPanelFormatsFoundNotFoundAndComparisonResults() {
        MetricsPanel panel = new MetricsPanel();
        Grid grid = MockDataFactory.createSampleGrid();

        SolverResult found = MockDataFactory.createSampleResult(grid);
        panel.showResult(found);
        assertEquals("Mock", panel.getDisplayedAlgorithm());
        assertEquals("Found", panel.getDisplayedStatus());
        assertEquals(String.valueOf(found.getNodesExplored()), panel.getDisplayedNodesExplored());
        assertEquals(String.valueOf(found.getPath().size()), panel.getDisplayedPathLength());
        assertEquals(String.valueOf(found.getTotalCost()), panel.getDisplayedTotalCost());
        assertEquals("0.350 ms", panel.getDisplayedExecutionTime());

        SolverResult notFound = MockDataFactory.createNotFoundResult(grid);
        panel.showResult(notFound);
        assertEquals("No Path", panel.getDisplayedStatus());
        assertEquals("N/A", panel.getDisplayedTotalCost());
        assertEquals("0", panel.getDisplayedPathLength());

        SolverResult second = new SolverResult(
                "A*",
                true,
                List.of(new Position(1, 1), new Position(7, 7)),
                List.of(new Position(1, 1), new Position(7, 7)),
                5,
                150_000L
        );
        ComparisonResult comparison = new ComparisonResult(
                found,
                second,
                found.getNodesExplored() - second.getNodesExplored(),
                found.getPath().size() - second.getPath().size(),
                found.getTotalCost() - second.getTotalCost(),
                200_000L
        );
        panel.showComparison(comparison);
        assertTrue(panel.isComparisonVisible());
        assertEquals("Mock vs A*", panel.getDisplayedAlgorithm());
        assertEquals(found.getTotalCost() + " / 5", panel.getDisplayedTotalCost());
        assertEquals("+" + (found.getNodesExplored() - second.getNodesExplored()), panel.getDisplayedExploredDiff());
        assertEquals("+" + (found.getPath().size() - second.getPath().size()), panel.getDisplayedPathDiff());
        assertEquals("+" + (found.getTotalCost() - second.getTotalCost()), panel.getDisplayedCostDiff());
        assertEquals("+0.200 ms", panel.getDisplayedTimeDiff());

        ComparisonResult blockedComparison = new ComparisonResult(notFound, second, -1, -2, -5, -30_000L);
        panel.showComparison(blockedComparison);
        assertEquals("N/A / 5", panel.getDisplayedTotalCost());
        assertEquals("N/A", panel.getDisplayedCostDiff());

        panel.updateStepProgress(3, 10);
        assertEquals("3 / 10", panel.getDisplayedStepProgress());
    }
}
