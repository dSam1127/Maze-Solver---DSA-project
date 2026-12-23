package com.dsa.maze.solver;

import com.dsa.maze.model.Grid;
import com.dsa.maze.model.Position;
import com.dsa.maze.model.SolverResult;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Objects;

public class DFSSolver implements MazeSolver {

    private record Step(Position position, Position parent) {
    }

    @Override
    public String getName() {
        return "DFS";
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
        boolean[][] visited = new boolean[rows][cols];
        Position[][] parent = new Position[rows][cols];
        Deque<Step> stack = new ArrayDeque<>();
        List<Position> visitedOrder = new ArrayList<>();

        stack.push(new Step(start, null));

        while (!stack.isEmpty()) {
            Step step = stack.pop();
            Position current = step.position();
            if (visited[current.row()][current.col()]) {
                continue;
            }

            visited[current.row()][current.col()] = true;
            parent[current.row()][current.col()] = step.parent();
            visitedOrder.add(current);

            if (current.equals(goal)) {
                List<Position> path = reconstructPath(parent, start, goal);
                int totalCost = grid.pathCost(path);
                return new SolverResult(getName(), true, visitedOrder, path, totalCost, System.nanoTime() - startTime);
            }

            List<Position> neighbors = grid.neighbors(current);
            for (int i = neighbors.size() - 1; i >= 0; i--) {
                Position next = neighbors.get(i);
                if (!visited[next.row()][next.col()]) {
                    stack.push(new Step(next, current));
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
