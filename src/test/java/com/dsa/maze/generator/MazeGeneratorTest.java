package com.dsa.maze.generator;

import com.dsa.maze.model.CellType;
import com.dsa.maze.model.Grid;
import com.dsa.maze.model.Position;
import com.dsa.maze.model.SolverResult;
import com.dsa.maze.solver.BFSSolver;
import com.dsa.maze.solver.DFSSolver;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MazeGeneratorTest {

    @Test
    void roundsEvenDimensionsUpToOddAndPlacesStartAndGoal() {
        MazeGenerator generator = new MazeGenerator(7L);

        Grid evenGrid = generator.generate(10, 12, 0.1, 0.2);
        assertEquals(11, evenGrid.getRows());
        assertEquals(13, evenGrid.getCols());
        assertEquals(new Position(1, 1), evenGrid.getStart());
        assertEquals(new Position(9, 11), evenGrid.getGoal());

        Grid tinyGrid = generator.generate(2, 2, 0.0, 0.0);
        assertEquals(3, tinyGrid.getRows());
        assertEquals(3, tinyGrid.getCols());
        assertEquals(new Position(1, 1), tinyGrid.getStart());
        assertEquals(new Position(1, 1), tinyGrid.getGoal());
    }

    @Test
    void fixedSeedProducesIdenticalMazes() {
        Grid first = new MazeGenerator(42L).generate(15, 15, 0.12, 0.25);
        Grid second = new MazeGenerator(42L).generate(15, 15, 0.12, 0.25);

        assertEquals(first.getRows(), second.getRows());
        assertEquals(first.getCols(), second.getCols());
        assertEquals(first.getStart(), second.getStart());
        assertEquals(first.getGoal(), second.getGoal());
        for (int r = 0; r < first.getRows(); r++) {
            for (int c = 0; c < first.getCols(); c++) {
                Position pos = new Position(r, c);
                assertEquals(first.getType(pos), second.getType(pos));
            }
        }
    }

    @Test
    void generatedMazesHaveWallBordersAndAreAlwaysSolvableIncludingLargeGrid() {
        BFSSolver bfs = new BFSSolver();
        DFSSolver dfs = new DFSSolver();
        int[] sizes = {5, 11, 20, 51};

        for (int size : sizes) {
            Grid grid = new MazeGenerator(100L + size).generate(size, size, 0.12, 0.25);

            for (int r = 0; r < grid.getRows(); r++) {
                assertEquals(CellType.WALL, grid.getType(new Position(r, 0)));
                assertEquals(CellType.WALL, grid.getType(new Position(r, grid.getCols() - 1)));
            }
            for (int c = 0; c < grid.getCols(); c++) {
                assertEquals(CellType.WALL, grid.getType(new Position(0, c)));
                assertEquals(CellType.WALL, grid.getType(new Position(grid.getRows() - 1, c)));
            }

            SolverResult bfsResult = bfs.solve(grid);
            SolverResult dfsResult = dfs.solve(grid);
            assertTrue(bfsResult.isFound());
            assertTrue(dfsResult.isFound());
            assertTrue(bfsResult.getPath().size() <= dfsResult.getPath().size());
        }
    }

    @Test
    void positiveLoopRatioCreatesCyclesAndAlternativePaths() {
        Grid treeMaze = new MazeGenerator(99L).generate(15, 15, 0.0, 0.0);
        Grid loopedMaze = new MazeGenerator(99L).generate(15, 15, 0.15, 0.0);

        assertEquals(countWalkableCells(treeMaze) - 1, countWalkableEdges(treeMaze));
        assertTrue(countWalkableEdges(loopedMaze) > countWalkableCells(loopedMaze) - 1);

        BFSSolver bfs = new BFSSolver();
        SolverResult firstPath = bfs.solve(loopedMaze);
        assertTrue(firstPath.isFound());

        boolean hasAlternativePath = false;
        for (int i = 1; i < firstPath.getPath().size() - 1; i++) {
            Grid modified = loopedMaze.copy();
            modified.setType(firstPath.getPath().get(i), CellType.WALL);
            if (bfs.solve(modified).isFound()) {
                hasAlternativePath = true;
                break;
            }
        }
        assertTrue(hasAlternativePath);
    }

    @Test
    void terrainRatioControlsMudAndWaterDistribution() {
        Grid plain = new MazeGenerator(11L).generate(15, 15, 0.1, 0.0);
        Grid weighted = new MazeGenerator(11L).generate(15, 15, 0.1, 0.35);

        assertEquals(0, countWeightedTerrain(plain));
        assertTrue(countWeightedTerrain(weighted) > 0);
        assertEquals(CellType.EMPTY, weighted.getType(weighted.getStart()));
        assertEquals(CellType.EMPTY, weighted.getType(weighted.getGoal()));
    }

    @Test
    void rejectsInvalidParametersAndFormatsAscii() {
        MazeGenerator generator = new MazeGenerator(5L);

        assertThrows(IllegalArgumentException.class, () -> generator.generate(0, 5, 0.1, 0.1));
        assertThrows(IllegalArgumentException.class, () -> generator.generate(5, -3, 0.1, 0.1));
        assertThrows(IllegalArgumentException.class, () -> generator.generate(5, 5, -0.1, 0.1));
        assertThrows(IllegalArgumentException.class, () -> generator.generate(5, 5, 1.1, 0.1));
        assertThrows(IllegalArgumentException.class, () -> generator.generate(5, 5, 0.1, -0.01));
        assertThrows(IllegalArgumentException.class, () -> generator.generate(5, 5, 0.1, 1.5));

        Grid grid = generator.generate(7, 7, 0.1, 0.3);
        String ascii = MazeGenerator.toAscii(grid);
        String[] lines = ascii.split("\n");
        assertEquals(7, lines.length);
        assertEquals(7, lines[0].length());
        assertTrue(ascii.contains("S"));
        assertTrue(ascii.contains("G"));
    }

    private int countWalkableCells(Grid grid) {
        int count = 0;
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                if (grid.isWalkable(new Position(r, c))) {
                    count++;
                }
            }
        }
        return count;
    }

    private int countWalkableEdges(Grid grid) {
        int degreeSum = 0;
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                Position pos = new Position(r, c);
                if (grid.isWalkable(pos)) {
                    degreeSum += grid.neighbors(pos).size();
                }
            }
        }
        return degreeSum / 2;
    }

    private int countWeightedTerrain(Grid grid) {
        int count = 0;
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                CellType type = grid.getType(new Position(r, c));
                if (type == CellType.MUD || type == CellType.WATER) {
                    count++;
                }
            }
        }
        return count;
    }
}
