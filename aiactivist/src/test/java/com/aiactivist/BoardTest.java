package com.aiactivist;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class BoardTest {

    @Test
    public void testBoardDimensions() {
        Board board = new Board();

        assertEquals(16, board.getRows());
        assertEquals(22, board.getCols());
    }
}
