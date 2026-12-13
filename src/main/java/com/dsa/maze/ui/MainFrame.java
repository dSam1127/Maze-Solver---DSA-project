package com.dsa.maze.ui;

import com.dsa.maze.analytics.ComparisonResult;
import com.dsa.maze.game.GameListener;
import com.dsa.maze.game.GameState;
import com.dsa.maze.model.Grid;
import com.dsa.maze.model.Position;
import com.dsa.maze.model.SolverResult;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.Set;
import java.util.function.Consumer;

public class MainFrame extends JFrame implements GameListener {
    @FunctionalInterface
    public interface GenerateRequestHandler {
        void onGenerateRequested(int size, double loopRatio, double terrainRatio);
    }

    private final MazePanel primaryMazePanel = new MazePanel();
    private final MazePanel secondaryMazePanel = new MazePanel();
    private final ControlPanel controlPanel = new ControlPanel();
    private final JPanel centerContainer = new JPanel(new GridLayout(1, 1, 8, 0));
    private final JLabel statusLabel = new JLabel("Trạng thái: EDIT");

    private AnimationController animationController;
    private Grid currentGrid;
    private GameState currentState = GameState.EDIT;

    private GenerateRequestHandler generateRequestHandler;
    private Consumer<String> solveRequestHandler;

    public MainFrame() {
        super("Maze Solver DSA - Visualization");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        this.animationController = new AnimationController(() -> {
            primaryMazePanel.updateAnimationFrame(
                    animationController.getVisibleVisited(true),
                    animationController.getVisiblePath(true)
            );
            if (controlPanel.compareModeCheck.isSelected()) {
                secondaryMazePanel.updateAnimationFrame(
                        animationController.getVisibleVisited(false),
                        animationController.getVisiblePath(false)
                );
            }
        });

        secondaryMazePanel.setEditable(false);
        centerContainer.add(primaryMazePanel);

        add(centerContainer, BorderLayout.CENTER);
        add(controlPanel, BorderLayout.EAST);
        add(statusLabel, BorderLayout.SOUTH);

        bindEvents();

        Grid demoGrid = MockDataFactory.createSampleGrid();
        onGridChanged(demoGrid);

        pack();
        setLocationRelativeTo(null);
    }

    public void setGenerateRequestHandler(GenerateRequestHandler handler) {
        this.generateRequestHandler = handler;
    }

    public void setSolveRequestHandler(Consumer<String> handler) {
        this.solveRequestHandler = handler;
    }

    public void updateFogOfWar(Set<Position> revealed, Position playerPos) {
        primaryMazePanel.setFogOfWar(revealed, playerPos);
        if (controlPanel.compareModeCheck.isSelected()) {
            secondaryMazePanel.setFogOfWar(revealed, playerPos);
        }
    }

    private void bindEvents() {
        controlPanel.brushCombo.addActionListener(e -> {
            String selected = (String) controlPanel.brushCombo.getSelectedItem();
            if (selected != null) {
                primaryMazePanel.setActiveBrush(MazePanel.BrushTool.valueOf(selected));
            }
        });

        controlPanel.compareModeCheck.addActionListener(e -> {
            boolean compare = controlPanel.compareModeCheck.isSelected();
            centerContainer.removeAll();
            if (compare) {
                centerContainer.setLayout(new GridLayout(1, 2, 8, 0));
                centerContainer.add(primaryMazePanel);
                centerContainer.add(secondaryMazePanel);
                if (currentGrid != null) {
                    secondaryMazePanel.setGrid(currentGrid.copy());
                }
            } else {
                centerContainer.setLayout(new GridLayout(1, 1));
                centerContainer.add(primaryMazePanel);
            }
            centerContainer.revalidate();
            centerContainer.repaint();
        });

        controlPanel.generateBtn.addActionListener(e -> {
            int size = controlPanel.getSelectedMazeSize();
            double loopRatio = controlPanel.getLoopRatio();
            double terrainRatio = controlPanel.getTerrainRatio();
            if (generateRequestHandler != null) {
                generateRequestHandler.onGenerateRequested(size, loopRatio, terrainRatio);
            } else {
                onGridChanged(MockDataFactory.createSampleGrid());
                onStateChanged(GameState.READY);
            }
        });

        controlPanel.playBtn.addActionListener(e -> {
            String primaryAlgo = (String) controlPanel.algoCombo.getSelectedItem();
            if (animationController.getTotalSteps() == 0 && currentGrid != null) {
                if (solveRequestHandler != null) {
                    solveRequestHandler.accept(primaryAlgo);
                    return;
                }
                SolverResult r1 = MockDataFactory.createSampleResult(primaryAlgo, currentGrid);
                SolverResult r2 = controlPanel.compareModeCheck.isSelected()
                        ? MockDataFactory.createSampleResult(
                        (String) controlPanel.secondAlgoCombo.getSelectedItem(),
                        currentGrid
                )
                        : null;
                animationController.loadResults(r1, r2);
            }
            animationController.play();
        });

        controlPanel.pauseBtn.addActionListener(e -> animationController.pause());
        controlPanel.stepBtn.addActionListener(e -> animationController.stepForward());
        controlPanel.resetBtn.addActionListener(e -> {
            animationController.reset();
            onStateChanged(GameState.READY);
        });
        controlPanel.speedSlider.addChangeListener(e ->
                animationController.setSpeedDelay(controlPanel.speedSlider.getValue())
        );

        primaryMazePanel.setOnCellEdited((pos, brush) -> {
            animationController.reset();
            onStateChanged(GameState.EDIT);
            if (currentGrid != null) {
                secondaryMazePanel.setGrid(currentGrid.copy());
            }
        });
    }

    @Override
    public void onGridChanged(Grid grid) {
        this.currentGrid = grid;
        primaryMazePanel.setGrid(grid);
        secondaryMazePanel.setGrid(grid.copy());
        animationController.reset();
    }

    @Override
    public void onStateChanged(GameState state) {
        this.currentState = state;
        primaryMazePanel.setGameState(state);
        statusLabel.setText("Trạng thái: " + currentState);
    }

    @Override
    public void onResult(SolverResult result) {
        animationController.loadResults(result, null);
        animationController.play();
    }

    @Override
    public void onComparison(ComparisonResult result) {
        animationController.loadResults(result.first(), result.second());
        animationController.play();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}