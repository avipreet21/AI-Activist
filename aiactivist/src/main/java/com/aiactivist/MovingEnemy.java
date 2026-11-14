package com.aiactivist;

import java.util.Queue;
import java.util.ArrayDeque;
import java.util.Map;
import java.util.HashMap;

/**
 * 
 * Represents enemie (CEO's) of the game
 */
class MovingEnemy extends MovingCharacter {
    private String name;

    public MovingEnemy(String name, Position pos){
        super(pos);
        this.name = name;
    }

    /**
     * gets the name of this enemy
     * 
     * @return the name of this enemy
     */
    public String getName() {
        return name;
    }

    /**
     * overrides move from parent class(character)
     * 
     * @param activist  instance of character(activist) to get access to positon of
     *                  activist
     * @param gameboard 2D grid build by class board
     */
    public void update(Board gameboard, MainCharacter activist) {
        // Check the distance between the enemy and the player
        int distance = Math.abs(pos.getRow() - activist.getPosition().getRow())
                     + Math.abs(pos.getCol() - activist.getPosition().getCol());

        // Moves randomly when the player is outside detection range
        if (distance > 5) {
            Direction[] directions = Direction.values();
            int start = java.util.concurrent.ThreadLocalRandom.current().nextInt(directions.length);

            for (int i = 0; i < directions.length; i++) {
                Direction direction = directions[(start + i) % directions.length];

                if (move(direction, gameboard)) {
                    return;
                }
            }
            return;
        }

        // Queue and visited for implementing breadth first search
        Queue<int[]> queue = new ArrayDeque<>();
        boolean[][] visited = new boolean[Board.ROWS][Board.COLS];

        // To keep track of parents of new visited cells to reverse transverse the path.
        Map<String, int[]> parent = new HashMap<>();

        // Four neighbours cells (0,-1), (0,1), (1,0), (-1,0)
        int[] direction_x = { 0, 0, 1, -1 };
        int[] direction_y = { -1, 1, 0, 0 };

        // adding enemie position to queue and visited first
        queue.add(new int[] { pos.getCol(), pos.getRow() });
        visited[pos.getRow()][pos.getCol()] = true;

        // implementing bredth first search
        do {
            int[] pop = queue.remove();
            // if next element out of queue is equal to the poisiton of activist then break.
            if (pop[0] == activist.pos.getCol() && pop[1] == activist.pos.getRow()) {
                break;
            }
            // get four neigbour and check if they are not visited and legal move
            for (int i = 0; i < 4; i++) {
                int new_x = pop[0] + direction_x[i];
                int new_y = pop[1] + direction_y[i];
                if (gameboard.isWalkable(new Position(new_y, new_x)) && !visited[new_y][new_x]) {
                    queue.add(new int[] { new_x, new_y });
                    visited[new_y][new_x] = true;

                    // save the key as child and pop as parent
                    String key = new_x + "," + new_y;
                    parent.put(key, pop);
                }
            }
        } while (!queue.isEmpty());
        // activist position is the target.
        int[] target = { activist.pos.getCol(), activist.pos.getRow() };

        while (true) {
            int[] previous = parent.get(target[0] + "," + target[1]);

            if (previous == null) {
                return;
            }

            // matched enemie position
            if (previous[0] == pos.getCol() && previous[1] == pos.getRow()) {
                break;
            }

            target = previous;
        }

        // move one step
        pos.setCol(target[0]);
        pos.setRow(target[1]);
    }
}