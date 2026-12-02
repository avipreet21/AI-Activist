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
        Position next;
        next = move(direction);

        if (!gameboard.isWalkable(next)) {
            return false;
        }

        pos.setRow(next.getRow());
        pos.setCol(next.getCol());
        
        return true;
    }

    /**
     * returns the current position of this player
     * 
     * @return the current position of this player
     */
    public Position getPosition() {
        return pos;
    }

    public Position move(Direction direction) {
        if (direction == Direction.UP) {
            return moveUp();
        } else if (direction == Direction.DOWN) {
            return moveDown();
        } else if (direction == Direction.LEFT) {
            return moveLeft();
        } else {
            return moveRight();
        }
    }

    public Position moveUp() {
        return new Position(pos.getRow() - 1, pos.getCol());
    }

    public Position moveDown() {
        return new Position(pos.getRow() + 1, pos.getCol());
    }

    public Position moveLeft() {
        return new Position(pos.getRow(), pos.getCol() - 1);
    }

    public Position moveRight() {
        return new Position(pos.getRow(), pos.getCol() + 1);
    }
}