package com.aiactivist;

/**
 * 
 * Represents position of player and enemies
 */
public class Position {
    private int row;
    private int col;

    public Position(){
        this(0,0);
    }
    
    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    /**
     * returns this row
     * 
     * @return this row
     */
    public int getRow() {
        return row;
    }

    /**
     * returns this col
     * 
     * @return this col
     */
    public int getCol() {
        return col;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public void setCol(int col) {
        this.col = col;
    }

    /**
     * Checks whether another position has the same coordinates.
     *
     * @param other the position to compare
     * @return true if both positions have the same row and column
     */
    public boolean samePosition(Position other) {
        return getRow() == other.getRow()
            && getCol() == other.getCol();
}

}