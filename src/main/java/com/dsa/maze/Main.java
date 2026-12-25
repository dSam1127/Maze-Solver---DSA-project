package com.dsa.maze;

import com.dsa.maze.game.GameEngine;
import com.dsa.maze.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            GameEngine engine = new GameEngine();
            MainFrame frame = new MainFrame(engine);
            frame.setVisible(true);
        });
    }
}
