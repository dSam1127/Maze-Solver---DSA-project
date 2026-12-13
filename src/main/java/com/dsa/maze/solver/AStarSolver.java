package com.dsa.maze.solver;

import com.dsa.maze.model.Grid;
import com.dsa.maze.model.Position;
import com.dsa.maze.model.SolverResult;
import java.util.*;

public final class AStarSolver implements MazeSolver {
    private record Entry(Position position, long cost, long priority, long order) {}

    @Override
    public String getName() {
        return "A*";
    }

    @Override
    public SolverResult solve(Grid grid) {
        long started = System.nanoTime();
        Position start = grid.getStart();
        Position goal = grid.getGoal();
        List<Position> visitedOrder = new ArrayList<>();
        List<Position> path = new ArrayList<>();
        Map<Position, Long> distance = new HashMap<>();
        Map<Position, Position> parent = new HashMap<>();
        Set<Position> settled = new HashSet<>();
        PriorityQueue<Entry> queue = new PriorityQueue<>(
                Comparator.comparingLong(Entry::priority).thenComparingLong(Entry::order));
        long order = 0;
        boolean found = false;

        if (start != null && goal != null && grid.inBounds(start)
                && grid.inBounds(goal) && grid.isWalkable(start) && grid.isWalkable(goal)) {
            distance.put(start, 0L);
            queue.add(new Entry(start, 0, heuristic(start, goal), order++));
            while (!queue.isEmpty()) {
                Entry current = queue.poll();
                Position position = current.position();
                if (current.cost() != distance.getOrDefault(position, Long.MAX_VALUE)
                        || !settled.add(position)) {
                    continue;
                }
                visitedOrder.add(position);
                if (position.equals(goal)) {
                    found = true;
                    break;
                }
                for (Position next : grid.neighbors(position)) {
                    if (!grid.isWalkable(next) || settled.contains(next)) {
                        continue;
                    }
                    long candidate = current.cost() + grid.getCost(next);
                    if (candidate < distance.getOrDefault(next, Long.MAX_VALUE)) {
                        distance.put(next, candidate);
                        parent.put(next, position);
                        queue.add(new Entry(next, candidate,
                                candidate + heuristic(next, goal), order++));
                    }
                }
            }
        }
        if (found) {
            for (Position position = goal; position != null; position = parent.get(position)) {
                path.add(position);
            }
            Collections.reverse(path);
        }
        int totalCost = grid.pathCost(path);
        long elapsed = System.nanoTime() - started;
        return new SolverResult(getName(), found, visitedOrder, path,
                totalCost, visitedOrder.size(), elapsed);
    }

    private long heuristic(Position position, Position goal) {
        return Math.abs((long) position.row() - goal.row()) + Math.abs((long) position.col() - goal.col());
    }
}
