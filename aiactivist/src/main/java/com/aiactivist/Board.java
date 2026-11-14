package com.aiactivist;

import java.util.ArrayList;
import java.util.List;

/**
 * 
 * Represents the game board.
 * Manages cells, walls, starting position, exit,
 * and the list of enemies.
 */
public class Board {

    public static final int ROWS = 16;
    public static final int COLS = 22;

    private Cell[][] cells;
    private List<MovingEnemy> enemies;
    private int requiredRegularRewards;

    private Position startPosition;
    private Position exitPosition;

    /**
     * Creates and initializes the game board.
     */
    public Board() {
        cells = new Cell[ROWS][COLS];
        enemies = new ArrayList<>();
        requiredRegularRewards = 0;

        initializeBoard();

        // Add regular petition
        int[][] petitionPositions = {
            {2, 5},
            {3, 14},
            {5, 2},
            {6, 15},
            {7, 6},
            {8, 18},
            {10, 5},
            {11, 17},
            {12, 10},
            {14, 19}
        };

        for (int[] position : petitionPositions) {
            Cell cell = cells[position[0]][position[1]];

            if (cell.isWalkable()) {
                cell.setReward(new RegularReward());
                requiredRegularRewards++;
            }
        }

        // Add AI chips
        for (int row = 1; row < ROWS - 1; row++) {
            for (int col = 1; col < COLS - 1; col++) {
                Cell cell = cells[row][col];

                if (cell.isWalkable() && !cell.isStart() && !cell.isExit()
                        && cell.getReward() == null
                        && (row * 3 + col) % 19 == 0) {
                    cell.setPunishment(new Punishment());
                }
            }
        }

        // Creates four moving enemies
        enemies.add(new MovingEnemy("Sundar Pichai", new Position(7,15)));
        enemies.add(new MovingEnemy("Elon Musk", new Position(3,12)));
        enemies.add(new MovingEnemy("Sam Altman", new Position(10,18)));
        enemies.add(new MovingEnemy("Dario Amodei", new Position(12,8)));
    }

    /**
     * Initializes all cells and sets up the map.
     */
    private void initializeBoard() {

        // Create empty cells
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                cells[row][col] = new Cell();
            }
        }

        // Create boundary walls
        for (int row = 0; row < ROWS; row++) {
            cells[row][0].setWall(true);
            cells[row][COLS - 1].setWall(true);
        }

        for (int col = 0; col < COLS; col++) {
            cells[0][col].setWall(true);
            cells[ROWS - 1][col].setWall(true);
        }

        // Create some internal walls
        for (int col = 3; col <= 10; col++) {
            cells[4][col].setWall(true);
        }

        for (int col = 12; col <= 20; col++) {
            cells[9][col].setWall(true);
        }

        for (int row = 6; row <= 8; row++) {
            cells[row][8].setWall(true);
        }

        // Left side vertical wall
        for (int row = 7; row <= 11; row++) {
            cells[row][4].setWall(true);
        }

        // Lower middle horizontal wall
        for (int col = 7; col <= 11; col++) {
            cells[11][col].setWall(true);
        }

        // Lower left vertical wall
        for (int row = 12; row <= 13; row++) {
            cells[row][3].setWall(true);
        }

        // Lower right horizontal wall
        for (int col = 11; col <= 16; col++) {
            cells[13][col].setWall(true);
        }

        // Top right horizontal wall
        for (int col = 16; col <= 18; col++) {
            cells[2][col].setWall(true);
        }

        // Right side vertical wall
        for (int row = 4; row <= 5; row++) {
            cells[row][20].setWall(true);
        }

        // Upper right wall
        for (int col = 17; col <= 19; col++) {
            cells[7][col].setWall(true);
        }

        // Middle right wall
        for (int col = 11; col <= 13; col++) {
            cells[5][col].setWall(true);
        }

        // Set player starting position
        startPosition = new Position(1, 1);
        getCell(startPosition).setStart(true);

        // Set exit position
        exitPosition = new Position(ROWS - 2, COLS - 2);
        getCell(exitPosition).setExit(true);
    }

    /**
     * Returns the cell at the specified position.
     *
     * @param pos the position to look up
     * @return the cell, or null if outside the board
     */
    public Cell getCell(Position pos) {
        if (pos == null) {
            return null;
        }

        int row = pos.getRow();
        int col = pos.getCol();

        if (row < 0 || row >= ROWS ||
            col < 0 || col >= COLS) {
            return null;
        }

        return cells[row][col];
    }

    /**
     * Checks whether a position is walkable.
     *
     * @param pos the position to check
     * @return true if the position is inside
     *         the board and is not a wall
     */
    public boolean isWalkable(Position pos) {
        Cell cell = getCell(pos);

        return cell != null && cell.isWalkable();
    }

    public Position getStartPosition() {
        return startPosition;
    }

    public Position getExitPosition() {
        return exitPosition;
    }

    public List<MovingEnemy> getEnemies() {
        return enemies;
    }

    public int getRequiredRegularRewards() {
        return requiredRegularRewards;
    }

    public int getRows() {
        return ROWS;
    }

    public int getCols() {
        return COLS;
    }
}