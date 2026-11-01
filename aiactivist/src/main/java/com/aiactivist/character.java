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
    public void move(String direction, board gameboard) {
        switch (direction) {
            case "up":
                if (position_y > 0 && gameboard.iswalkable(position_x, position_y - 1)) {
                    position_y--;
                }
                break;
            case "down":
                if (position_y < gameboard.row_siz && gameboard.iswalkable(position_x, position_y + 1)) {
                    position_y++;
                }
                break;
            case "left":
                if (position_x > 0 && gameboard.iswalkable(position_x - 1, position_y)) {
                    position_x--;
                }
                break;
            case "right":
                if (position_x < gameboard.column_size && gameboard.iswalkable(position_x + 1, position_y - 1)) {
                    position_x++;
                }
                break;
        }
    }
}

/**
 * 
 * Represents activist(main character) of the game
 */
class maincharacter extends character {
    private int score;
    private int total_rewards_collected;

    /**
     * if player collects petition, player gets 10 points.
     */
    public void reward_collected() {
        score = score + 10;
    }

    /**
     * if player collects shield, player gets 20 points.
     */
    public void bonus_collected() {
        score = score + 20;
    }

    /**
     * if player collects shield, 20 p oints debucts from score.
     */
    public void punishment_collected() {
        score = score - 20;
    }
}

/**
 * 
 * Represents enemie (CEO's) of the game
 */
class enemie extends character {
    private String name;

    /**
     * overrides move from parent class(character)
     * 
     * @param activist object of character(activist) to get access to positon of
     *                 activist
     */
    public void move(character activist) {

    }
}