package com.aiactivist;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import javafx.application.Platform;
import javafx.event.Event;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration tests: a real game is started through GameController, using the
 * real Board, MainCharacter, MovingEnemy, rewards and punishments together.
 */
public class GameIntegrationTest {

    private static class RecordingView extends GameView {
        Board board;
        MainCharacter player;
        int renderCount = 0;
        int lastScore = 0;
        int lastCollected = 0;
        int lastRequired = 0;
        GameState result = null;
        int resultCount = 0;
        Boolean pauseShown = null;

        @Override
        public void render(Board board, MainCharacter mainCharacter) {
            this.board = board;
            this.player = mainCharacter;
            renderCount++;
            super.render(board, mainCharacter);
        }

        @Override
        public void updateGameStat(int score, int elapsedSeconds, int collected, int required) {
            lastScore = score;
            lastCollected = collected;
            lastRequired = required;
            super.updateGameStat(score, elapsedSeconds, collected, required);
        }

        @Override
        public void showGameResult(GameState state, MainCharacter mainCharacter, int elapsedSeconds) {
            result = state;
            resultCount++;
            super.showGameResult(state, mainCharacter, elapsedSeconds);
        }

        @Override
        public void updatePauseDisplay(boolean paused) {
            pauseShown = paused;
            super.updatePauseDisplay(paused);
        }
    }

    private RecordingView view;
    private GameController controller;
    private Board board;
    private MainCharacter player;

    @BeforeAll
    public static void startJavaFx() {
        try {
            Platform.startup(() -> {
            });
        } catch (IllegalStateException alreadyStarted) {
            // JavaFX was already started by another test class
        }
    }

    @AfterEach
    public void stopGame() {
        if (controller != null) {
            // Stops the game's Timeline so it doesn't keep ticking after the test
            onFxThread(() -> controller.endGame(GameState.LOST));
        }
    }

    //     -Helpers-

    //Runs a test body on the JavaFX thread and waits for it to finish.
    private static void onFxThread(Runnable body) {
        CompletableFuture<Void> done = new CompletableFuture<>();
        Platform.runLater(() -> {
            try {
                body.run();
                done.complete(null);
            } catch (Throwable t) {
                done.completeExceptionally(t);
            }
        });
        try {
            done.get(10, TimeUnit.SECONDS);
        } catch (ExecutionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof Error) {
                throw (Error) cause;
            }
            throw new RuntimeException(cause);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    /** Starts a new game and keeps references to its board and player. */
    private void startNewGame() {
        view = new RecordingView();
        controller = new GameController(view);
        controller.startGame();
        board = view.board;
        player = view.player;
    }

    /** Removes all enemies so they can't interfere with a test. */
    private void removeEnemies() {
        board.getEnemies().clear();
    }

    /** Removes every petition, bonus reward and AI chip from the board. */
    private void clearItems() {
        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                Cell cell = board.getCell(new Position(row, col));
                cell.setReward(null);
                cell.setPunishment(null);
            }
        }
    }

    /** Presses a direction and runs one tick. */
    private void step(Direction direction) {
        controller.handleInput(direction);
        controller.update();
    }

    private void tick(int times) {
        for (int i = 0; i < times; i++) {
            controller.update();
        }
    }

    private void assertPlayerAt(int row, int col) {
        assertEquals(row, player.getPosition().getRow(), "player row");
        assertEquals(col, player.getPosition().getCol(), "player col");
    }

    /** Walks from the start (1,1) along row 1, then down column 20 to the exit (14,20). */
    private void walkToExit() {
        for (int i = 0; i < 19; i++) {
            step(Direction.RIGHT);
        }
        for (int i = 0; i < 13; i++) {
            step(Direction.DOWN);
        }
    }

    private Scene createSceneWithKeyboard() {
        Scene scene = new Scene(new Group());
        controller.setupKeyboardInput(scene);
        return scene;
    }

    private void press(Scene scene, KeyCode key) {
        Event.fireEvent(scene, new KeyEvent(KeyEvent.KEY_PRESSED, "", "", key, false, false, false, false));
    }

    private void release(Scene scene, KeyCode key) {
        Event.fireEvent(scene, new KeyEvent(KeyEvent.KEY_RELEASED, "", "", key, false, false, false, false));
    }

    //   -Starting a game-

    // A new game starts with the player at (1,1), score 0, 10 petitions and 4 enemies.
    @Test
    public void testNewGameSetup() {
        onFxThread(() -> {
            startNewGame();

            assertNotNull(board);
            assertNotNull(player);
            assertPlayerAt(1, 1);
            assertEquals(0, player.getScore());
            assertEquals(0, player.getTotalCollectedRewards());
            assertEquals(10, board.getRequiredRegularRewards());
            assertEquals(4, board.getEnemies().size());
            assertTrue(view.renderCount >= 1);
            assertNull(view.result);
        });
    }

    // Restarting gives a new board and resets the player and score.
    @Test
    public void testRestartCreatesFreshGame() {
        onFxThread(() -> {
            startNewGame();
            removeEnemies();
            clearItems();
            board.getCell(new Position(1, 2)).setReward(new RegularReward());
            step(Direction.RIGHT);
            assertEquals(10, player.getScore());
            Board oldBoard = board;

            controller.startGame();
            board = view.board;
            player = view.player;

            assertNotSame(oldBoard, board);
            assertPlayerAt(1, 1);
            assertEquals(0, player.getScore());
            assertEquals(4, board.getEnemies().size());
        });
    }

    
    //    - Movement -

    // One key press moves the player one cell.
    @Test
    public void testPlayerMovesOneCell() {
        onFxThread(() -> {
            startNewGame();
            removeEnemies();

            step(Direction.RIGHT);

            assertPlayerAt(1, 2);
        });
    }

    // If two keys are pressed in one tick, only the last one moves the player.
    @Test
    public void testOnlyLastKeyInATickIsUsed() {
        onFxThread(() -> {
            startNewGame();
            removeEnemies();

            controller.handleInput(Direction.RIGHT);
            controller.handleInput(Direction.DOWN);
            controller.update();

            assertPlayerAt(2, 1);
        });
    }

    // Without input, the player stays still.
    @Test
    public void testNoInputNoMovement() {
        onFxThread(() -> {
            startNewGame();
            removeEnemies();

            tick(5);

            assertPlayerAt(1, 1);
        });
    }

    // Walls stop the player without ending the game.
    @Test
    public void testWallsBlockMovement() {
        onFxThread(() -> {
            startNewGame();
            removeEnemies();

            step(Direction.UP);
            assertPlayerAt(1, 1);

            step(Direction.LEFT);
            assertPlayerAt(1, 1);
            assertNull(view.result);
        });
    }
}