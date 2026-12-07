package com.dsa.maze.game;

import com.dsa.maze.analytics.ComparisonResult;
import com.dsa.maze.model.Grid;
import com.dsa.maze.model.SolverResult;

public interface GameListener {
    void onGridChanged(Grid grid);

    void onStateChanged(GameState state);

    void onResult(SolverResult result);

    void onComparison(ComparisonResult result);
}
