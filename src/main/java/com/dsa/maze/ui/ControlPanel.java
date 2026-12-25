package com.dsa.maze.ui;

import com.dsa.maze.game.GameState;
import com.dsa.maze.generator.MapPresets;
import com.dsa.maze.generator.MazeGenerator;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JToggleButton;
import javax.swing.SpinnerNumberModel;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.List;

public class ControlPanel extends JPanel {

    public interface ControlListener {
        void onPlayRequested(String firstAlgorithm, String secondAlgorithm, boolean compareMode);

        void onPauseRequested();

        void onStepForwardRequested(String firstAlgorithm, String secondAlgorithm, boolean compareMode);

        void onResetRequested();

        void onSpeedChanged(int sliderValue);

        void onCompareModeToggled(boolean compareMode);

        void onAlgorithmSelectionChanged(String firstAlgorithm, String secondAlgorithm);

        void onPresetSelected(String presetName);

        void onGenerateRequested(int rows, int cols, double loopRatio, double terrainRatio);

        void onBrushSelected(MazePanel.Brush brush);

        void onManualPlayToggled(boolean fogEnabled);

        void onFogOfWarToggled(boolean fogEnabled);
    }

    private final JCheckBox compareModeCheck = new JCheckBox("Compare 2 Algorithms");
    private final JComboBox<String> algorithmCombo;
    private final JComboBox<String> secondAlgorithmCombo;
    private final JLabel secondAlgoLabel = new JLabel("Algorithm B:");

    private final JButton playButton = new JButton("Play");
    private final JButton pauseButton = new JButton("Pause");
    private final JButton stepButton = new JButton("Step Forward");
    private final JButton resetButton = new JButton("Reset");
    private final JSlider speedSlider = new JSlider(1, 100, 70);
    private final JLabel speedLabel = new JLabel("Speed: 70%");

    private final JComboBox<String> presetCombo;
    private final JButton loadPresetButton = new JButton("Load Preset");

    private final JSpinner sizeSpinner = new JSpinner(new SpinnerNumberModel(21, 5, 51, 2));
    private final JSpinner loopSpinner = new JSpinner(new SpinnerNumberModel(
            (int) Math.round(MazeGenerator.DEFAULT_LOOP_RATIO * 100), 0, 50, 2));
    private final JSpinner terrainSpinner = new JSpinner(new SpinnerNumberModel(
            (int) Math.round(MazeGenerator.DEFAULT_TERRAIN_RATIO * 100), 0, 60, 5));
    private final JButton generateButton = new JButton("Generate Maze");

    private final JButton manualPlayButton = new JButton("Play Manually");
    private final JCheckBox fogOfWarCheck = new JCheckBox("Fog of War (radius 2)");

    private final ControlListener listener;

    public ControlPanel(List<String> solverNames, ControlListener listener) {
        this.listener = listener;
        String[] solverArray = solverNames.toArray(new String[0]);
        this.algorithmCombo = new JComboBox<>(solverArray);
        this.secondAlgorithmCombo = new JComboBox<>(solverArray);
        if (solverArray.length > 0) {
            this.secondAlgorithmCombo.setSelectedIndex(solverArray.length - 1);
        }
        this.presetCombo = new JComboBox<>(MapPresets.getPresetNames().toArray(new String[0]));

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setPreferredSize(new Dimension(265, 660));
        setBackground(new Color(241, 245, 249));

        add(buildAlgorithmSection());
        add(Box.createVerticalStrut(10));
        add(buildPlaybackSection());
        add(Box.createVerticalStrut(10));
        add(buildPresetSection());
        add(Box.createVerticalStrut(10));
        add(buildGeneratorSection());
        add(Box.createVerticalStrut(10));
        add(buildBrushSection());
        add(Box.createVerticalStrut(10));
        add(buildManualPlaySection());
        add(Box.createVerticalGlue());

        wireEvents();
        updateCompareSelectorsVisibility();
        updateForState(GameState.READY);
    }

