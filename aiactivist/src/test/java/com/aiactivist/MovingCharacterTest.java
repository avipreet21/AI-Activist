package com.aiactivist;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

public class MovingCharacterTest {
    private MainCharacter player;
    private Board board;

    @BeforeEach
    public void setUp() {
        player = new MainCharacter(new Position(2,2));
        board = new Board();
    }

    /* 
    Parameters: Direction and Board
    Characteristics:  
        -> Direction: North, South, East, West
        -> Board: Walkable or not walkable
    Constraints: N/A
    */

    @Test
    public void testWalkableUp() {
        assertTrue(player.move(Direction.UP, board));
        assertEquals(1, player.getPosition().getRow());
        assertEquals(2, player.getPosition().getCol());
    }

    @Test
    public void testWalkableDown() {
        assertTrue(player.move(Direction.DOWN, board));
        assertEquals(3, player.getPosition().getRow());
        assertEquals(2, player.getPosition().getCol());
    }

    @Test
    public void testWalkableLeft() {
        assertTrue(player.move(Direction.LEFT, board));
        assertEquals(2, player.getPosition().getRow());
        assertEquals(1, player.getPosition().getCol());
    }

    @Test
    public void testWalkableRight() {
        assertTrue(player.move(Direction.RIGHT, board));
        assertEquals(2, player.getPosition().getRow());
        assertEquals(3, player.getPosition().getCol());
    }

    @Test
    public void testNotWalkableUp() {
        player = new MainCharacter(new Position(1,1));

        assertFalse(player.move(Direction.UP, board));
        assertEquals(1, player.getPosition().getRow());
        assertEquals(1, player.getPosition().getCol());
    }

    @Test
    public void testNotWalkableDown() {
        player = new MainCharacter(new Position(14,1));

        assertFalse(player.move(Direction.DOWN, board));
        assertEquals(14, player.getPosition().getRow());
        assertEquals(1, player.getPosition().getCol());
    }

    @Test
    public void testNotWalkableLeft() {
        player = new MainCharacter(new Position(1,1));

        assertFalse(player.move(Direction.LEFT, board));
        assertEquals(1, player.getPosition().getRow());
        assertEquals(1, player.getPosition().getCol());
    }

    @Test
    public void testNotWalkableRight() {
        player = new MainCharacter(new Position(1,20));

        assertFalse(player.move(Direction.RIGHT, board));
        assertEquals(1, player.getPosition().getRow());
        assertEquals(20, player.getPosition().getCol());
    }
}