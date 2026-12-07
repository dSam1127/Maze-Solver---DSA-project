package com.dsa.maze.model;

public enum CellType {
    EMPTY(1),
    MUD(3),
    WATER(5),
    WALL(-1);

    private final int weight;

    CellType(int weight) {
        this.weight = weight;
    }

    public int getWeight() {
        return weight;
    }

    public boolean isWalkable() {
        return this != WALL;
    }
}
