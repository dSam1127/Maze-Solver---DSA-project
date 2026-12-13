package com.dsa.maze.solver;

import com.dsa.maze.model.Grid;
import com.dsa.maze.model.SolverResult;

public interface MazeSolver {
    String getName();

    SolverResult solve(Grid grid);
}
