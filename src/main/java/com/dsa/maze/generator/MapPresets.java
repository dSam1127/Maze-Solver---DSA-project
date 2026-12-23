package com.dsa.maze.generator;

import com.dsa.maze.model.CellType;
import com.dsa.maze.model.Grid;
import com.dsa.maze.model.Position;

import java.util.List;

public final class MapPresets {

    public static final String STANDARD_MAZE = "Standard Maze";
    public static final String DEAD_END_TRAP = "Dead-End Trap";
    public static final String WEIGHTED_SWAMP = "Weighted Swamp";
    public static final String BLOCKED_MAZE = "Blocked Maze";

    private static final String[] STANDARD_TEMPLATE = {
            "###############",
            "#S..#.....#...#",
            "#.#.#.###.#.#.#",
            "#.#...#M..#.#.#",
            "#.#####.###.#.#",
            "#.....#.......#",
            "###.#.###.###.#",
            "#...#..~..#...#",
            "#.###.###.#.###",
            "#.#...#.......#",
            "#.#.###.#####.#",
            "#.#..M..#.....#",
            "#.#.#####.###.#",
            "#............G#",
            "###############"
    };

    private static final String[] DEAD_END_TRAP_TEMPLATE = {
            "###############",
            "#S............#",
            "#.#.#########.#",
            "#.#.........#.#",
            "#.#.#######.#.#",
            "#.#.#.....#.#.#",
            "#.#.#.###.#.#.#",
            "#.#.#.#.#.#.#.#",
            "#.#.#.#...#.#.#",
            "#.#.#.#####.#.#",
            "#.#.#.......#.#",
            "#.#.#########.#",
            "#.#...........#",
            "#G###########.#",
            "###############"
    };

    private static final String[] WEIGHTED_SWAMP_TEMPLATE = {
            "###############",
            "#.............#",
            "#.###########.#",
            "#.#.........#.#",
            "#.#.#######.#.#",
            "#.#.#.....#.#.#",
            "#.#.#.###.#.#.#",
            "#S~~~~~~~~~~~G#",
            "#.#.#.###.#.#.#",
            "#.#.#MMMMM#.#.#",
            "#.#.#######.#.#",
            "#.#MMMMMMMMM#.#",
            "#.###########.#",
            "#..MMMMM~~MM..#",
            "###############"
    };

    private static final String[] BLOCKED_TEMPLATE = {
            "###############",
            "#S.....#......#",
            "#.####.#.####.#",
            "#.#....#.#....#",
            "#.#.##.#.#.##.#",
            "#.#....#.#....#",
            "#.####.#.#.##.#",
            "#......#.#....#",
            "###.##.#.####.#",
            "#......#......#",
            "#.####.#.####.#",
            "#......#.#....#",
            "#.####.#.#.##.#",
            "#......#.....G#",
            "###############"
    };

    private MapPresets() {
    }

    public static List<String> getPresetNames() {
        return List.of(STANDARD_MAZE, DEAD_END_TRAP, WEIGHTED_SWAMP, BLOCKED_MAZE);
    }

    public static Grid byName(String name) {
        if (name == null) {
            throw new IllegalArgumentException("Preset name must not be null");
        }
        return switch (name) {
            case STANDARD_MAZE -> standardMaze();
            case DEAD_END_TRAP -> deadEndTrap();
            case WEIGHTED_SWAMP -> weightedSwamp();
            case BLOCKED_MAZE -> blockedMaze();
            default -> throw new IllegalArgumentException("Unknown preset: " + name);
        };
    }

    public static Grid standardMaze() {
        return parseTemplate(STANDARD_TEMPLATE);
    }

    public static Grid deadEndTrap() {
        return parseTemplate(DEAD_END_TRAP_TEMPLATE);
    }

    public static Grid weightedSwamp() {
        return parseTemplate(WEIGHTED_SWAMP_TEMPLATE);
    }

    public static Grid blockedMaze() {
        return parseTemplate(BLOCKED_TEMPLATE);
    }

    private static Grid parseTemplate(String[] rows) {
        int height = rows.length;
        int width = rows[0].length();
        Grid grid = new Grid(height, width);
        Position start = null;
        Position goal = null;

        for (int r = 0; r < height; r++) {
            String line = rows[r];
            if (line.length() != width) {
                throw new IllegalStateException("Inconsistent template row length at row " + r);
            }
            for (int c = 0; c < width; c++) {
                Position pos = new Position(r, c);
                char ch = line.charAt(c);
                switch (ch) {
                    case '#' -> grid.setType(pos, CellType.WALL);
                    case '.' -> grid.setType(pos, CellType.EMPTY);
                    case 'M' -> grid.setType(pos, CellType.MUD);
                    case '~' -> grid.setType(pos, CellType.WATER);
                    case 'S' -> {
                        grid.setType(pos, CellType.EMPTY);
                        start = pos;
                    }
                    case 'G' -> {
                        grid.setType(pos, CellType.EMPTY);
                        goal = pos;
                    }
                    default -> throw new IllegalStateException("Unexpected template character: " + ch);
                }
            }
        }

        if (start == null || goal == null) {
            throw new IllegalStateException("Template must define both S and G");
        }
        grid.setStart(start);
        grid.setGoal(goal);
        return grid;
    }
}
