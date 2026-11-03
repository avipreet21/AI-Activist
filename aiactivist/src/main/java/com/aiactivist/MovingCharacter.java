package com.aiactivist;

import java.util.Queue;
import java.util.ArrayDeque;
import java.util.Map;
import java.util.HashMap;

/**
 * 
 * Represents Characters such as hero(activist) and enemies(CEOs).
 */

public abstract class MovingCharacter {
    protected position pos;
    
    public MovingCharacter(position pos){
        this.pos = pos;
    }

    /**
     * move by editing position of character
     * 
     * @param direction four types of direction up, down, left and right
     * @param gameboard 2D grid build by class board
     */
    public void move(String direction, Board gameboard) {
        switch (direction) {
            case "up":
                if (pos.getRow() > 0 && gameboard.iswalkable(pos.getCol(), pos.getRow() - 1)) {
                    pos.moveUp();
                }
                break;
            case "down":
                if (pos.getRow() < gameboard.ROWS -1 && gameboard.iswalkable(pos.getCol(), pos.getRow() + 1)) {
                    pos.moveDown();
                    ;
                }
                break;
            case "left":
                if (pos.getCol() > 0 && gameboard.iswalkable(pos.getCol() - 1, pos.getRow())) {
                    pos.moveLeft();
                }
                break;
            case "right":
                if (pos.getCol() < gameboard.COLS && gameboard.iswalkable(pos.getCol() + 1, pos.getRow())) {
                    pos.moveRight();
                }
                break;
        }
    }
}

/**
 * 
 * Represents activist(main character) of the game
 */
class MainCharacter extends MovingCharacter {
    private int score= 0;
    private int total_rewards_collected= 0;

    /**
     * if player collects petition, player gets 10 points.
     */
    public void collectRewards() {
        score = score + 10;
        total_rewards_collected++;
    }

    /**
     * if player collects shield, player gets 20 points.
     */
    public void collectedBonus() {
        score = score + 20;
    }

    /**
     * if player collects shield, 20 p oints debucts from score.
     */
    public void takePenalty() {
        score = score - 20;
    }
}

/**
 * 
 * Represents enemie (CEO's) of the game
 */
class MovingEnemy extends MovingCharacter {
    private String name;

    /**
     * overrides move from parent class(character)
     * 
     * @param activist  instance of character(activist) to get access to positon of
     *                  activist
     * @param gameboard 2D grid build by class board
     */
    public void update(character activist, board gameboard) {
        // Queue and visited for implementing breadth first search
        Queue<int[]> queue = new ArrayDeque<>();
        boolean[][] visited = new boolean[gameboard.ROWS][gameboard.COLS];

        // To keep track of parents of new visited cells to reverse transverse the path.
        Map<String, int[]> parent = new HashMap<>();

        // Four neighbours cells (0,-1), (0,1), (1,0), (-1,0)
        int[] direction_x = { 0, 0, 1, -1 };
        int[] direction_y = { -1, 1, 0, 0 };

        // adding enemie position to queue and visited first
        queue.add(new int[] { pos.getCol(), pos.getRow() });
        visited[pos.getRow][pos.getCol()] = true;

        // implementing bredth first search
        do {
            int[] pop = queue.remove();
            // if next element out of queue is equal to the poisiton of activist then break.
            if (pop[0] == activist.pos.getCol() && pop[1] == activist.pos) {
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