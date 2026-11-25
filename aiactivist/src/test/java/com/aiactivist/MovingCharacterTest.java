package com.aiactivist;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

public class MovingCharacterTest {
    private MainCharacter player;
    private Board board;

    @BeforeEach
    public void setUp() {
        player = new MainCharacter(new Position(1,1));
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
    public void 

}
