package com.dsa.maze.ui;

import com.dsa.maze.analytics.ComparisonResult;
import com.dsa.maze.game.GameListener;
import com.dsa.maze.game.GameState;
import com.dsa.maze.model.Grid;
import com.dsa.maze.model.SolverResult;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame implements GameListener {
    private final MazePanel primaryMazePanel = new MazePanel();
    private final MazePanel secondaryMazePanel = new MazePanel();
    private final ControlPanel controlPanel = new ControlPanel();
    private final JPanel centerContainer = new JPanel(new GridLayout(1, 1, 8, 0));
    private final JLabel statusLabel = new JLabel("Trạng thái: EDIT");

    private final AnimationController animationController;
    private Grid currentGrid;

    public MainFrame() {
        super("Maze Solver DSA - Visualization");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));

        animationController = new AnimationController(() -> {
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
            } else {
                centerContainer.setLayout(new GridLayout(1, 1));
                centerContainer.add(primaryMazePanel);
            }
            centerContainer.revalidate();
            centerContainer.repaint();
        });

        controlPanel.playBtn.addActionListener(e -> {
            if (animationController.getTotalSteps() == 0 && currentGrid != null) {
                String a1 = (String) controlPanel.algoCombo.getSelectedItem();
                SolverResult r1 = MockDataFactory.createSampleResult(a1, currentGrid);
                SolverResult r2 = controlPanel.compareModeCheck.isSelected()
                        ? MockDataFactory.createSampleResult((String) controlPanel.secondAlgoCombo.getSelectedItem(), currentGrid)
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
        primaryMazePanel.setGameState(state);
        statusLabel.setText("Trạng thái: " + state);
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