package com.aiactivist;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class BoardTest {

    @Test
    public void testBoardDimensions() {
        Board board = new Board();

        assertEquals(16, board.getRows());
        assertEquals(22, board.getCols());
    }

    @Test
    public void testStartPosition() {
        Board board = new Board();

        Position start = board.getStartPosition();

        assertEquals(1, start.getRow());
        assertEquals(1, start.getCol());
        assertTrue(board.getCell(start).isStart());
    }

    @Test
    public void testExitPosition() {
        Board board = new Board();

        Position exit = board.getExitPosition();

        assertEquals(14, exit.getRow());
        assertEquals(20, exit.getCol());
        assertTrue(board.getCell(exit).isExit());
    }

    @Test
    public void testRequiredRegularRewards() {
        Board board = new Board();

        assertEquals(10, board.getRequiredRegularRewards());
    }

    @Test
    public void testBoundaryWalls() {
        Board board = new Board();

        int lastRow = board.getRows() - 1;
        int lastCol = board.getCols() - 1;

        for (int row = 0; row < board.getRows(); row++) {
            assertTrue(board.getCell(new Position(row, 0)).isWall());
            assertTrue(board.getCell(new Position(row, lastCol)).isWall());
        }

        for (int col = 0; col < board.getCols(); col++) {
            assertTrue(board.getCell(new Position(0, col)).isWall());
            assertTrue(board.getCell(new Position(lastRow, col)).isWall());
        }
    }

    @Test
    public void testWallCollision() {
        Board board = new Board();

        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                Position position = new Position(row, col);
                Cell cell = board.getCell(position);

                if (cell.isWall()) {
                    assertFalse(board.isWalkable(position));
                }
            }
        }
    }

    @Test
    public void testWalkableCells() {
        Board board = new Board();

        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                Position position = new Position(row, col);
                Cell cell = board.getCell(position);

                if (!cell.isWall()) {
                    assertTrue(board.isWalkable(position));
                }
            }
        }
    }

    @Test
    public void testGetCellOutOfBounds() {
        Board board = new Board();

        assertNull(board.getCell(new Position(-1, 5)));
        assertNull(board.getCell(new Position(16, 5)));
        assertNull(board.getCell(new Position(5, -1)));
        assertNull(board.getCell(new Position(5, 22)));
        assertNull(board.getCell(null));
    }

    @Test
    public void testGetCellValidPositions() {
        Board board = new Board();

        int lastRow = board.getRows() - 1;
        int lastCol = board.getCols() - 1;

        assertNotNull(board.getCell(new Position(0, 0)));
        assertNotNull(board.getCell(new Position(lastRow, lastCol)));
        assertNotNull(board.getCell(board.getStartPosition()));
        assertNotNull(board.getCell(board.getExitPosition()));
    }

    @Test
    public void testIsWalkableOutOfBounds() {
        Board board = new Board();

        int rows = board.getRows();
        int cols = board.getCols();

        assertFalse(board.isWalkable(new Position(-1, 5)));
        assertFalse(board.isWalkable(new Position(rows, 5)));
        assertFalse(board.isWalkable(new Position(5, -1)));
        assertFalse(board.isWalkable(new Position(5, cols)));
    }

    @Test
    public void testIsWalkableNull() {
        Board board = new Board();

        assertFalse(board.isWalkable(null));
    }

}



