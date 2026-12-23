package com.dsa.maze.ui;

import com.dsa.maze.model.Position;
import com.dsa.maze.model.SolverResult;

import javax.swing.Timer;
import java.util.Collections;
import java.util.List;

public class AnimationController {
    private final Runnable onFrameChanged;
    private final Timer swingTimer;

    private SolverResult primaryResult;
    private SolverResult secondaryResult;

    private int currentStep;
    private int speedDelayMs = 40;
    private boolean playing;

    public AnimationController(Runnable onFrameChanged) {
        this.onFrameChanged = onFrameChanged != null ? onFrameChanged : () -> {};
        this.swingTimer = new Timer(this.speedDelayMs, e -> advanceTick());
    }

    public void loadResults(SolverResult first, SolverResult second) {
        pause();
        this.primaryResult = first;
        this.secondaryResult = second;
        this.currentStep = 0;
        notifyFrameChanged();
    }

    public void play() {
        if (getTotalSteps() == 0) {
            return;
        }
        if (currentStep >= getTotalSteps()) {
            currentStep = 0;
        }
        playing = true;
        swingTimer.setDelay(speedDelayMs);
        if (!swingTimer.isRunning()) {
            swingTimer.start();
        }
        notifyFrameChanged();
    }

    public void pause() {
        playing = false;
        if (swingTimer.isRunning()) {
            swingTimer.stop();
        }
    }

    public void stepForward() {
        pause();
        int maxSteps = getTotalSteps();
        if (maxSteps == 0) {
            return;
        }
        if (currentStep < maxSteps) {
            currentStep++;
            notifyFrameChanged();
        }
    }

    public void reset() {
        pause();
        currentStep = 0;
        notifyFrameChanged();
    }

    public boolean advanceTick() {
        int maxSteps = getTotalSteps();
        if (currentStep < maxSteps) {
            currentStep++;
            notifyFrameChanged();
            if (currentStep >= maxSteps) {
                pause();
                return false;
            }
            return true;
        }
        pause();
        return false;
    }

    public void setSpeedDelay(int delayMs) {
        this.speedDelayMs = Math.max(5, delayMs);
        swingTimer.setDelay(this.speedDelayMs);
    }

    public int getSpeedDelay() {
        return speedDelayMs;
    }

    public int getCurrentStep() {
        return currentStep;
    }

    public boolean isPlaying() {
        return playing;
    }

    public int getTotalSteps() {
        int steps1 = stepsFor(primaryResult);
        int steps2 = stepsFor(secondaryResult);
        return Math.max(steps1, steps2);
    }

    public List<Position> getVisibleVisited(boolean primary) {
        SolverResult result = primary ? primaryResult : secondaryResult;
        if (result == null || result.getVisitedOrder() == null) {
            return Collections.emptyList();
        }
        List<Position> visited = result.getVisitedOrder();
        int end = Math.min(currentStep, visited.size());
        return visited.subList(0, end);
    }

    public List<Position> getVisiblePath(boolean primary) {
        SolverResult result = primary ? primaryResult : secondaryResult;
        if (result == null || !result.isFound() || result.getPath() == null) {
            return Collections.emptyList();
        }
        List<Position> visited = result.getVisitedOrder();
        int visitedCount = visited != null ? visited.size() : 0;
        if (currentStep < visitedCount) {
            return Collections.emptyList();
        }
        return result.getPath();
    }

    private int stepsFor(SolverResult result) {
        if (result == null) {
            return 0;
        }
        int visitedCount = result.getVisitedOrder() != null ? result.getVisitedOrder().size() : 0;
        int pathCount = (result.isFound() && result.getPath() != null && !result.getPath().isEmpty()) ? 1 : 0;
        return visitedCount + pathCount;
    }

    private void notifyFrameChanged() {
        onFrameChanged.run();
    }
}