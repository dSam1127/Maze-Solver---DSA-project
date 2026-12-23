package com.dsa.maze.game;

import com.dsa.maze.model.Grid;
import com.dsa.maze.model.Position;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class PlayerController {

    public static final int DEFAULT_FOG_RADIUS = 2;

    public enum Direction {
        UP(-1, 0),
        RIGHT(0, 1),
        DOWN(1, 0),
        LEFT(0, -1);

        private final int dRow;
        private final int dCol;

        Direction(int dRow, int dCol) {
            this.dRow = dRow;
            this.dCol = dCol;
        }

        public int dRow() {
            return dRow;
        }

        public int dCol() {
            return dCol;
        }
    }

    private Grid grid;
    private Position currentPosition;
    private final List<Position> trail = new ArrayList<>();
    private final Set<Position> revealed = new HashSet<>();
    private int totalCost;
    private int steps;
    private boolean fogEnabled;
    private int fogRadius = DEFAULT_FOG_RADIUS;
    private boolean active;
    private boolean goalReached;

    public void start(Grid grid, boolean fogEnabled) {
        start(grid, fogEnabled, DEFAULT_FOG_RADIUS);
    }

    public void start(Grid grid, boolean fogEnabled, int fogRadius) {
        Objects.requireNonNull(grid, "Grid must not be null");
        if (fogRadius < 0) {
            throw new IllegalArgumentException("Fog radius must be non-negative");
        }
        if (!grid.isWalkable(grid.getStart())) {
            throw new IllegalStateException("Start position is not walkable");
        }
        this.grid = grid.copy();
        this.currentPosition = this.grid.getStart();
        this.trail.clear();
        this.trail.add(this.currentPosition);
        this.revealed.clear();
        this.totalCost = 0;
        this.steps = 0;
        this.fogEnabled = fogEnabled;
        this.fogRadius = fogRadius;
        this.goalReached = this.currentPosition.equals(this.grid.getGoal());
        this.active = !this.goalReached;
        revealAround(this.currentPosition);
    }

    public boolean move(Direction direction) {
        if (!active || goalReached || direction == null || grid == null) {
            return false;
        }
        Position next = new Position(
                currentPosition.row() + direction.dRow(),
                currentPosition.col() + direction.dCol()
        );
        if (!grid.isWalkable(next)) {
            return false;
        }
        currentPosition = next;
        trail.add(next);
        steps++;
        totalCost += grid.getCost(next);
        revealAround(next);
        if (currentPosition.equals(grid.getGoal())) {
            goalReached = true;
            active = false;
        }
        return true;
    }

    public void stop() {
        this.active = false;
        this.goalReached = false;
        this.currentPosition = null;
        this.grid = null;
        this.trail.clear();
        this.revealed.clear();
        this.totalCost = 0;
        this.steps = 0;
    }

    public void setFogEnabled(boolean fogEnabled) {
        this.fogEnabled = fogEnabled;
    }

    public boolean isFogEnabled() {
        return fogEnabled;
    }

    public int getFogRadius() {
        return fogRadius;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isGoalReached() {
        return goalReached;
    }

    public Position getCurrentPosition() {
        return currentPosition;
    }

    public List<Position> getTrail() {
        return Collections.unmodifiableList(trail);
    }

    public Set<Position> getRevealedCells() {
        return Collections.unmodifiableSet(revealed);
    }

    public int getTotalCost() {
        return totalCost;
    }

    public int getSteps() {
        return steps;
    }

    private void revealAround(Position center) {
        for (int dr = -fogRadius; dr <= fogRadius; dr++) {
            for (int dc = -fogRadius; dc <= fogRadius; dc++) {
                Position candidate = new Position(center.row() + dr, center.col() + dc);
                if (grid.inBounds(candidate)) {
                    revealed.add(candidate);
                }
            }
        }
    }
}
