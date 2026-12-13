package com.dsa.maze.ui;

import javax.swing.*;
import java.awt.*;

public class ControlPanel extends JPanel {
    public final JComboBox<String> algoCombo = new JComboBox<>(new String[]{"BFS", "DFS", "Dijkstra", "A*"});
    public final JComboBox<String> secondAlgoCombo = new JComboBox<>(new String[]{"BFS", "DFS", "Dijkstra", "A*"});
    public final JCheckBox compareModeCheck = new JCheckBox("So sánh 2 thuật toán");

    public final JComboBox<String> brushCombo = new JComboBox<>(
            new String[]{"WALL", "MUD", "WATER", "EMPTY", "START", "GOAL"}
    );

    public final JButton playBtn = new JButton("Play");
    public final JButton pauseBtn = new JButton("Pause");
    public final JButton stepBtn = new JButton("Step Forward");
    public final JButton resetBtn = new JButton("Reset");
    public final JButton generateBtn = new JButton("Tạo mê cung mới");

    public final JSlider speedSlider = new JSlider(1, 200, 30);
    public final JSpinner sizeSpinner = new JSpinner(new SpinnerNumberModel(21, 7, 51, 2));
    public final JSlider loopRatioSlider = new JSlider(0, 30, 10);
    public final JSlider terrainRatioSlider = new JSlider(0, 50, 20);

    public ControlPanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel algoPanel = new JPanel(new GridLayout(0, 1, 4, 4));
        algoPanel.setBorder(BorderFactory.createTitledBorder("Thuật toán"));
        algoPanel.add(new JLabel("Thuật toán chính:"));
        algoPanel.add(algoCombo);
        algoPanel.add(compareModeCheck);
        algoPanel.add(new JLabel("Thuật toán đối chiếu:"));
        algoPanel.add(secondAlgoCombo);
        secondAlgoCombo.setEnabled(false);
        compareModeCheck.addActionListener(e -> secondAlgoCombo.setEnabled(compareModeCheck.isSelected()));

        JPanel animPanel = new JPanel(new GridLayout(0, 2, 4, 4));
        animPanel.setBorder(BorderFactory.createTitledBorder("Điều khiển chạy"));
        animPanel.add(playBtn);
        animPanel.add(pauseBtn);
        animPanel.add(stepBtn);
        animPanel.add(resetBtn);

        JPanel speedPanel = new JPanel(new BorderLayout());
        speedPanel.add(new JLabel("Độ trễ (ms): "), BorderLayout.WEST);
        speedPanel.add(speedSlider, BorderLayout.CENTER);

        JPanel mapPanel = new JPanel(new GridLayout(0, 1, 4, 4));
        mapPanel.setBorder(BorderFactory.createTitledBorder("Bản đồ & Cọ vẽ"));
        mapPanel.add(new JLabel("Cọ vẽ chuột:"));
        mapPanel.add(brushCombo);
        mapPanel.add(new JLabel("Kích thước lưới (lẻ):"));
        mapPanel.add(sizeSpinner);
        mapPanel.add(new JLabel("Tỉ lệ vòng lặp (%):"));
        mapPanel.add(loopRatioSlider);
        mapPanel.add(new JLabel("Tỉ lệ địa hình (%):"));
        mapPanel.add(terrainRatioSlider);
        mapPanel.add(generateBtn);

        add(algoPanel);
        add(Box.createVerticalStrut(8));
        add(animPanel);
        add(speedPanel);
        add(Box.createVerticalStrut(8));
        add(mapPanel);
    }
}