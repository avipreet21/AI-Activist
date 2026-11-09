package com.aiactivist;

/**
 * 
 * Represents Characters such as hero(activist) and enemies(CEOs).
 */
public abstract class MovingCharacter {
    protected Position pos;
    
    public MovingCharacter(Position pos){
        this.pos = pos;
    }

    /**
     * move by editing position of character
     * 
     * @param direction four types of direction up, down, left and right
     * @param gameboard 2D grid build by class board
     */
    public boolean move(Direction direction, Board gameboard) {
        switch (direction) {
            case UP:
                if (gameboard.isWalkable(new Position(pos.getRow() - 1, pos.getCol()))) {
                    pos.moveUp();
                    return true;
                }
                break;
            case DOWN:
                if (gameboard.isWalkable(new Position(pos.getRow() + 1, pos.getCol()))) {
                    pos.moveDown();
                    return true;
                }
                break;
            case LEFT:
                if (gameboard.isWalkable(new Position(pos.getRow(), pos.getCol() - 1))) {
                    pos.moveLeft();
                    return true;
                }
                break;
            case RIGHT:
                if (gameboard.isWalkable(new Position(pos.getRow(), pos.getCol() + 1))) {
                    pos.moveRight();
                    return true;
                }
                break;
        }
        return false;
    }

    /**
     * returns the current position of this player
     * 
     * @return the current position of this player
     */
    public Position getPosition() {
        return pos;
    }
}