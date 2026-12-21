package com.dsa.maze.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Grid {
    public static final int[][] DIRECTIONS = {{-1, 0}, {0, 1}, {1, 0}, {0, -1}};

    private final int rows;
    private final int cols;
    private final CellType[][] cells;
    private Position start;
    private Position goal;

    public Grid(int rows, int cols) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Grid size must be positive");
        }
        this.rows = rows;
        this.cols = cols;
        this.cells = new CellType[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                cells[r][c] = CellType.EMPTY;
            }
        }
        this.start = new Position(0, 0);
        this.goal = new Position(rows - 1, cols - 1);
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public Position getStart() {
        return start;
    }

    public Position getGoal() {
        return goal;
    }

    public void setStart(Position p) {
        requireInBounds(p);
        this.start = p;
    }

    public void setGoal(Position p) {
        requireInBounds(p);
        this.goal = p;
    }

    public boolean inBounds(Position p) {
        return p != null && p.row() >= 0 && p.row() < rows && p.col() >= 0 && p.col() < cols;
    }

    public CellType getType(Position p) {
        requireInBounds(p);
        return cells[p.row()][p.col()];
    }

    public void setType(Position p, CellType type) {
        requireInBounds(p);
        Objects.requireNonNull(type, "CellType must not be null");
        cells[p.row()][p.col()] = type;
    }

    public boolean isWalkable(Position p) {
        return inBounds(p) && cells[p.row()][p.col()].isWalkable();
    }

    public int getCost(Position p) {
        return getType(p).getWeight();
    }

    public List<Position> neighbors(Position p) {
        requireInBounds(p);
        List<Position> result = new ArrayList<>(4);
        for (int[] d : DIRECTIONS) {
            Position next = new Position(p.row() + d[0], p.col() + d[1]);
            if (isWalkable(next)) {
                result.add(next);
            }
        }
        return result;
    }

    public int pathCost(List<Position> path) {
        if (path == null || path.size() <= 1) {
            return 0;
        }
        int total = 0;
        for (int i = 1; i < path.size(); i++) {
            total += getCost(path.get(i));
        }
        return total;
    }

    public Grid copy() {
        Grid clone = new Grid(rows, cols);
        for (int r = 0; r < rows; r++) {
            System.arraycopy(cells[r], 0, clone.cells[r], 0, cols);
        }
        clone.start = start;
        clone.goal = goal;
        return clone;
    }

    private void requireInBounds(Position p) {
        if (!inBounds(p)) {
            throw new IllegalArgumentException("Position out of bounds: " + p);
        }
    }
}
