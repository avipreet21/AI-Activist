package com.aiactivist;

/**
 * 
 * Represents position of player and enemies
 */
public class position {
    private int row;
    private int col;

    // getters for row and col
    public int get_row() {
        return row;
    }

    public int get_col() {
        return col;
    }

    // setters for row and col
    public void set_row(int row) {
        this.row = row;
    }

    public void set_col(int col) {
        this.col = col;
    }

    public void move_right() {
        col++;
    }

    public void move_left() {
        col--;
    }

    public void move_up() {
        row--;
    }

    public void move_down() {
        row++;
    }
}
