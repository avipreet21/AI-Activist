package com.aiactivist;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import javafx.scene.Scene;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.KeyCode;

//Runs the game loops
public class GameController {

    private static final int TICK_MS = 500;     // time between ticks
    private static final int BONUS_DURATION_TICKS = 20;   // how long a shield stays
    private static final double BONUS_SPAWN_CHANCE = 0.03;

    private Board board;
    private MainCharacter mainCharacter;
    private GameState state;
    private int elapsedSeconds;
    private final GameView view;

    private final Timeline timer;
    private final Random random = new Random();
    private int tickCount;
    private Direction pendingDirection;  // key pressed since the last tick
    private Direction heldDirection;
    private BonusReward activeBonus;     // shield on the board or null
    private Position activeBonusPosition;

    public GameController(GameView view) {
        this.view = view;
        timer = new Timeline(new KeyFrame(Duration.millis(TICK_MS), e -> update()));
        timer.setCycleCount(Animation.INDEFINITE);
    }

    /**
     * Loads the map, puts the activist on the starting cell 
     * and starts the ticking
     */
    public void startGame() {
        timer.stop();

        board = new Board();

        // Copy the start position so moving the player doesn't move the board's start cell
        Position start = board.getStartPosition();
        mainCharacter = new MainCharacter(new Position(start.getRow(), start.getCol()));

        state = GameState.RUNNING;
        elapsedSeconds = 0;
        tickCount = 0;
        pendingDirection = null;

        activeBonus = null;
        activeBonusPosition = null;
        pendingDirection = null;
        heldDirection = null;

        view.render(board, mainCharacter);
        timer.play();
    }

    /**
     * Updates the game state for each tick. Moves the player for one cell
     * and updates the enemy. Handles rewards and checks for wins or loses
     * and refresh the display
     */
    public void update() {

        if (state != GameState.RUNNING) {
            return;
        }

        tickCount++;
        elapsedSeconds = (tickCount * TICK_MS) / 1000;

        // Move the player at most one cell per tick
        updatePlayerMovement();

        if (state != GameState.RUNNING) {
            return;
        }

        if (endIfCaught()) {
            return;
        }

        // Enemies move 1 tick at a time
        for (MovingEnemy enemy : board.getEnemies()) {
                enemy.update(board, mainCharacter);
            }
        
        if (endIfCaught()) {
            return;
        }

        updateBonus();
        spawnBonus();
        checkGameStatus();

        if (state == GameState.RUNNING) {
            view.render(board, mainCharacter);
            refreshStats();
        }
    }

    // Sends the current score, time and petition count to the view
    private void refreshStats() {
        view.updateGameStat(
                mainCharacter.getScore(),
                elapsedSeconds,
                mainCharacter.getTotalCollectedRewards(),
                board.getRequiredRegularRewards()
        );
    }

    // Ends the game as lost if an enemy has caught the player
    private boolean endIfCaught() {
        if (isCaughtByEnemy()) {
            endGame(GameState.LOST);
            return true;
        }
        return false;
    }
     /**
    * Updates the player's movement once per game tick.
    * Prioritizes buffered keyboard input over the currently held key.
    * Handles rewards and punishments after successful movement.
    */
    private void updatePlayerMovement() {
        Direction direction;

        // Prioritize the most recent keyboard input
        if (pendingDirection != null) {
            direction = pendingDirection;
        } else {
            // Continue moving if a movement key is still held
            direction = heldDirection;
        }

        // Clear the buffered input after retrieving it
        pendingDirection = null;

        // Move only if a valid direction is available
        if (direction != null) {
            boolean moved = mainCharacter.move(direction, board);

            // Process rewards and punishments after successful movement
            if (moved) {
                handleCellContents();
            }
        }
    }

    /**
     * Checks whether en emepy has caught the player
     * 
     * @return true if the enemy has caught the player
     */
    private boolean isCaughtByEnemy() {
        Position playerPos = mainCharacter.getPosition();

        for (MovingEnemy enemy : board.getEnemies()) {
            Position enemyPos = enemy.getPosition();

            if (playerPos.getRow() == enemyPos.getRow() &&
                playerPos.getCol() == enemyPos.getCol()) {
                    return true;
            }
        }

        return false;
    }

    /**
     * End the game and show the final result
     * 
     * @param result the final game state
     */
    public void endGame(GameState result) {
        state = result;
        timer.stop();

        refreshStats();

        view.showGameResult(result, mainCharacter, elapsedSeconds);
    }

    /**
     * Handles rewards and punishments based on the player's current location
     */
    private void handleCellContents() {
        Cell cell = board.getCell(mainCharacter.getPosition());

        if (cell.getReward() instanceof RegularReward) {
            // Regular petition
            mainCharacter.collectRegularReward((RegularReward) cell.getReward());
            cell.setReward(null);
        } else if (cell.getReward() instanceof BonusReward) {
            // Bonus Reward
            mainCharacter.collectBonusReward((BonusReward) cell.getReward());

            if (cell.getReward() == activeBonus) {
                activeBonus = null;
                activeBonusPosition = null;
            }

            cell.setReward(null);
        }

        // AI Chip
        if (cell.getPunishment() != null) {
            mainCharacter.takePenalty(cell.getPunishment());
            cell.setPunishment(null);
        }
    }
    
