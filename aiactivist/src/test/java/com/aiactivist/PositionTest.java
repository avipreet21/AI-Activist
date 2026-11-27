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
}
