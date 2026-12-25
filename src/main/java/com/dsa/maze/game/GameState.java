package com.dsa.maze.game;

public enum GameState {
    EDIT,
    READY,
    RUNNING,
    PAUSED,
    FINISHED,
    PLAYING;

    public boolean canEditGrid() {
        return this == EDIT || this == READY || this == FINISHED;
    }

    public boolean canStepForward() {
        return this == READY || this == PAUSED;
    }
}
