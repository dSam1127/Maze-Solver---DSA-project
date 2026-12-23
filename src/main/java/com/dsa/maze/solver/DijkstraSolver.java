package com.dsa.maze.solver;

import com.dsa.maze.model.Grid;
import com.dsa.maze.model.Position;
import com.dsa.maze.model.SolverResult;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.PriorityQueue;

public class DijkstraSolver implements MazeSolver {

    private record Node(Position position, int cost, long sequence) {
    }

    @Override
    public String getName() {
        return "Dijkstra";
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
        int[][] dist = new int[rows][cols];
        for (int[] row : dist) {
            Arrays.fill(row, Integer.MAX_VALUE);
        }
        boolean[][] closed = new boolean[rows][cols];
        Position[][] parent = new Position[rows][cols];
        List<Position> visitedOrder = new ArrayList<>();

        PriorityQueue<Node> pq = new PriorityQueue<>(
                Comparator.comparingInt(Node::cost).thenComparingLong(Node::sequence)
        );

        long sequence = 0L;
        dist[start.row()][start.col()] = 0;
        pq.offer(new Node(start, 0, sequence++));

        while (!pq.isEmpty()) {
            Node currentNode = pq.poll();
            Position current = currentNode.position();
            if (closed[current.row()][current.col()]) {
                continue;
            }

            closed[current.row()][current.col()] = true;
            visitedOrder.add(current);

            if (current.equals(goal)) {
                List<Position> path = reconstructPath(parent, start, goal);
                int totalCost = grid.pathCost(path);
                return new SolverResult(getName(), true, visitedOrder, path, totalCost, System.nanoTime() - startTime);
            }

            for (Position next : grid.neighbors(current)) {
                if (closed[next.row()][next.col()]) {
                    continue;
                }
                int nextCost = currentNode.cost() + grid.getCost(next);
                if (nextCost < dist[next.row()][next.col()]) {
                    dist[next.row()][next.col()] = nextCost;
                    parent[next.row()][next.col()] = current;
                    pq.offer(new Node(next, nextCost, sequence++));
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
