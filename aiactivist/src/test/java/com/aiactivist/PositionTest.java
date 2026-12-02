package com.aiactivist;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class PositionTest {

    @Test
    public void testDefaultConstructor() {
        Position position = new Position();

        assertEquals(0, position.getRow());
        assertEquals(0, position.getCol());
    }

    @Test
    public void testParameterizedConstructor() {
        Position position = new Position(3, 5);

        assertEquals(3, position.getRow());
        assertEquals(5, position.getCol());
    }

    @Test
    public void testSetRow() {
        Position position = new Position(3, 5);

        position.setRow(8);

        assertEquals(8, position.getRow());
        assertEquals(5, position.getCol());
    }

    @Test
    public void testSetCol() {
        Position position = new Position(3, 5);

        position.setCol(9);

        assertEquals(3, position.getRow());
        assertEquals(9, position.getCol());
    }
}
