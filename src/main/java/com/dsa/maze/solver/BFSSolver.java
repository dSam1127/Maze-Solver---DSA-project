package com.dsa.maze.solver;

import com.dsa.maze.model.Grid;
import com.dsa.maze.model.Position;
import com.dsa.maze.model.SolverResult;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Queue;

public class BFSSolver implements MazeSolver {

    @Override
    public String getName() {
        return "BFS";
    }

    @Override
    public SolverResult solve(Grid grid) {
        Objects.requireNonNull(grid, "Grid must not be null");
        long startTime = System.nanoTime();

        Position start = grid.getStart();
        Position goal = grid.getGoal();
        if (!grid.isWalkable(start)) {
            return SolverResult.notFound(getName(), List.of(), System.nanoTime() - startTime);
        }

        int rows = grid.getRows();
        int cols = grid.getCols();
        boolean[][] discovered = new boolean[rows][cols];
        Position[][] parent = new Position[rows][cols];
        Queue<Position> queue = new ArrayDeque<>();
        List<Position> visitedOrder = new ArrayList<>();

        discovered[start.row()][start.col()] = true;
        queue.offer(start);

        while (!queue.isEmpty()) {
            Position current = queue.poll();
            visitedOrder.add(current);

            if (current.equals(goal)) {
                List<Position> path = reconstructPath(parent, start, goal);
                int totalCost = grid.pathCost(path);
                return new SolverResult(getName(), true, visitedOrder, path, totalCost, System.nanoTime() - startTime);
            }

            for (Position next : grid.neighbors(current)) {
                if (!discovered[next.row()][next.col()]) {
                    discovered[next.row()][next.col()] = true;
                    parent[next.row()][next.col()] = current;
                    queue.offer(next);
                }
            }
        }

        return SolverResult.notFound(getName(), visitedOrder, System.nanoTime() - startTime);
    }

    private List<Position> reconstructPath(Position[][] parent, Position start, Position goal) {
        List<Position> path = new ArrayList<>();
        Position current = goal;
        while (current != null) {
            path.add(current);
            if (current.equals(start)) {
                break;
            }
            current = parent[current.row()][current.col()];
        }
        Collections.reverse(path);
        return path;
    }
}
