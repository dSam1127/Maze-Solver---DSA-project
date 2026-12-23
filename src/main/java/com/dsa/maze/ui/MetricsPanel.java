package com.dsa.maze.ui;

import com.dsa.maze.analytics.ComparisonResult;
import com.dsa.maze.game.GameListener;
import com.dsa.maze.game.GameState;
import com.dsa.maze.model.Grid;
import com.dsa.maze.model.SolverResult;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Locale;

public class MetricsPanel extends JPanel implements GameListener {

    private final JLabel stateValue = createValueLabel("READY");
    private final JLabel algorithmValue = createValueLabel("-");
    private final JLabel statusValue = createValueLabel("-");
    private final JLabel nodesExploredValue = createValueLabel("0");
    private final JLabel pathLengthValue = createValueLabel("0");
    private final JLabel totalCostValue = createValueLabel("N/A");
    private final JLabel executionTimeValue = createValueLabel("0.000 ms");
    private final JLabel stepProgressValue = createValueLabel("0 / 0");

    private final JPanel comparisonSection;
    private final JLabel compFirstLabel = createValueLabel("-");
    private final JLabel compSecondLabel = createValueLabel("-");
    private final JLabel compExploredDiff = createValueLabel("-");
    private final JLabel compPathDiff = createValueLabel("-");
    private final JLabel compCostDiff = createValueLabel("-");
    private final JLabel compTimeDiff = createValueLabel("-");

    public MetricsPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setPreferredSize(new Dimension(250, 620));
        setBackground(new Color(241, 245, 249));

        add(buildSingleMetricsCard());
        add(Box.createVerticalStrut(12));

        this.comparisonSection = buildComparisonCard();
        this.comparisonSection.setVisible(false);
        add(comparisonSection);
        add(Box.createVerticalStrut(12));

