package com.dsa.maze.ui;

import com.dsa.maze.model.CellType;
import com.dsa.maze.model.Grid;
import com.dsa.maze.model.Position;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MazePanel extends JPanel {

    public enum Brush {
        WALL("Wall"),
        MUD("Mud (3)"),
        WATER("Water (5)"),
        EMPTY("Empty (1)"),
        START("Move Start"),
        GOAL("Move Goal");

        private final String label;

        Brush(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    public interface CellInteractionListener {
        void onPaintCell(Position position, CellType type);

        void onMoveStart(Position position);

        void onMoveGoal(Position position);
    }

    public static final Color COLOR_BACKGROUND = new Color(15, 23, 42);
    public static final Color COLOR_WALL = new Color(30, 41, 59);
    public static final Color COLOR_EMPTY = new Color(248, 250, 252);
    public static final Color COLOR_MUD = new Color(194, 143, 90);
    public static final Color COLOR_WATER = new Color(56, 189, 248);
    public static final Color COLOR_START = new Color(16, 185, 129);
    public static final Color COLOR_GOAL = new Color(239, 68, 68);
    public static final Color COLOR_VISITED = new Color(99, 102, 241, 130);
    public static final Color COLOR_FRONTIER = new Color(129, 140, 248, 210);
    public static final Color COLOR_PATH = new Color(250, 204, 21);
    public static final Color COLOR_PATH_STROKE = new Color(202, 138, 4);
    public static final Color COLOR_GRID_LINE = new Color(100, 116, 139, 42);
    public static final Color COLOR_WALL_GRID_LINE = new Color(148, 163, 184, 24);
    public static final Color COLOR_FOG_GRID_LINE = new Color(148, 163, 184, 18);
    public static final Color COLOR_FOG = new Color(15, 23, 42, 238);
    public static final Color COLOR_PLAYER = new Color(168, 85, 247);

    private static final int PADDING = 16;
    private static final int TITLE_HEIGHT = 26;

    private Grid grid;
    private String title;
    private List<Position> visitedOrder = List.of();
    private Set<Position> visitedSet = Set.of();
    private List<Position> pathList = List.of();
    private Set<Position> pathSet = Set.of();
    private Position playerPosition;
    private Set<Position> revealedCells;

    private Brush activeBrush = Brush.WALL;
    private boolean interactive = true;
    private CellInteractionListener interactionListener;

    private enum DragMode {
        NONE, PAINT_TYPE, DRAG_START, DRAG_GOAL
    }

    private DragMode dragMode = DragMode.NONE;
    private CellType dragPaintType;
    private Position lastDraggedPosition;

    public MazePanel() {
        setBackground(COLOR_BACKGROUND);
        setPreferredSize(new Dimension(620, 620));
        installMouseHandlers();
    }

    public void setGrid(Grid grid) {
        this.grid = grid != null ? grid.copy() : null;
        repaint();
    }

    public void setTitle(String title) {
        this.title = title;
        repaint();
    }

    public void setOverlay(List<Position> visited, List<Position> path) {
        this.visitedOrder = visited != null ? List.copyOf(visited) : List.of();
        this.visitedSet = visitedOrder.isEmpty() ? Set.of() : new HashSet<>(visitedOrder);
        this.pathList = path != null ? List.copyOf(path) : List.of();
        this.pathSet = pathList.isEmpty() ? Set.of() : new HashSet<>(pathList);
        repaint();
    }

    public void clearOverlay() {
        this.visitedOrder = List.of();
        this.visitedSet = Set.of();
        this.pathList = List.of();
        this.pathSet = Set.of();
        repaint();
    }

    public void setPlayerState(Position playerPosition, Collection<Position> revealedCells) {
        this.playerPosition = playerPosition;
        this.revealedCells = revealedCells == null ? null : Collections.unmodifiableSet(new HashSet<>(revealedCells));
        repaint();
    }

    public void clearPlayerState() {
        this.playerPosition = null;
        this.revealedCells = null;
        repaint();
    }

    public void setActiveBrush(Brush brush) {
        if (brush != null) {
            this.activeBrush = brush;
        }
    }

    public Brush getActiveBrush() {
        return activeBrush;
    }

    public void setInteractive(boolean interactive) {
        this.interactive = interactive;
    }

    public void setCellInteractionListener(CellInteractionListener listener) {
        this.interactionListener = listener;
    }

    private void installMouseHandlers() {
        MouseAdapter adapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (!interactive || grid == null || interactionListener == null) {
                    return;
                }
                Position pos = pointToGridPosition(e.getX(), e.getY());
                if (pos == null) {
                    return;
                }
                lastDraggedPosition = null;
                if (pos.equals(grid.getStart()) && activeBrush != Brush.GOAL) {
                    dragMode = DragMode.DRAG_START;
                    return;
                }
                if (pos.equals(grid.getGoal()) && activeBrush != Brush.START) {
                    dragMode = DragMode.DRAG_GOAL;
                    return;
                }
                switch (activeBrush) {
                    case START -> {
                        dragMode = DragMode.DRAG_START;
                        applyDrag(pos);
                    }
                    case GOAL -> {
                        dragMode = DragMode.DRAG_GOAL;
                        applyDrag(pos);
                    }
                    case WALL -> {
                        dragMode = DragMode.PAINT_TYPE;
                        dragPaintType = grid.getType(pos) == CellType.WALL ? CellType.EMPTY : CellType.WALL;
                        applyDrag(pos);
                    }
                    case MUD -> {
                        dragMode = DragMode.PAINT_TYPE;
                        dragPaintType = CellType.MUD;
                        applyDrag(pos);
                    }
                    case WATER -> {
                        dragMode = DragMode.PAINT_TYPE;
                        dragPaintType = CellType.WATER;
                        applyDrag(pos);
                    }
                    case EMPTY -> {
                        dragMode = DragMode.PAINT_TYPE;
                        dragPaintType = CellType.EMPTY;
                        applyDrag(pos);
                    }
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (!interactive || grid == null || interactionListener == null || dragMode == DragMode.NONE) {
                    return;
                }
                Position pos = pointToGridPosition(e.getX(), e.getY());
                if (pos != null) {
                    applyDrag(pos);
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                dragMode = DragMode.NONE;
                dragPaintType = null;
                lastDraggedPosition = null;
            }
        };
        addMouseListener(adapter);
        addMouseMotionListener(adapter);
    }

    private void applyDrag(Position pos) {
        if (pos.equals(lastDraggedPosition)) {
            return;
        }
        lastDraggedPosition = pos;
        switch (dragMode) {
            case PAINT_TYPE -> interactionListener.onPaintCell(pos, dragPaintType);
            case DRAG_START -> interactionListener.onMoveStart(pos);
            case DRAG_GOAL -> interactionListener.onMoveGoal(pos);
            case NONE -> {
            }
        }
    }

    private record GridMetrics(int originX, int originY, int cellSize) {
    }

    private GridMetrics computeGridMetrics() {
        int topOffset = (title != null && !title.isBlank()) ? PADDING + TITLE_HEIGHT : PADDING;
        int availW = Math.max(1, getWidth() - PADDING * 2);
        int availH = Math.max(1, getHeight() - topOffset - PADDING);
        int cellSize = Math.max(4, Math.min(availW / grid.getCols(), availH / grid.getRows()));
        int gridW = cellSize * grid.getCols();
        int gridH = cellSize * grid.getRows();
        int originX = (getWidth() - gridW) / 2;
        int originY = topOffset + (availH - gridH) / 2;
        return new GridMetrics(originX, originY, cellSize);
    }

    private Position pointToGridPosition(int x, int y) {
        if (grid == null) {
            return null;
        }
        GridMetrics metrics = computeGridMetrics();
        int col = (x - metrics.originX()) / metrics.cellSize();
        int row = (y - metrics.originY()) / metrics.cellSize();
        if (x < metrics.originX() || y < metrics.originY()) {
            return null;
        }
        Position pos = new Position(row, col);
        return grid.inBounds(pos) ? pos : null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (grid == null) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (title != null && !title.isBlank()) {
            g2.setColor(Color.WHITE);
            g2.setFont(getFont().deriveFont(Font.BOLD, 15f));
            FontMetrics fm = g2.getFontMetrics();
            int titleX = (getWidth() - fm.stringWidth(title)) / 2;
            g2.drawString(title, titleX, PADDING + fm.getAscent());
        }

        GridMetrics metrics = computeGridMetrics();
        int originX = metrics.originX();
        int originY = metrics.originY();
        int cellSize = metrics.cellSize();
        boolean drawGridLines = cellSize >= 10;
        Position lastVisited = visitedOrder.isEmpty() ? null : visitedOrder.get(visitedOrder.size() - 1);

        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                Position pos = new Position(r, c);
                int x = originX + c * cellSize;
                int y = originY + r * cellSize;

                if (revealedCells != null && !revealedCells.contains(pos)) {
                    g2.setColor(COLOR_FOG);
                    g2.fillRect(x, y, cellSize, cellSize);
                    if (drawGridLines) {
                        drawSubtleCellGrid(g2, x, y, cellSize, COLOR_FOG_GRID_LINE);
                    }
                    continue;
                }

                CellType cellType = grid.getType(pos);
                g2.setColor(colorForCell(cellType));
                g2.fillRect(x, y, cellSize, cellSize);

                if (visitedSet.contains(pos)) {
                    g2.setColor(pos.equals(lastVisited) ? COLOR_FRONTIER : COLOR_VISITED);
                    g2.fillRect(x, y, cellSize, cellSize);
                }

                if (pathSet.contains(pos)) {
                    int inset = Math.max(1, cellSize / 6);
                    g2.setColor(COLOR_PATH);
                    g2.fillRoundRect(x + inset, y + inset, cellSize - inset * 2, cellSize - inset * 2,
                            Math.max(2, cellSize / 4), Math.max(2, cellSize / 4));
                }

                if (pos.equals(grid.getStart())) {
                    drawMarker(g2, x, y, cellSize, COLOR_START, "S");
                } else if (pos.equals(grid.getGoal())) {
                    drawMarker(g2, x, y, cellSize, COLOR_GOAL, "G");
                }

                if (drawGridLines) {
                    Color lineColor = cellType == CellType.WALL ? COLOR_WALL_GRID_LINE : COLOR_GRID_LINE;
                    drawSubtleCellGrid(g2, x, y, cellSize, lineColor);
                }
            }
        }

        if (drawGridLines) {
            int gridW = cellSize * grid.getCols();
            int gridH = cellSize * grid.getRows();
            g2.setColor(COLOR_WALL_GRID_LINE);
            g2.drawLine(originX + gridW - 1, originY, originX + gridW - 1, originY + gridH - 1);
            g2.drawLine(originX, originY + gridH - 1, originX + gridW - 1, originY + gridH - 1);
        }

        if (pathList.size() > 1 && cellSize >= 8) {
            g2.setColor(COLOR_PATH_STROKE);
            g2.setStroke(new BasicStroke(Math.max(2f, cellSize / 6f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 1; i < pathList.size(); i++) {
                Position a = pathList.get(i - 1);
                Position b = pathList.get(i);
                int ax = originX + a.col() * cellSize + cellSize / 2;
                int ay = originY + a.row() * cellSize + cellSize / 2;
                int bx = originX + b.col() * cellSize + cellSize / 2;
                int by = originY + b.row() * cellSize + cellSize / 2;
                g2.drawLine(ax, ay, bx, by);
            }
        }

        if (playerPosition != null && grid.inBounds(playerPosition)) {
            int px = originX + playerPosition.col() * cellSize;
            int py = originY + playerPosition.row() * cellSize;
            int pad = Math.max(2, cellSize / 6);
            g2.setColor(COLOR_PLAYER);
            g2.fillOval(px + pad, py + pad, cellSize - pad * 2, cellSize - pad * 2);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(Math.max(1.5f, cellSize / 12f)));
            g2.drawOval(px + pad, py + pad, cellSize - pad * 2, cellSize - pad * 2);
        }

        g2.dispose();
    }

    private Color colorForCell(CellType type) {
        return switch (type) {
            case WALL -> COLOR_WALL;
            case EMPTY -> COLOR_EMPTY;
            case MUD -> COLOR_MUD;
            case WATER -> COLOR_WATER;
        };
    }

    private void drawSubtleCellGrid(Graphics2D g2, int x, int y, int cellSize, Color color) {
        g2.setColor(color);
        g2.drawLine(x, y, x + cellSize - 1, y);
        g2.drawLine(x, y, x, y + cellSize - 1);
    }

    private void drawMarker(Graphics2D g2, int x, int y, int cellSize, Color color, String letter) {
        int inset = Math.max(1, cellSize / 10);
        g2.setColor(color);
        g2.fillRoundRect(x + inset, y + inset, cellSize - inset * 2, cellSize - inset * 2,
                Math.max(3, cellSize / 4), Math.max(3, cellSize / 4));
        if (cellSize >= 14) {
            g2.setColor(Color.WHITE);
            g2.setFont(getFont().deriveFont(Font.BOLD, Math.max(10f, cellSize * 0.55f)));
            FontMetrics fm = g2.getFontMetrics();
            int tx = x + (cellSize - fm.stringWidth(letter)) / 2;
            int ty = y + (cellSize - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(letter, tx, ty);
        }
    }
}
