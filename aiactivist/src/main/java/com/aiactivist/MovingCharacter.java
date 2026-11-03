package com.aiactivist;

import java.util.Queue;
import java.util.ArrayDeque;
import java.util.Map;
import java.util.HashMap;

/**
 * 
 * Represents Characters such as hero(activist) and enemies(CEOs).
 */

public abstract class MovingCharacter {
    protected position pos;
    
    public MovingCharacter(position pos){
        this.pos = pos;
    }

    /**
     * move by editing position of character
     * 
     * @param direction four types of direction up, down, left and right
     * @param gameboard 2D grid build by class board
     */
    public void move(String direction, Board gameboard) {
        switch (direction) {
            case "up":
                if (pos.getRow() > 0 && gameboard.iswalkable(pos.getCol(), pos.getRow() - 1)) {
                    pos.moveUp();
                }
                break;
            case "down":
                if (pos.getRow() < gameboard.ROWS -1 && gameboard.iswalkable(pos.getCol(), pos.getRow() + 1)) {
                    pos.moveDown();
                    ;
                }
                break;
            case "left":
                if (pos.getCol() > 0 && gameboard.iswalkable(pos.getCol() - 1, pos.getRow())) {
                    pos.moveLeft();
                }
                break;
            case "right":
                if (pos.getCol() < gameboard.COLS && gameboard.iswalkable(pos.getCol() + 1, pos.getRow())) {
                    pos.moveRight();
                }
                break;
        }
    }
}

