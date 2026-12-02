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
        addRegularPetition();
        addEnemies();
    }

    /**
     * Initializes all cells and sets up the map.
     */
    private void initializeBoard() {
        createEmptyCells();
        createBoundaryWalls();
        createInternalWalls();
        setPlayerStartingPosition();
        setExitPosition();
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

    public void createEmptyCells() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                cells[row][col] = new Cell();
            }
        }
    }

    public void createBoundaryWalls() {
        for (int row = 0; row < ROWS; row++) {
            cells[row][0].setWall(true);
            cells[row][COLS - 1].setWall(true);
        }

        for (int col = 0; col < COLS; col++) {
            cells[0][col].setWall(true);
            cells[ROWS - 1][col].setWall(true);
        }
    }

    public void createInternalWalls() {
        for (int col = 4; col <= 6; col++) {
            cells[4][col].setWall(true);
        }

        for (int col = 13; col <= 15; col++) {
            cells[9][col].setWall(true);
        }

        for (int row = 7; row <= 8; row++) {
            cells[row][8].setWall(true);
        }

        for (int row = 8; row <= 9; row++) {
            cells[row][4].setWall(true);
        }

        for (int col = 8; col <= 9; col++) {
            cells[11][col].setWall(true);
        }

        for (int col = 12; col <= 13; col++) {
            cells[13][col].setWall(true);
        }
    }

    public void setPlayerStartingPosition() {
        startPosition = new Position(1, 1);
        getCell(startPosition).setStart(true);
    }

    public void setExitPosition() {
        exitPosition = new Position(ROWS - 2, COLS - 2);
        getCell(exitPosition).setExit(true);
    }

    public void addRegularPetition() {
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
                        && (row * 3 + col) % 47 == 0) {
                    cell.setPunishment(new Punishment());
                }
            }
        }
    }

    public void addEnemies() {
        enemies.add(new MovingEnemy("Sundar Pichai", new Position(12,18)));
        enemies.add(new MovingEnemy("Elon Musk", new Position(13,19)));
        enemies.add(new MovingEnemy("Sam Altman", new Position(10,16)));
        enemies.add(new MovingEnemy("Dario Amodei", new Position(14,12)));
    }
}