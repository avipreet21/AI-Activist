package com.aiactivist;

/**
 * 
 * Represents Characters such as hero(activist) and enemies(CEOs).
 */

public abstract class character {
    protected int position_x;
    protected int position_y;

    /**
     * move by editing position of character
     * 
     * @param direction four types of direction up, down, left and right
     */
    public void move(String direction) {
        switch (direction) {
            case "up":
                if (position_y > 0) {
                    position_y--;
                }
                break;
            case "down":
                if (position_y < board.row_siz e){
                    position_y++;
                }
                break;
            case "left":
                if (position_x > 0) {
                    position_x--;
                }
                break;
            case "right":
                if (position_x < board.column_size) {
                    position_x++;
                }
                break;
        }
    }
}
