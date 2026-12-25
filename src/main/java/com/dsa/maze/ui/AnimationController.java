package com.dsa.maze.ui;

import com.dsa.maze.model.Position;
import com.dsa.maze.model.SolverResult;

import javax.swing.Timer;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class AnimationController {
    public static final int MIN_DELAY_MS = 5;
    public static final int MAX_DELAY_MS = 500;
    public static final int DEFAULT_DELAY_MS = 35;

    private final StepLogic stepLogic = new StepLogic();
    private final Runnable onTick;
    private final Runnable onComplete;
    private final Timer timer;

    private int delayMs = DEFAULT_DELAY_MS;
    private int stepsPerTick = 1;

    public AnimationController(Runnable onTick, Runnable onComplete) {
        this(onTick, onComplete, true);
    }

    public static AnimationController createHeadless(Runnable onTick, Runnable onComplete) {
        return new AnimationController(onTick, onComplete, false);
    }

    private AnimationController(Runnable onTick, Runnable onComplete, boolean useSwingTimer) {
        this.onTick = onTick != null ? onTick : () -> {
        };
        this.onComplete = onComplete != null ? onComplete : () -> {
        };
        this.timer = useSwingTimer ? new Timer(delayMs, e -> onTimerTick()) : null;
    }

    public StepLogic getStepLogic() {
        return stepLogic;
    }

    public void load(SolverResult result) {
        Objects.requireNonNull(result, "SolverResult must not be null");
        load(List.of(result));
    }

    public void load(SolverResult first, SolverResult second) {
        Objects.requireNonNull(first, "First SolverResult must not be null");
        Objects.requireNonNull(second, "Second SolverResult must not be null");
        load(List.of(first, second));
    }

    public void load(List<SolverResult> results) {
        stopTimer();
        stepLogic.load(results);
        onTick.run();
    }

    public void clear() {
        stopTimer();
        stepLogic.clear();
        onTick.run();
    }

    public void play() {
        if (!stepLogic.hasResults()) {
            return;
        }
        if (stepLogic.isFinished()) {
            stepLogic.reset();
        }
        stepLogic.setPlaying(true);
        if (stepLogic.getTotalSteps() == 0) {
            stepLogic.setPlaying(false);
            onTick.run();
            onComplete.run();
            return;
        }
        if (timer != null) {
            timer.setDelay(delayMs);
            timer.setInitialDelay(0);
            timer.start();
        }
    }

    public void pause() {
        stopTimer();
        stepLogic.setPlaying(false);
    }

    public boolean stepForward() {
        stopTimer();
        stepLogic.setPlaying(false);
        boolean advanced = stepLogic.stepForward();
        if (advanced) {
            onTick.run();
            if (stepLogic.isFinished()) {
                onComplete.run();
            }
        }
        return advanced;
    }

    public void reset() {
        stopTimer();
        stepLogic.reset();
        onTick.run();
    }

    public void setDelayMs(int delayMs) {
        this.delayMs = Math.max(MIN_DELAY_MS, Math.min(MAX_DELAY_MS, delayMs));
        if (timer != null) {
            timer.setDelay(this.delayMs);
        }
    }

    public int getDelayMs() {
        return delayMs;
    }

    public void setStepsPerTick(int stepsPerTick) {
        if (stepsPerTick <= 0) {
            throw new IllegalArgumentException("stepsPerTick must be positive");
        }
        this.stepsPerTick = stepsPerTick;
    }

    public int getStepsPerTick() {
        return stepsPerTick;
    }

    public boolean isPlaying() {
        return stepLogic.isPlaying();
    }

    public boolean isFinished() {
        return stepLogic.isFinished();
    }

    public boolean hasResults() {
        return stepLogic.hasResults();
    }

    public int getCurrentStep() {
        return stepLogic.getCurrentStep();
    }

    public int getTotalSteps() {
        return stepLogic.getTotalSteps();
    }

    public int getResultCount() {
        return stepLogic.getResultCount();
    }

    public List<Position> getVisibleVisited(int resultIndex) {
        return stepLogic.getVisibleVisited(resultIndex);
    }

    public List<Position> getVisiblePath(int resultIndex) {
        return stepLogic.getVisiblePath(resultIndex);
    }

    private void onTimerTick() {
        if (!stepLogic.isPlaying()) {
            stopTimer();
            return;
        }
        boolean advanced = stepLogic.advance(stepsPerTick);
        if (advanced) {
            onTick.run();
        }
        if (stepLogic.isFinished()) {
            stopTimer();
            stepLogic.setPlaying(false);
            onComplete.run();
        }
    }

    private void stopTimer() {
        if (timer != null && timer.isRunning()) {
            timer.stop();
        }
    }

    public static class StepLogic {
        private final List<SolverResult> results = new ArrayList<>(2);
        private int currentStep;
        private int totalSteps;
        private boolean playing;

        public void load(List<SolverResult> newResults) {
            Objects.requireNonNull(newResults, "Results list must not be null");
            if (newResults.isEmpty() || newResults.size() > 2) {
                throw new IllegalArgumentException("AnimationController supports 1 or 2 SolverResults");
            }
            for (SolverResult result : newResults) {
                Objects.requireNonNull(result, "SolverResult element must not be null");
            }
            results.clear();
            results.addAll(newResults);
            currentStep = 0;
            playing = false;
            totalSteps = 0;
            for (SolverResult result : results) {
                totalSteps = Math.max(totalSteps, stepsFor(result));
            }
        }

        public void clear() {
            results.clear();
            currentStep = 0;
            totalSteps = 0;
            playing = false;
        }

        public boolean stepForward() {
            return advance(1);
        }

        public boolean advance(int count) {
            if (count <= 0 || results.isEmpty() || currentStep >= totalSteps) {
                return false;
            }
            currentStep = Math.min(totalSteps, currentStep + count);
            if (currentStep >= totalSteps) {
                playing = false;
            }
            return true;
        }

        public void reset() {
            currentStep = 0;
            playing = false;
        }

        public void setPlaying(boolean playing) {
            this.playing = playing && !results.isEmpty() && !isFinished();
        }

        public boolean isPlaying() {
            return playing;
        }

        public boolean hasResults() {
            return !results.isEmpty();
        }

        public boolean isFinished() {
            return !results.isEmpty() && currentStep >= totalSteps;
        }

        public int getCurrentStep() {
            return currentStep;
        }

        public int getTotalSteps() {
            return totalSteps;
        }

        public int getResultCount() {
            return results.size();
        }

        public List<Position> getVisibleVisited(int resultIndex) {
            SolverResult result = requireResult(resultIndex);
            int limit = Math.min(currentStep, result.getVisitedOrder().size());
            return result.getVisitedOrder().subList(0, limit);
        }

        public List<Position> getVisiblePath(int resultIndex) {
            SolverResult result = requireResult(resultIndex);
            if (!result.isFound()) {
                return List.of();
            }
            int visitedCount = result.getVisitedOrder().size();
            if (currentStep <= visitedCount) {
                return List.of();
            }
            int pathLimit = Math.min(currentStep - visitedCount, result.getPath().size());
            return result.getPath().subList(0, pathLimit);
        }

        private SolverResult requireResult(int index) {
            if (index < 0 || index >= results.size()) {
                throw new IndexOutOfBoundsException("Invalid result index: " + index);
            }
            return results.get(index);
        }

        private int stepsFor(SolverResult result) {
            int pathSteps = result.isFound() ? result.getPath().size() : 0;
            return result.getVisitedOrder().size() + pathSteps;
        }
    }
}
