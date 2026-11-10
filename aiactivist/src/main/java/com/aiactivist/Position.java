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

    public void moveRight() {
        col++;
    }

    public void moveLeft() {
        col--;
    }

    public void moveUp() {
        row--;
    }

    public void moveDown() {
        row++;
    }
}