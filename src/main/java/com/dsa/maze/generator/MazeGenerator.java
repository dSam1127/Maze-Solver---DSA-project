package com.dsa.maze.generator;

import com.dsa.maze.model.CellType;
import com.dsa.maze.model.Grid;
import com.dsa.maze.model.Position;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class MazeGenerator {
    public static final double DEFAULT_LOOP_RATIO = 0.12;
    public static final double DEFAULT_TERRAIN_RATIO = 0.25;
    private static final double MUD_SHARE = 0.6;

    private final Random random;

    public MazeGenerator() {
        this.random = new Random();
    }

    public MazeGenerator(long seed) {
        this.random = new Random(seed);
    }

    public Grid generate(int rows, int cols) {
        return generate(rows, cols, DEFAULT_LOOP_RATIO, DEFAULT_TERRAIN_RATIO);
    }

    public Grid generate(int rows, int cols, double loopRatio, double terrainRatio) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Grid dimensions must be positive");
        }
        if (loopRatio < 0.0 || loopRatio > 1.0) {
            throw new IllegalArgumentException("loopRatio must be between 0.0 and 1.0");
        }
        if (terrainRatio < 0.0 || terrainRatio > 1.0) {
            throw new IllegalArgumentException("terrainRatio must be between 0.0 and 1.0");
        }

        int oddRows = toOddDimension(rows);
        int oddCols = toOddDimension(cols);

        Grid grid = new Grid(oddRows, oddCols);
        fillWithWalls(grid);

        Position start = new Position(1, 1);
        Position goal = new Position(oddRows - 2, oddCols - 2);
        grid.setStart(start);
        grid.setGoal(goal);

        carveMaze(grid, start);
        breakWallsForLoops(grid, loopRatio);
        distributeTerrain(grid, terrainRatio);

        return grid;
    }

    public static String toAscii(Grid grid) {
        Objects.requireNonNull(grid, "Grid must not be null");
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                Position pos = new Position(r, c);
                if (pos.equals(grid.getStart())) {
                    sb.append('S');
                } else if (pos.equals(grid.getGoal())) {
                    sb.append('G');
                } else {
                    sb.append(switch (grid.getType(pos)) {
                        case WALL -> '#';
                        case EMPTY -> '.';
                        case MUD -> 'M';
                        case WATER -> '~';
                    });
                }
            }
            if (r < grid.getRows() - 1) {
                sb.append('\n');
            }
        }
        return sb.toString();
    }

    private int toOddDimension(int size) {
        int odd = (size % 2 == 0) ? size + 1 : size;
        return Math.max(3, odd);
    }

    private void fillWithWalls(Grid grid) {
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                grid.setType(new Position(r, c), CellType.WALL);
            }
        }
    }

    private void carveMaze(Grid grid, Position start) {
        Deque<Position> stack = new ArrayDeque<>();
        grid.setType(start, CellType.EMPTY);
        stack.push(start);

        while (!stack.isEmpty()) {
            Position current = stack.peek();
            List<Position> unvisited = unvisitedTwoStepNeighbors(grid, current);
            if (!unvisited.isEmpty()) {
                Position next = unvisited.get(random.nextInt(unvisited.size()));
                Position wallBetween = new Position(
                        (current.row() + next.row()) / 2,
                        (current.col() + next.col()) / 2
                );
                grid.setType(wallBetween, CellType.EMPTY);
                grid.setType(next, CellType.EMPTY);
                stack.push(next);
            } else {
                stack.pop();
            }
        }
    }

    private List<Position> unvisitedTwoStepNeighbors(Grid grid, Position current) {
        List<Position> neighbors = new ArrayList<>(4);
        int maxRow = grid.getRows() - 2;
        int maxCol = grid.getCols() - 2;
        for (int[] dir : Grid.DIRECTIONS) {
            int nr = current.row() + dir[0] * 2;
            int nc = current.col() + dir[1] * 2;
            if (nr >= 1 && nr <= maxRow && nc >= 1 && nc <= maxCol) {
                Position candidate = new Position(nr, nc);
                if (grid.getType(candidate) == CellType.WALL) {
                    neighbors.add(candidate);
                }
            }
        }
        return neighbors;
    }

    private void breakWallsForLoops(Grid grid, double loopRatio) {
        if (loopRatio <= 0.0) {
            return;
        }
        List<Position> candidates = new ArrayList<>();
        for (int r = 1; r < grid.getRows() - 1; r++) {
            for (int c = 1; c < grid.getCols() - 1; c++) {
                Position pos = new Position(r, c);
                if (grid.getType(pos) == CellType.WALL && isSeparatingWall(grid, r, c)) {
                    candidates.add(pos);
                }
            }
        }
        if (candidates.isEmpty()) {
            return;
        }

        Collections.shuffle(candidates, random);
        int count = (int) Math.round(candidates.size() * loopRatio);
        if (count == 0) {
            count = 1;
        }
        for (int i = 0; i < count; i++) {
            grid.setType(candidates.get(i), CellType.EMPTY);
        }
    }

    private boolean isSeparatingWall(Grid grid, int r, int c) {
        boolean horizontalSeparator =
                grid.isWalkable(new Position(r, c - 1))
                        && grid.isWalkable(new Position(r, c + 1))
                        && !grid.isWalkable(new Position(r - 1, c))
                        && !grid.isWalkable(new Position(r + 1, c));
        boolean verticalSeparator =
                grid.isWalkable(new Position(r - 1, c))
                        && grid.isWalkable(new Position(r + 1, c))
                        && !grid.isWalkable(new Position(r, c - 1))
                        && !grid.isWalkable(new Position(r, c + 1));
        return horizontalSeparator || verticalSeparator;
    }

    private void distributeTerrain(Grid grid, double terrainRatio) {
        if (terrainRatio <= 0.0) {
            return;
        }
        List<Position> walkable = new ArrayList<>();
        for (int r = 1; r < grid.getRows() - 1; r++) {
            for (int c = 1; c < grid.getCols() - 1; c++) {
                Position pos = new Position(r, c);
                if (grid.isWalkable(pos) && !pos.equals(grid.getStart()) && !pos.equals(grid.getGoal())) {
                    walkable.add(pos);
                }
            }
        }
        Collections.shuffle(walkable, random);
        int count = (int) Math.round(walkable.size() * terrainRatio);
        for (int i = 0; i < count; i++) {
            CellType terrain = random.nextDouble() < MUD_SHARE ? CellType.MUD : CellType.WATER;
            grid.setType(walkable.get(i), terrain);
        }
    }
}
