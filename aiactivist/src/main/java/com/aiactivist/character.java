package com.aiactivist;

import java.util.Queue;
import java.util.ArrayDeque;
import java.util.Map;
import java.util.HashMap;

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
     * @param gameboard 2D grid build by class board
     */
    public void move(String direction, board gameboard) {
        switch (direction) {
            case "up":
                if (position_y > 0 && gameboard.iswalkable(position_x, position_y - 1)) {
                    position_y--;
                }
                break;
            case "down":
                if (position_y < gameboard.row_size && gameboard.iswalkable(position_x, position_y + 1)) {
                    position_y++;
                }
                break;
            case "left":
                if (position_x > 0 && gameboard.iswalkable(position_x - 1, position_y)) {
                    position_x--;
                }
                break;
            case "right":
                if (position_x < gameboard.column_size && gameboard.iswalkable(position_x + 1, position_y)) {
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
        total_rewards_collected++;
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
     * @param activist  instance of character(activist) to get access to positon of
     *                  activist
     * @param gameboard 2D grid build by class board
     */
    public void move(character activist, board gameboard) {

        Queue<int[]> queue = new ArrayDeque<>();
        boolean[][] visited = new boolean[gameboard.row_size][gameboard.column_size];
        Map<String, int[]> parent = new HashMap<>();

        int[] direction_x = { 0, 0, 1, -1 };
        int[] direction_y = { -1, 1, 0, 0 };

        queue.add(new int[] { position_x, position_y });
        visited[position_y][position_x] = true;

        do {
            int[] pop = queue.remove();
            if (pop[0] == activist.position_x && pop[1] == activist.position_y) {
                break;
            }

            for (int i = 0; i < 4; i++) {
                int new_x = pop[0] + direction_x[i];
                int new_y = pop[1] + direction_y[i];
                if (gameboard.iswalkable(new_x, new_y) && !visited[new_y][new_x]) {
                    queue.add(new int[] { new_x, new_y });
                    visited[new_y][new_x] = true;

                    String key = new_x + "," + new_y;
                    parent.put(key, pop);
                }
            }
        } while (!queue.isEmpty());

        int[] target = { activist.position_x, activist.position_y };

        while (true) {
            int[] previous = parent.get(target[0] + "," + target[1]);

            if (previous == null) {
                return;
            }

            if (previous[0] == position_x && previous[1] == position_y) {
                break;
            }

            target = previous;
        }
        position_x = target[0];
        position_y = target[1];
    }
}