    /**
     * Converts a keyboard key into its corresponding movement direction.
     * Returns null if the key is not a movement control.
     */
    private Direction getDirection(KeyCode key) {
        return switch (key) {
            case W, UP -> Direction.UP;
            case S, DOWN -> Direction.DOWN;
            case A, LEFT -> Direction.LEFT;
            case D, RIGHT -> Direction.RIGHT;
            default -> null;
        };
    }

    /**
     * Sets up keyboard input for player movement.
     * Supports WASD and arrow keys.
     * 
     * @param scene the JavaFX scene used to detect keyboard input
     */
    public void setupKeyboardInput(Scene scene) {
        scene.addEventHandler(KeyEvent.KEY_PRESSED, event -> {
            Direction direction = getDirection(event.getCode());

            if (direction != null) {
                handleInput(direction);
                event.consume();
            }
        });

        scene.addEventHandler(KeyEvent.KEY_RELEASED, event -> {
            Direction direction = getDirection(event.getCode());

            if (direction != null) {
                if (heldDirection == direction) {
                    heldDirection = null;
                }
                event.consume();
            }
        });
    }

    /**
     * Saves the player's direction for the next tick
     * 
     * @param direction the direction the player wants to move to 
     */
    public void handleInput(Direction direction) {
        if (state == GameState.RUNNING && direction != null) {
            pendingDirection = direction;
            heldDirection = direction;
        }
    }

    /**
     * sometimes places a shield on a random empty cell
     */
    public void spawnBonus() {
        if (activeBonus != null || random.nextDouble() >= BONUS_SPAWN_CHANCE) {
            return;
        }

        List<Position> freeCells = new ArrayList<>();

        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                Position pos = new Position(row, col);
                if (isFreeForBonus(pos)) {
                    freeCells.add(pos);
                }
            }
        }

        if (freeCells.isEmpty()) {
            return;
        }

        Position spot = freeCells.get(random.nextInt(freeCells.size()));
        activeBonus = new BonusReward(BONUS_DURATION_TICKS);
        activeBonusPosition = spot;
        board.getCell(spot).setReward(activeBonus);
    }

    /**
     * lose the game when score goes negative win on the exit with 
     * all petitions collected
     */
    public void checkGameStatus() {
        if (state != GameState.RUNNING) {
            return;
        }

        if (mainCharacter.getScore() < 0) {
            endGame(GameState.LOST);
            return;
        }

        Cell current = board.getCell(mainCharacter.getPosition());
        boolean allPetition = mainCharacter.getTotalCollectedRewards() >= board.getRequiredRegularRewards();

        if (current.isExit() && allPetition) {
            endGame(GameState.WON);
        }
    }

    /**
     * Pause a running game or resuming a paused game
     */
    public void togglePause() {
        if (state == GameState.RUNNING) {
            state = GameState.PAUSED;
            timer.stop();

            // Clear buffered and held keyboard inputs
            pendingDirection = null;
            heldDirection = null;

            view.updatePauseDisplay(true);

        } else if (state == GameState.PAUSED) {
            state = GameState.RUNNING;

            // Prevent movement from previous keyboard inputs
            pendingDirection = null;
            heldDirection = null;

            timer.play();
            view.updatePauseDisplay(false);
        }
    }

    /**
     * Count the shield down and remove when expired
     */
    private void updateBonus() {
        if (activeBonus == null) {
            return;
        }

        activeBonus.tick();

        if (activeBonus.isExpired()) {
            Cell cell = board.getCell(activeBonusPosition);

            if (cell.getReward() == activeBonus) {
                cell.setReward(null);
            }

            activeBonus = null;
            activeBonusPosition = null;
        }
    }

    /**
     * A shield needs an open cell with no character on it
     * 
     * @param pos checks whether this position is avaliable to place a
     * bonus reward
     * @return whether it is free to place a bonus reward
     */
    private boolean isFreeForBonus(Position pos) {
        Cell cell = board.getCell(pos);

        if (cell == null || !cell.isWalkable() || cell.isStart() || cell.isExit() || cell.getReward() != null || cell.getPunishment() != null) {
            return false;
        }

        if (samePosition(pos, mainCharacter.getPosition())){
            return false;
        }

        for (MovingEnemy enemy : board.getEnemies()) {
            if (samePosition(pos, enemy.getPosition())) {
                return false;
            }
        }

        return true;
    }

    /**
     * Checks if the two positions are at the same place
     * 
     * @param a the position to compare
     * @param b the position to compare
     * @return whether the two positions are the same place
     */
    private boolean samePosition(Position a, Position b) {
        return a.getRow() == b.getRow() && a.getCol() == b.getCol();
    }
}