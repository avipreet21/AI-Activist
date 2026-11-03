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
    
    /**
    * Creates a position with the specified coordinates.
    *
    * @param row the row coordinate
    * @param col the column coordinate
    */
    public Position(int row, int col) {
        this.row = row;
        this.col = col;
    }

    // getters for row and col

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    // setters for row and col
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
