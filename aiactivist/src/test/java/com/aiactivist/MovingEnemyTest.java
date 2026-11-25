package com.aiactivist;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

public class MovingEnemyTest {
    private Board board;
    private MainCharacter player;
    private MovingEnemy enemy;

    @BeforeEach
    public void setUp() {
        board = new Board();
    }

    /*
    Parameter: game board, activist
    Characteristics: 
        -> Board: Path to the activist. Direct path, or detour
        -> Board: Blocked or not blocked by other enemies
        -> activist: different position relative to the enemies. 
    Constraints: N/A
    */

    @Test
    public void testDirectNorth() {
        player = new MainCharacter(new Position(1,1));
        enemy = new MovingEnemy("Elon Musk", new Position(3,1));

        enemy.update(board, player);

        Position pos = enemy.getPosition();
        assertEquals(2, pos.getRow());
        assertEquals(1, pos.getCol());
    }

    @Test
    public void testDirectSouth() {
        player = new MainCharacter(new Position(3,1));
        enemy = new MovingEnemy("Elon Musk", new Position(1,1));

        enemy.update(board, player);

        Position pos = enemy.getPosition();
        assertEquals(2, pos.getRow());
        assertEquals(1, pos.getCol());
    }

    @Test
    public void testDirectLeft() {
        player = new MainCharacter(new Position(1,1));
        enemy = new MovingEnemy("Elon Musk", new Position(1,3));

        enemy.update(board, player);

        Position pos = enemy.getPosition();
        assertEquals(1, pos.getRow());
        assertEquals(2, pos.getCol());
    }

    @Test
    public void testDirectRight() {
        player = new MainCharacter(new Position(1,3));
        enemy = new MovingEnemy("Elon Musk", new Position(1,1));

        enemy.update(board, player);

        Position pos = enemy.getPosition();
        assertEquals(1, pos.getRow());
        assertEquals(2, pos.getCol());
    }

    @Test
    public void testDetourUp() {
        player = new MainCharacter(new Position(8,3));
        enemy = new MovingEnemy("Elon Musk", new Position(8,5));

        enemy.update(board, player);

        Position pos = enemy.getPosition();
        assertEquals(7, pos.getRow());
        assertEquals(5, pos.getCol());
    }

    @Test
    public void testDetourUpEnemy() {
        player = new MainCharacter(new Position(10,7));
        enemy = new MovingEnemy("Elon Musk", new Position(10,9));

        board.getEnemies().add(new MovingEnemy("Sam Altman", new Position(10,8)));

        enemy.update(board, player);

        Position pos = enemy.getPosition();
        assertEquals(9, pos.getRow());
        assertEquals(9, pos.getCol());
    }

    @Test
    public void testDetourDown() {
        player = new MainCharacter(new Position(9,3));
        enemy = new MovingEnemy("Elon Musk", new Position(9,5));

        enemy.update(board, player);

        Position pos = enemy.getPosition();
        assertEquals(10, pos.getRow());
        assertEquals(5, pos.getCol());
    }

    @Test
    public void testDetourLeft() {
        player = new MainCharacter(new Position(3,4));
        enemy = new MovingEnemy("Elon Musk", new Position(5,5));

        enemy.update(board, player);

        Position pos = enemy.getPosition();
        assertEquals(5, pos.getRow());
        assertEquals(4, pos.getCol());
    }

    @Test
    public void testDetourRight() {
        player = new MainCharacter(new Position(3,6));
        enemy = new MovingEnemy("Elon Musk", new Position(5,5));
        board.getEnemies().add(enemy); // For structural testing
        
        enemy.update(board, player);

        Position pos = enemy.getPosition();
        assertEquals(5, pos.getRow());
        assertEquals(6, pos.getCol());
    }

    // Structural testing after seeing the coverage
    @Test
    public void testGetName() {
        enemy = new MovingEnemy("Elon Musk", new Position(1,1));

        assertEquals("Elon Musk", enemy.getName());
    }

    @Test
    public void testUnreachablePlayer() {
        player = new MainCharacter(new Position(1, 1));
        enemy = new MovingEnemy("Elon Musk", new Position(3, 2));

        board.getEnemies().add(new MovingEnemy("Sam Altman", new Position(1, 2)));
        board.getEnemies().add(new MovingEnemy("Dario Amodei", new Position(2, 1)));

        enemy.update(board, player);

        Position pos = enemy.getPosition();
        assertEquals(3, pos.getRow());
        assertEquals(2, pos.getCol());
    }
}