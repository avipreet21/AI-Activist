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
    protected position pos = new position();

    pos.set_row(1);pos.set_col(0);

    /**
     * move by editing position of character
     * 
     * @param direction four types of direction up, down, left and right
     * @param gameboard 2D grid build by class board
     */
    public void move(String direction, board gameboard) {
        switch (direction) {
            case "up":
                if (pos.getRow() > 0 && gameboard.iswalkable(pos.getCol(), pos.get_row() - 1)) {
                    pos.move_up();
                }
                break;
            case "down":
                if (pos.get_row() < gameboard.row_size && gameboard.iswalkable(pos.get_col(), pos.get_row() + 1)) {
                    pos.move_down();
                    ;
                }
                break;
            case "left":
                if (pos.get_col() > 0 && gameboard.iswalkable(pos.get_col() - 1, pos.get_row())) {
                    pos.move_left();
                }
                break;
            case "right":
                if (pos.get_col() < gameboard.column_size && gameboard.iswalkable(pos.get_col() + 1, pos.get_row())) {
                    pos.move_right();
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
class enemies extends character {
    private String name;

    /**
     * overrides move from parent class(character)
     * 
     * @param activist  instance of character(activist) to get access to positon of
     *                  activist
     * @param gameboard 2D grid build by class board
     */
    public void move(character activist, board gameboard) {
        // Queue and visited for implementing breadth first search
        Queue<int[]> queue = new ArrayDeque<>();
        boolean[][] visited = new boolean[gameboard.row_size][gameboard.column_size];

        // To keep track of parents of new visited cells to reverse transverse the path.
        Map<String, int[]> parent = new HashMap<>();

        // Four neighbours cells (0,-1), (0,1), (1,0), (-1,0)
        int[] direction_x = { 0, 0, 1, -1 };
        int[] direction_y = { -1, 1, 0, 0 };

        // adding enemie position to queue and visited first
        queue.add(new int[] { position_x, position_y });
        visited[position_y][position_x] = true;

        // implementing bredth first search
        do {
            int[] pop = queue.remove();
            // if next element out of queue is equal to the poisiton of activist then break.
            if (pop[0] == activist.position_x && pop[1] == activist.position_y) {
                break;
            }
            // get four neigbour and check if they are not visited and legal move
            for (int i = 0; i < 4; i++) {
                int new_x = pop[0] + direction_x[i];
                int new_y = pop[1] + direction_y[i];
                if (gameboard.iswalkable(new_x, new_y) && !visited[new_y][new_x]) {
                    queue.add(new int[] { new_x, new_y });
                    visited[new_y][new_x] = true;

                    // save the key as child and pop as parent
                    String key = new_x + "," + new_y;
                    parent.put(key, pop);
                }
            }
        } while (!queue.isEmpty());
        // activist position is the target.
        int[] target = { activist.position_x, activist.position_y };

        while (true) {
            int[] previous = parent.get(target[0] + "," + target[1]);

            if (previous == null) {
                return;
            }

            // matched enemie position
            if (previous[0] == position_x && previous[1] == position_y) {
                break;
            }

            target = previous;
        }

        // move one step
        position_x = target[0];
        position_y = target[1];
    }
}