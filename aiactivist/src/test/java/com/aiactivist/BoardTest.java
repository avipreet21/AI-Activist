package com.aiactivist;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
}
