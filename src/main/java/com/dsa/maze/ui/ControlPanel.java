package com.dsa.maze.ui;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import java.awt.Dimension;
import java.awt.GridLayout;

public class ControlPanel extends JPanel {
    public final JComboBox<String> algoCombo = new JComboBox<>(
            new String[]{"BFS", "DFS", "Dijkstra", "A*"}
    );
    public final JComboBox<String> secondAlgoCombo = new JComboBox<>(
            new String[]{"Dijkstra", "A*", "BFS", "DFS"}
    );
    public final JCheckBox compareModeCheck = new JCheckBox("So sánh song song 2 thuật toán");

    public final JComboBox<String> brushCombo = new JComboBox<>(
            new String[]{"WALL", "MUD", "WATER", "EMPTY", "START", "GOAL"}
    );

    public final JSpinner sizeSpinner = new JSpinner(new SpinnerNumberModel(21, 5, 101, 2));
    public final JSlider loopRatioSlider = new JSlider(0, 30, 12);
    public final JSlider terrainRatioSlider = new JSlider(0, 50, 15);
    public final JButton generateBtn = new JButton("Tạo mê cung mới");

    public final JButton playBtn = new JButton("Play");
    public final JButton pauseBtn = new JButton("Pause");
    public final JButton stepBtn = new JButton("Step Forward");
    public final JButton resetBtn = new JButton("Reset");
    public final JSlider speedSlider = new JSlider(5, 200, 40);

    public ControlPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        setPreferredSize(new Dimension(280, 0));

        add(buildAlgorithmSection());
        add(Box.createVerticalStrut(10));
        add(buildGeneratorSection());
        add(Box.createVerticalStrut(10));
        add(buildBrushSection());
        add(Box.createVerticalStrut(10));
        add(buildPlaybackSection());
    }

    private JPanel buildAlgorithmSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Thuật toán & So sánh"));

        panel.add(new JLabel("Thuật toán chính:"));
        panel.add(algoCombo);
        panel.add(Box.createVerticalStrut(6));
        panel.add(compareModeCheck);
        panel.add(Box.createVerticalStrut(6));
        panel.add(new JLabel("Thuật toán đối chiếu:"));
        secondAlgoCombo.setEnabled(false);
        panel.add(secondAlgoCombo);

        compareModeCheck.addActionListener(e ->
                secondAlgoCombo.setEnabled(compareModeCheck.isSelected())
        );

        return panel;
    }

    private JPanel buildGeneratorSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Sinh mê cung"));

        JPanel sizeRow = new JPanel(new GridLayout(1, 2, 6, 0));
        sizeRow.add(new JLabel("Kích thước (lẻ):"));
        sizeRow.add(sizeSpinner);
        panel.add(sizeRow);
        panel.add(Box.createVerticalStrut(6));

        loopRatioSlider.setMajorTickSpacing(10);
        loopRatioSlider.setPaintTicks(true);
        loopRatioSlider.setPaintLabels(true);
        panel.add(new JLabel("Tỉ lệ vòng lặp (%):"));
        panel.add(loopRatioSlider);
        panel.add(Box.createVerticalStrut(6));

        terrainRatioSlider.setMajorTickSpacing(25);
        terrainRatioSlider.setPaintTicks(true);
        terrainRatioSlider.setPaintLabels(true);
        panel.add(new JLabel("Tỉ lệ địa hình MUD/WATER (%):"));
        panel.add(terrainRatioSlider);
        panel.add(Box.createVerticalStrut(8));

        generateBtn.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(generateBtn);
        return panel;
    }

    private JPanel buildBrushSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Cọ vẽ lưới"));
        panel.add(new JLabel("Loại cọ:"));
        panel.add(brushCombo);
        return panel;
    }

    private JPanel buildPlaybackSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Điều khiển Animation"));

        JPanel btnGrid = new JPanel(new GridLayout(2, 2, 6, 6));
        btnGrid.add(playBtn);
        btnGrid.add(pauseBtn);
        btnGrid.add(stepBtn);
        btnGrid.add(resetBtn);
        panel.add(btnGrid);

        panel.add(Box.createVerticalStrut(8));
        speedSlider.setMajorTickSpacing(65);
        speedSlider.setPaintTicks(true);
        panel.add(new JLabel("Độ trễ bước (ms):"));
        panel.add(speedSlider);
        return panel;
    }

    public int getSelectedMazeSize() {
        int raw = (Integer) sizeSpinner.getValue();
        return raw % 2 == 0 ? raw + 1 : raw;
    }

    public double getLoopRatio() {
        return loopRatioSlider.getValue() / 100.0;
    }

    public double getTerrainRatio() {
        return terrainRatioSlider.getValue() / 100.0;
    }
}