        add(buildLegendCard());
        add(Box.createVerticalGlue());
    }

    private JPanel buildSingleMetricsCard() {
        JPanel card = new JPanel(new GridLayout(0, 2, 8, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Metrics"),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));

        addRow(card, "State:", stateValue);
        addRow(card, "Algorithm:", algorithmValue);
        addRow(card, "Status:", statusValue);
        addRow(card, "Nodes Explored:", nodesExploredValue);
        addRow(card, "Path Length:", pathLengthValue);
        addRow(card, "Total Cost:", totalCostValue);
        addRow(card, "Time (ms):", executionTimeValue);
        addRow(card, "Animation:", stepProgressValue);
        return card;
    }

    private JPanel buildComparisonCard() {
        JPanel card = new JPanel(new GridLayout(0, 2, 8, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Comparison (A - B)"),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        addRow(card, "Algo A:", compFirstLabel);
        addRow(card, "Algo B:", compSecondLabel);
        addRow(card, "Nodes Diff:", compExploredDiff);
        addRow(card, "Path Diff:", compPathDiff);
        addRow(card, "Cost Diff:", compCostDiff);
        addRow(card, "Time Diff:", compTimeDiff);
        return card;
    }

    private JPanel buildLegendCard() {
        JPanel card = new JPanel(new GridLayout(0, 1, 4, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Legend"),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 230));

        card.add(createLegendItem(MazePanel.COLOR_START, "Start (S)"));
        card.add(createLegendItem(MazePanel.COLOR_GOAL, "Goal (G)"));
        card.add(createLegendItem(MazePanel.COLOR_EMPTY, "Empty (cost 1)"));
        card.add(createLegendItem(MazePanel.COLOR_MUD, "Mud (cost 3)"));
        card.add(createLegendItem(MazePanel.COLOR_WATER, "Water (cost 5)"));
        card.add(createLegendItem(MazePanel.COLOR_WALL, "Wall (blocked)"));
        card.add(createLegendItem(MazePanel.COLOR_VISITED, "Visited"));
        card.add(createLegendItem(MazePanel.COLOR_PATH, "Final Path"));
        return card;
    }

    private JPanel createLegendItem(Color color, String labelText) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.setOpaque(false);

        JPanel swatch = new JPanel();
        swatch.setBackground(color);
        swatch.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        swatch.setPreferredSize(new Dimension(16, 16));
        swatch.setMaximumSize(new Dimension(16, 16));

        row.add(swatch);
        row.add(Box.createHorizontalStrut(8));
        row.add(new JLabel(labelText));
        row.add(Box.createHorizontalGlue());
        return row;
    }

    private void addRow(JPanel panel, String label, JLabel valueLabel) {
        JLabel key = new JLabel(label);
        key.setFont(key.getFont().deriveFont(Font.PLAIN, 12f));
        panel.add(key);
        panel.add(valueLabel);
    }

    private JLabel createValueLabel(String initial) {
        JLabel label = new JLabel(initial);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 12f));
        return label;
    }

    public void showResult(SolverResult result) {
        comparisonSection.setVisible(false);
        if (result == null) {
            clearMetrics();
            return;
        }
        algorithmValue.setText(result.getAlgorithmName());
        statusValue.setText(result.isFound() ? "Found" : "No Path");
        nodesExploredValue.setText(String.valueOf(result.getNodesExplored()));
        pathLengthValue.setText(String.valueOf(result.getPath().size()));
        totalCostValue.setText(result.isFound() ? String.valueOf(result.getTotalCost()) : "N/A");
        executionTimeValue.setText(formatMillis(result.getExecutionTimeNanos()));
    }

    public void showComparison(ComparisonResult comparison) {
        if (comparison == null) {
            comparisonSection.setVisible(false);
            clearMetrics();
            return;
        }
        SolverResult first = comparison.first();
        SolverResult second = comparison.second();

        algorithmValue.setText(first.getAlgorithmName() + " vs " + second.getAlgorithmName());
        statusValue.setText((first.isFound() ? "Found" : "No Path") + " / " + (second.isFound() ? "Found" : "No Path"));
        nodesExploredValue.setText(first.getNodesExplored() + " / " + second.getNodesExplored());
        pathLengthValue.setText(first.getPath().size() + " / " + second.getPath().size());
        String costA = first.isFound() ? String.valueOf(first.getTotalCost()) : "N/A";
        String costB = second.isFound() ? String.valueOf(second.getTotalCost()) : "N/A";
        totalCostValue.setText(costA + " / " + costB);
        executionTimeValue.setText(formatMillis(first.getExecutionTimeNanos()) + " / " + formatMillis(second.getExecutionTimeNanos()));

        compFirstLabel.setText(first.getAlgorithmName());
        compSecondLabel.setText(second.getAlgorithmName());
        compExploredDiff.setText(formatSignedInt(comparison.exploredDiff()));
        compPathDiff.setText(formatSignedInt(comparison.pathLengthDiff()));
        compCostDiff.setText(first.isFound() && second.isFound() ? formatSignedInt(comparison.costDiff()) : "N/A");
        compTimeDiff.setText(formatSignedMillis(comparison.timeDiffNanos()));
        comparisonSection.setVisible(true);
        revalidate();
        repaint();
    }

    public void updateStepProgress(int currentStep, int totalSteps) {
        stepProgressValue.setText(currentStep + " / " + totalSteps);
    }

    public void showManualPlayProgress(int steps, int playerCost, boolean fogEnabled) {
        comparisonSection.setVisible(false);
        algorithmValue.setText(fogEnabled ? "Manual (Fog)" : "Manual Play");
        statusValue.setText("Playing");
        nodesExploredValue.setText(String.valueOf(steps + 1));
        pathLengthValue.setText(String.valueOf(steps + 1));
        totalCostValue.setText(String.valueOf(playerCost));
        executionTimeValue.setText("-");
        stepProgressValue.setText("Steps: " + steps);
    }

    public void showManualPlaySummary(int playerSteps, int playerCost, SolverResult optimal) {
        comparisonSection.setVisible(false);
        algorithmValue.setText("Player vs Dijkstra");
        boolean optimalMatched = optimal.isFound() && playerCost == optimal.getTotalCost();
        statusValue.setText(optimalMatched ? "Optimal!" : "Goal Reached");
        nodesExploredValue.setText(String.valueOf(playerSteps + 1));
        String optPath = optimal.isFound() ? String.valueOf(optimal.getPath().size()) : "N/A";
        String optCost = optimal.isFound() ? String.valueOf(optimal.getTotalCost()) : "N/A";
        pathLengthValue.setText((playerSteps + 1) + " / " + optPath);
        totalCostValue.setText(playerCost + " / " + optCost);
        executionTimeValue.setText(formatMillis(optimal.getExecutionTimeNanos()));
        stepProgressValue.setText("Steps: " + playerSteps);
    }

    public void clearMetrics() {
        algorithmValue.setText("-");
        statusValue.setText("-");
        nodesExploredValue.setText("0");
        pathLengthValue.setText("0");
        totalCostValue.setText("N/A");
        executionTimeValue.setText("0.000 ms");
        stepProgressValue.setText("0 / 0");
        comparisonSection.setVisible(false);
    }

    @Override
    public void onGridChanged(Grid grid) {
        runOnEdt(this::clearMetrics);
    }

    @Override
    public void onStateChanged(GameState state) {
        runOnEdt(() -> {
            stateValue.setText(state.name());
            if (state == GameState.READY || state == GameState.EDIT) {
                clearMetrics();
            }
        });
    }

    @Override
    public void onResult(SolverResult result) {
        runOnEdt(() -> showResult(result));
    }

    @Override
    public void onComparison(ComparisonResult result) {
        runOnEdt(() -> showComparison(result));
    }

    public String getDisplayedAlgorithm() {
        return algorithmValue.getText();
    }

    public String getDisplayedStatus() {
        return statusValue.getText();
    }

    public String getDisplayedNodesExplored() {
        return nodesExploredValue.getText();
    }

    public String getDisplayedPathLength() {
        return pathLengthValue.getText();
    }

    public String getDisplayedTotalCost() {
        return totalCostValue.getText();
    }

    public String getDisplayedExecutionTime() {
        return executionTimeValue.getText();
    }

    public String getDisplayedStepProgress() {
        return stepProgressValue.getText();
    }

    public String getDisplayedExploredDiff() {
        return compExploredDiff.getText();
    }

    public String getDisplayedPathDiff() {
        return compPathDiff.getText();
    }

    public String getDisplayedCostDiff() {
        return compCostDiff.getText();
    }

    public String getDisplayedTimeDiff() {
        return compTimeDiff.getText();
    }

    public boolean isComparisonVisible() {
        return comparisonSection.isVisible();
    }

    private String formatMillis(long nanos) {
        return String.format(Locale.US, "%.3f ms", nanos / 1_000_000.0);
    }

    private String formatSignedMillis(long nanos) {
        return String.format(Locale.US, "%+.3f ms", nanos / 1_000_000.0);
    }

    private String formatSignedInt(int value) {
        return String.format(Locale.US, "%+d", value);
    }

    private void runOnEdt(Runnable task) {
        if (SwingUtilities.isEventDispatchThread()) {
            task.run();
        } else {
            SwingUtilities.invokeLater(task);
        }
    }
}
