package com.dsa.maze.ui;

import com.dsa.maze.analytics.ComparisonResult;
import com.dsa.maze.game.GameEngine;
import com.dsa.maze.game.GameListener;
import com.dsa.maze.game.GameState;
import com.dsa.maze.game.PlayerController;
import com.dsa.maze.model.CellType;
import com.dsa.maze.model.Grid;
import com.dsa.maze.model.Position;
import com.dsa.maze.model.SolverResult;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.Objects;

public class MainFrame extends JFrame implements GameListener {

    private static final String CARD_SINGLE = "SINGLE";
    private static final String CARD_COMPARE = "COMPARE";

    private final GameEngine engine;
    private final AnimationController animationController;
    private final MazePanel singleMazePanel;
    private final MazePanel compareLeftPanel;
    private final MazePanel compareRightPanel;
    private final List<MazePanel> allMazePanels;
    private final CardLayout viewportLayout = new CardLayout();
    private final JPanel mazeViewport = new JPanel(viewportLayout);
    private final ControlPanel controlPanel;
    private final MetricsPanel metricsPanel;

    private boolean stepModeOnNextResult;
    private boolean manualPlaySessionActive;

    public MainFrame(GameEngine engine) {
        super("Maze Solver — DSA Visualizer");
        this.engine = Objects.requireNonNull(engine, "GameEngine must not be null");
        this.singleMazePanel = new MazePanel();
        this.compareLeftPanel = new MazePanel();
        this.compareRightPanel = new MazePanel();
        this.allMazePanels = List.of(singleMazePanel, compareLeftPanel, compareRightPanel);
        this.metricsPanel = new MetricsPanel();
        this.animationController = new AnimationController(this::syncAnimationView, this::handleAnimationComplete);
        this.controlPanel = new ControlPanel(engine.getAvailableSolverNames(), createControlListener());

        configureLayout();
        configureMazeInteraction();
        configureKeyboardControls();
        applySpeed(controlPanel.getSpeedSliderValue());
        updatePanelTitles(controlPanel.getSelectedAlgorithm(), controlPanel.getSecondAlgorithm());

        this.engine.addListener(metricsPanel);
        this.engine.addListener(this);
        syncGridToPanels(this.engine.getGrid());
        this.controlPanel.updateForState(this.engine.getState());
    }

    private void configureLayout() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel compareContainer = new JPanel(new GridLayout(1, 2, 8, 0));
        compareContainer.setBackground(MazePanel.COLOR_BACKGROUND);
        compareContainer.add(compareLeftPanel);
        compareContainer.add(compareRightPanel);

        mazeViewport.add(singleMazePanel, CARD_SINGLE);
        mazeViewport.add(compareContainer, CARD_COMPARE);
        viewportLayout.show(mazeViewport, CARD_SINGLE);

