package com.dsa.maze.generator;

import com.dsa.maze.model.CellType;
import com.dsa.maze.model.Grid;
import com.dsa.maze.model.Position;

public final class MapPresets {
    private MapPresets() {}

    public static Grid standardMaze() {
        return fromLayout(
                "#########",
                "#S..#...#",
                "#.#.#.#.#",
                "#.#...#G#",
                "#.#####.#",
                "#.......#",
                "#########");
    }

    public static Grid deadEndMaze() {
        return fromLayout(
                "###########",
                "#.....#...#",
                "#.###.#.#.#",
                "#S..#...#G#",
                "#.#######.#",
                "#.........#",
                "###########");
    }

    public static Grid weightedMaze() {
        return fromLayout(
                "#########",
                "#.......#",
                "#SMMWW.G#",
                "#########");
    }

    public static Grid blockedMaze() {
        return fromLayout(
                "#######",
                "#S.#.G#",
                "#..#..#",
                "#..#..#",
                "#######");
    }

    private static Grid fromLayout(String... layout) {
        Grid grid = new Grid(layout.length, layout[0].length());
        for (int row = 0; row < layout.length; row++) {
            for (int col = 0; col < layout[row].length(); col++) {
                Position position = new Position(row, col);
                char symbol = layout[row].charAt(col);
                CellType type = switch (symbol) {
                    case '#' -> CellType.WALL;
                    case 'M' -> CellType.MUD;
                    case 'W' -> CellType.WATER;
                    default -> CellType.EMPTY;
                };
                grid.setType(position, type);
                if (symbol == 'S') {
                    grid.setStart(position);
                } else if (symbol == 'G') {
                    grid.setGoal(position);
                }
            }
        }
        return grid;
    }
}
