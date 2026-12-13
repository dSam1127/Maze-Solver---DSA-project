package com.dsa.maze.ui;

import com.dsa.maze.model.Position;
import com.dsa.maze.model.SolverResult;

import javax.swing.Timer;
import java.util.Collections;
import java.util.List;

public class AnimationController {
    private SolverResult primaryResult;
    private SolverResult secondaryResult;
    private int currentStep;
    private boolean playing;
    private int delayMs = 30;

    private final Timer timer;
    private final Runnable onTickCallback;

    public AnimationController(Runnable onTickCallback) {
        this.onTickCallback = onTickCallback;
        this.timer = new Timer(delayMs, e -> {
            if (!stepForward()) {
                pause();
            }
        });
    }

    public void loadResults(SolverResult primary, SolverResult secondary) {
        pause();
        this.primaryResult = primary;
        this.secondaryResult = secondary;
        this.currentStep = 0;
        notifyTick();
    }

    public void play() {
        if (primaryResult == null) return;
        if (isFinished()) {
            currentStep = 0;
        }
        playing = true;
        timer.start();
    }

    public void pause() {
        playing = false;
        timer.stop();
    }

    public void reset() {
        pause();
        currentStep = 0;
        notifyTick();
    }

    public boolean stepForward() {
        int maxSteps = getTotalSteps();
        if (currentStep < maxSteps) {
            currentStep++;
            notifyTick();
            return currentStep < maxSteps;
        }
        return false;
    }

    public void setSpeedDelay(int delayMs) {
        this.delayMs = Math.max(1, delayMs);
        this.timer.setDelay(this.delayMs);
    }

    public int getCurrentStep() {
        return currentStep;
    }

    public boolean isPlaying() {
        return playing;
    }

    public int getTotalSteps() {
        int s1 = getResultSteps(primaryResult);
        int s2 = getResultSteps(secondaryResult);
        return Math.max(s1, s2);
    }

    public boolean isFinished() {
        return currentStep >= getTotalSteps();
    }

    public List<Position> getVisibleVisited(boolean isPrimary) {
        SolverResult res = isPrimary ? primaryResult : secondaryResult;
        if (res == null || res.getVisitedOrder() == null) return Collections.emptyList();
        int count = Math.min(currentStep, res.getVisitedOrder().size());
        return res.getVisitedOrder().subList(0, count);
    }

    public List<Position> getVisiblePath(boolean isPrimary) {
        SolverResult res = isPrimary ? primaryResult : secondaryResult;
        if (res == null || !res.isFound() || res.getPath() == null) return Collections.emptyList();
        int visitedSize = res.getVisitedOrder().size();
        if (currentStep <= visitedSize) return Collections.emptyList();
        int pathCount = Math.min(currentStep - visitedSize, res.getPath().size());
        return res.getPath().subList(0, pathCount);
    }

    private int getResultSteps(SolverResult res) {
        if (res == null) return 0;
        int v = (res.getVisitedOrder() != null) ? res.getVisitedOrder().size() : 0;
        int p = (res.isFound() && res.getPath() != null) ? res.getPath().size() : 0;
        return v + p;
    }

    private void notifyTick() {
        if (onTickCallback != null) {
            onTickCallback.run();
        }
    }
}