    private JPanel buildAlgorithmSection() {
        JPanel panel = createSection("Algorithm & Comparison");
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 145));

        compareModeCheck.setOpaque(false);
        compareModeCheck.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel combos = new JPanel(new GridLayout(0, 2, 6, 6));
        combos.setOpaque(false);
        combos.setAlignmentX(Component.LEFT_ALIGNMENT);
        combos.add(new JLabel("Algorithm A:"));
        combos.add(algorithmCombo);
        combos.add(secondAlgoLabel);
        combos.add(secondAlgorithmCombo);

        panel.add(compareModeCheck);
        panel.add(Box.createVerticalStrut(6));
        panel.add(combos);
        return panel;
    }

    private JPanel buildPlaybackSection() {
        JPanel panel = createSection("Step Controls");
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 170));

        JPanel buttonGrid = new JPanel(new GridLayout(2, 2, 6, 6));
        buttonGrid.setOpaque(false);
        buttonGrid.add(playButton);
        buttonGrid.add(pauseButton);
        buttonGrid.add(stepButton);
        buttonGrid.add(resetButton);

        speedLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        speedSlider.setOpaque(false);
        speedSlider.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(buttonGrid);
        panel.add(Box.createVerticalStrut(8));
        panel.add(speedLabel);
        panel.add(speedSlider);
        return panel;
    }

    private JPanel buildPresetSection() {
        JPanel panel = createSection("Preset Maps");
        panel.setLayout(new GridLayout(0, 1, 6, 6));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        panel.add(presetCombo);
        panel.add(loadPresetButton);
        return panel;
    }

    private JPanel buildGeneratorSection() {
        JPanel panel = createSection("Maze Generator");
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 155));

        JPanel fields = new JPanel(new GridLayout(3, 2, 6, 6));
        fields.setOpaque(false);
        fields.add(new JLabel("Size (odd):"));
        fields.add(sizeSpinner);
        fields.add(new JLabel("Loops (%):"));
        fields.add(loopSpinner);
        fields.add(new JLabel("Terrain (%):"));
        fields.add(terrainSpinner);

        generateButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        generateButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        panel.add(fields);
        panel.add(Box.createVerticalStrut(8));
        panel.add(generateButton);
        return panel;
    }

    private JPanel buildBrushSection() {
        JPanel panel = createSection("Drawing Brush");
        panel.setLayout(new GridLayout(3, 2, 6, 6));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 125));

        ButtonGroup group = new ButtonGroup();
        for (MazePanel.Brush brush : MazePanel.Brush.values()) {
            JToggleButton btn = new JToggleButton(brush.getLabel());
            if (brush == MazePanel.Brush.WALL) {
                btn.setSelected(true);
            }
            btn.addActionListener(e -> listener.onBrushSelected(brush));
            group.add(btn);
            panel.add(btn);
        }
        return panel;
    }

    private JPanel buildManualPlaySection() {
        JPanel panel = createSection("Manual Play (WASD / Arrows)");
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 95));

        fogOfWarCheck.setOpaque(false);
        fogOfWarCheck.setAlignmentX(Component.LEFT_ALIGNMENT);

        manualPlayButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        manualPlayButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        panel.add(fogOfWarCheck);
        panel.add(Box.createVerticalStrut(6));
        panel.add(manualPlayButton);
        return panel;
    }

    private JPanel createSection(String title) {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(title),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        return panel;
    }

    private void wireEvents() {
        compareModeCheck.addActionListener(e -> {
            updateCompareSelectorsVisibility();
            listener.onCompareModeToggled(isCompareMode());
        });

        algorithmCombo.addActionListener(e ->
                listener.onAlgorithmSelectionChanged(getSelectedAlgorithm(), getSecondAlgorithm()));
        secondAlgorithmCombo.addActionListener(e ->
                listener.onAlgorithmSelectionChanged(getSelectedAlgorithm(), getSecondAlgorithm()));

        playButton.addActionListener(e ->
                listener.onPlayRequested(getSelectedAlgorithm(), getSecondAlgorithm(), isCompareMode()));
        pauseButton.addActionListener(e -> listener.onPauseRequested());
        stepButton.addActionListener(e ->
                listener.onStepForwardRequested(getSelectedAlgorithm(), getSecondAlgorithm(), isCompareMode()));
        resetButton.addActionListener(e -> listener.onResetRequested());

        speedSlider.addChangeListener(e -> {
            int value = speedSlider.getValue();
            speedLabel.setText("Speed: " + value + "%");
            listener.onSpeedChanged(value);
        });

        loadPresetButton.addActionListener(e -> {
            String preset = (String) presetCombo.getSelectedItem();
            if (preset != null) {
                listener.onPresetSelected(preset);
            }
        });

        generateButton.addActionListener(e -> {
            int size = ((Number) sizeSpinner.getValue()).intValue();
            double loopRatio = ((Number) loopSpinner.getValue()).doubleValue() / 100.0;
            double terrainRatio = ((Number) terrainSpinner.getValue()).doubleValue() / 100.0;
            listener.onGenerateRequested(size, size, loopRatio, terrainRatio);
        });

        manualPlayButton.addActionListener(e -> listener.onManualPlayToggled(fogOfWarCheck.isSelected()));
        fogOfWarCheck.addActionListener(e -> listener.onFogOfWarToggled(fogOfWarCheck.isSelected()));
    }

    private void updateCompareSelectorsVisibility() {
        boolean compare = isCompareMode();
        secondAlgoLabel.setVisible(compare);
        secondAlgorithmCombo.setVisible(compare);
        revalidate();
        repaint();
    }

    public boolean isCompareMode() {
        return compareModeCheck.isSelected();
    }

    public String getSelectedAlgorithm() {
        Object selected = algorithmCombo.getSelectedItem();
        return selected != null ? selected.toString() : "BFS";
    }

    public String getSecondAlgorithm() {
        Object selected = secondAlgorithmCombo.getSelectedItem();
        return selected != null ? selected.toString() : "A*";
    }

    public int getSpeedSliderValue() {
        return speedSlider.getValue();
    }

    public boolean isFogOfWarSelected() {
        return fogOfWarCheck.isSelected();
    }

    public void setCompareMode(boolean compareMode) {
        compareModeCheck.setSelected(compareMode);
        updateCompareSelectorsVisibility();
    }

    public void updateForState(GameState state) {
        boolean running = state == GameState.RUNNING;
        boolean playing = state == GameState.PLAYING;
        playButton.setEnabled(!running && !playing);
        pauseButton.setEnabled(running);
        stepButton.setEnabled(state.canStepForward());
        resetButton.setEnabled(true);
        compareModeCheck.setEnabled(!running && !playing);
        algorithmCombo.setEnabled(!running && !playing);
        secondAlgorithmCombo.setEnabled(!running && !playing);
        presetCombo.setEnabled(!playing);
        loadPresetButton.setEnabled(!playing);
        generateButton.setEnabled(!playing);
        manualPlayButton.setText(playing ? "Stop Playing" : "Play Manually");
        manualPlayButton.setEnabled(playing || state.canEditGrid());
        fogOfWarCheck.setEnabled(!running);
    }
}
