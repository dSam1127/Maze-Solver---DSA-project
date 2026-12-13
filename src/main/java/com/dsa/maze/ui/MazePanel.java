package com.dsa.maze.ui;

import com.dsa.maze.game.GameState;
import com.dsa.maze.model.CellType;
import com.dsa.maze.model.Grid;
import com.dsa.maze.model.Position;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;

public class MazePanel extends JPanel {
    public enum BrushTool {
        WALL, MUD, WATER, EMPTY, START, GOAL
    }

    private Grid grid;
    private GameState currentState = GameState.EDIT;
    private BrushTool activeBrush = BrushTool.WALL;
    private boolean editable = true;

    private List<Position> visitedCells = Collections.emptyList();
    private List<Position> pathCells = Collections.emptyList();
    private Set<Position> revealedCells = null;
    private Position playerPosition = null;

    private BiConsumer<Position, BrushTool> onCellEdited;

    public MazePanel() {
        setPreferredSize(new Dimension(520, 520));
        setBackground(Color.DARK_GRAY);

        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                handleMouseDraw(e);
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                handleMouseDraw(e);
            }
        };
        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
    }

    public void setGrid(Grid grid) {
        this.grid = grid;
        repaint();
    }

    public void setGameState(GameState state) {
        this.currentState = state;
    }

    public void setActiveBrush(BrushTool brush) {
        this.activeBrush = brush;
    }

    public void setEditable(boolean editable) {
        this.editable = editable;
    }

    public void setOnCellEdited(BiConsumer<Position, BrushTool> listener) {
        this.onCellEdited = listener;
    }

    public void updateAnimationFrame(List<Position> visited, List<Position> path) {
        this.visitedCells = (visited != null) ? visited : Collections.emptyList();
        this.pathCells = (path != null) ? path : Collections.emptyList();
        repaint();
    }

    public void setFogOfWar(Set<Position> revealed, Position playerPos) {
        this.revealedCells = revealed;
        this.playerPosition = playerPos;
        repaint();
    }

    public void clearOverlay() {
        this.visitedCells = Collections.emptyList();
        this.pathCells = Collections.emptyList();
        repaint();
    }

    private boolean canEditNow() {
        return editable && (currentState == GameState.EDIT
                || currentState == GameState.READY
                || currentState == GameState.FINISHED);
    }

    private void handleMouseDraw(MouseEvent e) {
        if (grid == null || !canEditNow()) return;

        int cellSize = computeCellSize();
        int offsetX = (getWidth() - cellSize * grid.getCols()) / 2;
        int offsetY = (getHeight() - cellSize * grid.getRows()) / 2;

        int col = (e.getX() - offsetX) / cellSize;
        int row = (e.getY() - offsetY) / cellSize;
        Position pos = new Position(row, col);

        if (!grid.inBounds(pos)) return;

        if (activeBrush == BrushTool.START) {
            if (!pos.equals(grid.getGoal()) && grid.isWalkable(pos)) {
                grid.setStart(pos);
            }
        } else if (activeBrush == BrushTool.GOAL) {
            if (!pos.equals(grid.getStart()) && grid.isWalkable(pos)) {
                grid.setGoal(pos);
            }
        } else {
            if (pos.equals(grid.getStart()) || pos.equals(grid.getGoal())) return;
            CellType targetType = switch (activeBrush) {
                case WALL -> CellType.WALL;
                case MUD -> CellType.MUD;
                case WATER -> CellType.WATER;
                default -> CellType.EMPTY;
            };
            grid.setType(pos, targetType);
        }

        clearOverlay();
        if (onCellEdited != null) {
            onCellEdited.accept(pos, activeBrush);
        }
        repaint();
    }

    private int computeCellSize() {
        if (grid == null) return 20;
        int w = Math.max(1, getWidth() / grid.getCols());
        int h = Math.max(1, getHeight() / grid.getRows());
        return Math.max(4, Math.min(w, h));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (grid == null) return;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int cellSize = computeCellSize();
        int offsetX = (getWidth() - cellSize * grid.getCols()) / 2;
        int offsetY = (getHeight() - cellSize * grid.getRows()) / 2;

        Set<Position> visitedSet = new HashSet<>(visitedCells);
        Set<Position> pathSet = new HashSet<>(pathCells);

        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                Position p = new Position(r, c);
                int x = offsetX + c * cellSize;
                int y = offsetY + r * cellSize;

                if (revealedCells != null && !revealedCells.contains(p)) {
                    g2.setColor(new Color(20, 24, 32));
                    g2.fillRect(x, y, cellSize, cellSize);
                    continue;
                }

                g2.setColor(colorForCell(grid.getType(p)));
                g2.fillRect(x, y, cellSize, cellSize);

                if (visitedSet.contains(p)) {
                    g2.setColor(new Color(100, 181, 246, 150));
                    g2.fillRect(x, y, cellSize, cellSize);
                }

                if (pathSet.contains(p)) {
                    g2.setColor(new Color(255, 213, 79));
                    g2.fillRect(x, y, cellSize, cellSize);
                }

                if (p.equals(grid.getStart())) {
                    g2.setColor(new Color(46, 125, 50));
                    g2.fillOval(x + 2, y + 2, cellSize - 4, cellSize - 4);
                } else if (p.equals(grid.getGoal())) {
                    g2.setColor(new Color(198, 40, 40));
                    g2.fillOval(x + 2, y + 2, cellSize - 4, cellSize - 4);
                }

                if (playerPosition != null && p.equals(playerPosition)) {
                    g2.setColor(new Color(156, 39, 176));
                    g2.fillOval(x + 3, y + 3, cellSize - 6, cellSize - 6);
                }

                g2.setColor(new Color(210, 210, 210));
                g2.drawRect(x, y, cellSize, cellSize);
            }
        }
    }

    private Color colorForCell(CellType type) {
        return switch (type) {
            case WALL -> new Color(45, 52, 54);
            case MUD -> new Color(161, 136, 127);
            case WATER -> new Color(79, 195, 247);
            case EMPTY -> Color.WHITE;
        };
    }
}