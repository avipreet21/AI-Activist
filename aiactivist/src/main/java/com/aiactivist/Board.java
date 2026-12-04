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

    private static final int ROW_MULTIPLIER = 3;
    private static final int PLACEMENT_MODULUS = 47;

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
        createVerticalWall(0, 0, ROWS - 1);
        createVerticalWall(COLS - 1, 0, ROWS - 1);

        createHorizontalWall(0, 0, COLS - 1);
        createHorizontalWall(ROWS - 1, 0, COLS - 1);
    }

    public void createInternalWalls() {
        createHorizontalWall(4, 4, 6);
        createHorizontalWall(9, 13, 15);

        createVerticalWall(8, 7, 8);
        createVerticalWall(4, 8, 9);

        createHorizontalWall(11, 8, 9);
        createHorizontalWall(13, 12, 13);
    }

    private void createHorizontalWall(int row, int startCol, int endCol) {
        for (int col = startCol; col <= endCol; col++) {
            cells[row][col].setWall(true);
        }
    }

    private void createVerticalWall(int col, int startRow, int endRow) {
        for (int row = startRow; row <= endRow; row++) {
            cells[row][col].setWall(true);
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
        addRegularRewards();
        addPunishments();
    }

    private void addRegularRewards() {
        Position[] petitionPositions = {
            new Position(2, 5),
            new Position(3, 14),
            new Position(5, 2),
            new Position(6, 15),
            new Position(7, 6),
            new Position(8, 18),
            new Position(10, 5),
            new Position(11, 17),
            new Position(12, 10),
            new Position(14, 19)
        };

        for (Position position : petitionPositions) {
            Cell cell = getCell(position);

            if (cell.isWalkable()) {
                cell.setReward(new RegularReward());
                requiredRegularRewards++;
            }
        }
    }

    private void addPunishments() {
        for (int row = 1; row < ROWS - 1; row++) {
            for (int col = 1; col < COLS - 1; col++) {
                Cell cell = cells[row][col];

                if (canPlacePunishment(cell, row, col)) {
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

    public boolean canPlacePunishment(Cell cell, int row, int col) {
        return cell.isWalkable() && 
            !cell.isStart() && 
            !cell.isExit() && 
            cell.getReward() == null && 
            (row * ROW_MULTIPLIER + col) % PLACEMENT_MODULUS == 0;
    }
}