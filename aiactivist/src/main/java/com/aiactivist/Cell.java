package com.aiactivist;

/**
 * 
 * Represents a single cell on the game board.
 * A cell can contain a wall, exit, reward, punishment,
 * or the player's starting position.
 */
public class Cell {
    private boolean wall;
    private boolean exit;
    private Reward reward;
    private Punishment punishment;
    private boolean start;

    /**
     * Creates an empty, walkable cell.
     */
    public Cell() {
        this.wall = false;
        this.exit = false;
        this.reward = null;
        this.punishment = null;
        this.start = false;
    }

    /**
     * Checks whether a character can enter this cell.
     *
     * @return true if the cell is not a wall
     */
    public boolean isWalkable() {
        return !wall;
    }

    public boolean isWall() {
        return wall;
    }

    public void setWall(boolean wall) {
        this.wall = wall;
    }

    public boolean isExit() {
        return exit;
    }

    public void setExit(boolean exit) {
        this.exit = exit;
    }

    public boolean isStart() {
        return start;
    }

    public void setStart(boolean start) {
        this.start = start;
    }

    public Reward getReward() {
        return reward;
    }

    public void setReward(Reward reward) {
        this.reward = reward;
    }

    public Punishment getPunishment() {
        return punishment;
    }

    public void setPunishment(Punishment punishment) {
        this.punishment = punishment;
    }
}