        add(controlPanel, BorderLayout.WEST);
        add(mazeViewport, BorderLayout.CENTER);
        add(metricsPanel, BorderLayout.EAST);
        setMinimumSize(new Dimension(1160, 740));
        pack();
        setLocationRelativeTo(null);
    }

    private void configureMazeInteraction() {
        MazePanel.CellInteractionListener interactionListener = new MazePanel.CellInteractionListener() {
            @Override
            public void onPaintCell(Position position, CellType type) {
                engine.setCellType(position, type);
            }

            @Override
            public void onMoveStart(Position position) {
                engine.moveStart(position);
            }

            @Override
            public void onMoveGoal(Position position) {
                engine.moveGoal(position);
            }
        };
        for (MazePanel panel : allMazePanels) {
            panel.setCellInteractionListener(interactionListener);
        }
    }

    private void configureKeyboardControls() {
        InputMap inputMap = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = getRootPane().getActionMap();

        bindMoveKey(inputMap, actionMap, KeyEvent.VK_UP, "move-up", PlayerController.Direction.UP);
        bindMoveKey(inputMap, actionMap, KeyEvent.VK_W, "move-w", PlayerController.Direction.UP);
        bindMoveKey(inputMap, actionMap, KeyEvent.VK_DOWN, "move-down", PlayerController.Direction.DOWN);
        bindMoveKey(inputMap, actionMap, KeyEvent.VK_S, "move-s", PlayerController.Direction.DOWN);
        bindMoveKey(inputMap, actionMap, KeyEvent.VK_LEFT, "move-left", PlayerController.Direction.LEFT);
        bindMoveKey(inputMap, actionMap, KeyEvent.VK_A, "move-a", PlayerController.Direction.LEFT);
        bindMoveKey(inputMap, actionMap, KeyEvent.VK_RIGHT, "move-right", PlayerController.Direction.RIGHT);
        bindMoveKey(inputMap, actionMap, KeyEvent.VK_D, "move-d", PlayerController.Direction.RIGHT);
    }

    private void bindMoveKey(InputMap inputMap, ActionMap actionMap, int keyCode, String actionKey,
                             PlayerController.Direction direction) {
        inputMap.put(KeyStroke.getKeyStroke(keyCode, 0), actionKey);
        actionMap.put(actionKey, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handlePlayerMove(direction);
            }
        });
    }

    private void handlePlayerMove(PlayerController.Direction direction) {
        if (engine.getState() != GameState.PLAYING) {
            return;
        }
        if (engine.movePlayer(direction) && engine.getState() == GameState.PLAYING) {
            syncManualPlayView();
        }
    }

    private void syncManualPlayView() {
        PlayerController player = engine.getPlayerController();
        singleMazePanel.setPlayerState(player.getCurrentPosition(), engine.getRevealedCells());
        singleMazePanel.setOverlay(player.getTrail(), List.of());
        metricsPanel.showManualPlayProgress(player.getSteps(), player.getTotalCost(), engine.isFogOfWarEnabled());
    }

    private ControlPanel.ControlListener createControlListener() {
        return new ControlPanel.ControlListener() {
            @Override
            public void onPlayRequested(String firstAlgorithm, String secondAlgorithm, boolean compareMode) {
                stepModeOnNextResult = false;
                manualPlaySessionActive = false;
                clearPlayerViews();
                if (engine.getState() == GameState.PAUSED && animationController.hasResults()) {
                    engine.resume();
                    animationController.play();
                    return;
                }
                if (compareMode) {
                    engine.compareAsync(firstAlgorithm, secondAlgorithm);
                } else {
                    engine.solveAsync(firstAlgorithm);
                }
            }

            @Override
            public void onPauseRequested() {
                animationController.pause();
                engine.pause();
            }

            @Override
            public void onStepForwardRequested(String firstAlgorithm, String secondAlgorithm, boolean compareMode) {
                if (!engine.canStepForward()) {
                    return;
                }
                manualPlaySessionActive = false;
                clearPlayerViews();
                if (animationController.hasResults() && !animationController.isFinished()) {
                    if (engine.getState() == GameState.READY) {
                        engine.pause();
                    }
                    animationController.stepForward();
                    return;
                }
                stepModeOnNextResult = true;
                if (compareMode) {
                    engine.compareAsync(firstAlgorithm, secondAlgorithm);
                } else {
                    engine.solveAsync(firstAlgorithm);
                }
            }

            @Override
            public void onResetRequested() {
                stepModeOnNextResult = false;
                manualPlaySessionActive = false;
                animationController.clear();
                clearPlayerViews();
                engine.reset();
            }

            @Override
            public void onSpeedChanged(int sliderValue) {
                applySpeed(sliderValue);
            }

            @Override
            public void onCompareModeToggled(boolean compareMode) {
                stepModeOnNextResult = false;
                manualPlaySessionActive = false;
                animationController.clear();
                clearPlayerViews();
                engine.reset();
                updatePanelTitles(controlPanel.getSelectedAlgorithm(), controlPanel.getSecondAlgorithm());
                viewportLayout.show(mazeViewport, compareMode ? CARD_COMPARE : CARD_SINGLE);
                mazeViewport.revalidate();
                mazeViewport.repaint();
            }

            @Override
            public void onAlgorithmSelectionChanged(String firstAlgorithm, String secondAlgorithm) {
                updatePanelTitles(firstAlgorithm, secondAlgorithm);
            }

            @Override
            public void onPresetSelected(String presetName) {
                stepModeOnNextResult = false;
                manualPlaySessionActive = false;
                animationController.clear();
                clearPlayerViews();
                engine.loadPreset(presetName);
            }

            @Override
            public void onGenerateRequested(int rows, int cols, double loopRatio, double terrainRatio) {
                stepModeOnNextResult = false;
                manualPlaySessionActive = false;
                animationController.clear();
                clearPlayerViews();
                engine.generateMaze(rows, cols, loopRatio, terrainRatio);
            }

            @Override
            public void onBrushSelected(MazePanel.Brush brush) {
                for (MazePanel panel : allMazePanels) {
                    panel.setActiveBrush(brush);
                }
            }

            @Override
            public void onManualPlayToggled(boolean fogEnabled) {
                stepModeOnNextResult = false;
                animationController.clear();
                if (engine.getState() == GameState.PLAYING) {
                    manualPlaySessionActive = false;
                    clearPlayerViews();
                    engine.reset();
                    return;
                }
                if (controlPanel.isCompareMode()) {
                    controlPanel.setCompareMode(false);
                }
                viewportLayout.show(mazeViewport, CARD_SINGLE);
                manualPlaySessionActive = true;
                if (engine.startPlaying(fogEnabled) && engine.getState() == GameState.PLAYING) {
                    syncManualPlayView();
                }
            }

            @Override
            public void onFogOfWarToggled(boolean fogEnabled) {
                engine.setFogOfWarEnabled(fogEnabled);
                if (engine.getState() == GameState.PLAYING) {
                    syncManualPlayView();
                }
            }
        };
    }

    private void updatePanelTitles(String firstAlgorithm, String secondAlgorithm) {
        singleMazePanel.setTitle(null);
        compareLeftPanel.setTitle(firstAlgorithm);
        compareRightPanel.setTitle(secondAlgorithm);
    }

    private void syncGridToPanels(Grid grid) {
        for (MazePanel panel : allMazePanels) {
            panel.setGrid(grid);
        }
    }

    private void clearPanelOverlays() {
        for (MazePanel panel : allMazePanels) {
            panel.clearOverlay();
        }
    }

    private void clearPlayerViews() {
        for (MazePanel panel : allMazePanels) {
            panel.clearPlayerState();
        }
    }

    private void applySpeed(int sliderValue) {
        int clamped = Math.max(1, Math.min(100, sliderValue));
        if (clamped <= 80) {
            animationController.setStepsPerTick(1);
            int delay = (int) Math.round(250.0 - (clamped - 1) * (242.0 / 79.0));
            animationController.setDelayMs(delay);
        } else {
            animationController.setDelayMs(AnimationController.MIN_DELAY_MS);
            animationController.setStepsPerTick(1 + (clamped - 80) / 3);
        }
    }

    private void syncAnimationView() {
        if (!animationController.hasResults()) {
            clearPanelOverlays();
            metricsPanel.updateStepProgress(0, 0);
            return;
        }
        if (animationController.getResultCount() == 2) {
            compareLeftPanel.setOverlay(
                    animationController.getVisibleVisited(0),
                    animationController.getVisiblePath(0)
            );
            compareRightPanel.setOverlay(
                    animationController.getVisibleVisited(1),
                    animationController.getVisiblePath(1)
            );
        } else {
            singleMazePanel.setOverlay(
                    animationController.getVisibleVisited(0),
                    animationController.getVisiblePath(0)
            );
        }
        metricsPanel.updateStepProgress(animationController.getCurrentStep(), animationController.getTotalSteps());
    }

    private void handleAnimationComplete() {
        engine.markFinished();
    }

    private void startLoadedAnimation() {
        if (stepModeOnNextResult) {
            stepModeOnNextResult = false;
            engine.pause();
            if (animationController.isFinished()) {
                engine.markFinished();
            } else {
                animationController.stepForward();
            }
        } else {
            animationController.play();
        }
    }

    @Override
    public void onGridChanged(Grid grid) {
        runOnEdt(() -> {
            stepModeOnNextResult = false;
            manualPlaySessionActive = false;
            animationController.clear();
            clearPlayerViews();
            syncGridToPanels(grid);
            clearPanelOverlays();
        });
    }

    @Override
    public void onStateChanged(GameState state) {
        runOnEdt(() -> {
            controlPanel.updateForState(state);
            boolean editable = state.canEditGrid();
            for (MazePanel panel : allMazePanels) {
                panel.setInteractive(editable);
            }
            if (state == GameState.READY) {
                manualPlaySessionActive = false;
                animationController.clear();
                clearPlayerViews();
                clearPanelOverlays();
            }
        });
    }

    @Override
    public void onResult(SolverResult result) {
        runOnEdt(() -> {
            if (manualPlaySessionActive) {
                manualPlaySessionActive = false;
                PlayerController player = engine.getPlayerController();
                int playerSteps = player.getSteps();
                int playerCost = player.getTotalCost();
                singleMazePanel.setPlayerState(player.getCurrentPosition(), null);
                singleMazePanel.setOverlay(player.getTrail(), result.getPath());
                metricsPanel.showManualPlaySummary(playerSteps, playerCost, result);
                showManualGoalDialog(playerSteps, playerCost, result);
                return;
            }
            viewportLayout.show(mazeViewport, CARD_SINGLE);
            animationController.load(result);
            startLoadedAnimation();
        });
    }

    private void showManualGoalDialog(int playerSteps, int playerCost, SolverResult optimal) {
        int optimalCost = optimal.getTotalCost();
        int diff = playerCost - optimalCost;
        String verdict = diff == 0
                ? "Perfect! You matched Dijkstra's optimal cost."
                : "Extra cost vs optimal: +" + diff;
        String message = String.format(
                "Goal reached!%nYour steps: %d | Your total cost: %d%nDijkstra optimal path: %d cells | Optimal cost: %d%n%s",
                playerSteps, playerCost, optimal.getPath().size(), optimalCost, verdict
        );
        JOptionPane.showMessageDialog(this, message, "Manual Play Complete", JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void onComparison(ComparisonResult result) {
        runOnEdt(() -> {
            manualPlaySessionActive = false;
            clearPlayerViews();
            compareLeftPanel.setTitle(formatComparisonTitle(result.first()));
            compareRightPanel.setTitle(formatComparisonTitle(result.second()));
            viewportLayout.show(mazeViewport, CARD_COMPARE);
            animationController.load(result.first(), result.second());
            startLoadedAnimation();
        });
    }

    private String formatComparisonTitle(SolverResult result) {
        String cost = result.isFound() ? String.valueOf(result.getTotalCost()) : "N/A";
        return result.getAlgorithmName() + " — Visited: " + result.getNodesExplored() + " | Cost: " + cost;
    }

    private void runOnEdt(Runnable task) {
        if (SwingUtilities.isEventDispatchThread()) {
            task.run();
        } else {
            SwingUtilities.invokeLater(task);
        }
    }
}
