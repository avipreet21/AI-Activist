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

    // - Rewards and punishments -

    // Stepping on a petition adds 10 points, counts it, and removes it.
    @Test
    public void testCollectPetition() {
        onFxThread(() -> {
            startNewGame();
            removeEnemies();
            clearItems();
            board.getCell(new Position(1, 2)).setReward(new RegularReward());

            step(Direction.RIGHT);

            assertEquals(10, player.getScore());
            assertEquals(1, player.getTotalCollectedRewards());
            assertNull(board.getCell(new Position(1, 2)).getReward());
            assertEquals(10, view.lastScore);
            assertEquals(1, view.lastCollected);
            assertEquals(10, view.lastRequired);
        });
    }

    // Stepping on a bonus adds 20 points but does not count as a petition.
    @Test
    public void testCollectBonusReward() {
        onFxThread(() -> {
            startNewGame();
            removeEnemies();
            clearItems();
            board.getCell(new Position(1, 2)).setReward(new BonusReward(20));

            step(Direction.RIGHT);

            assertEquals(20, player.getScore());
            assertEquals(0, player.getTotalCollectedRewards());
            assertNull(board.getCell(new Position(1, 2)).getReward());
        });
    }

    // An AI chip at the start makes the score -20, which loses the game.
    @Test
    public void testAiChipMakesScoreNegativeAndLoses() {
        onFxThread(() -> {
            startNewGame();
            removeEnemies();
            clearItems();
            board.getCell(new Position(1, 2)).setPunishment(new Punishment());

            step(Direction.RIGHT);

            assertEquals(-20, player.getScore());
            assertNull(board.getCell(new Position(1, 2)).getPunishment());
            assertEquals(GameState.LOST, view.result);
            assertEquals(1, view.resultCount);
        });
    }

    // Boundary case: a score of exactly 0 does not lose.
    @Test
    public void testScoreOfZeroDoesNotLose() {
        onFxThread(() -> {
            startNewGame();
            removeEnemies();
            clearItems();
            board.getCell(new Position(1, 2)).setReward(new RegularReward());
            board.getCell(new Position(1, 3)).setReward(new RegularReward());
            board.getCell(new Position(1, 4)).setPunishment(new Punishment());

            step(Direction.RIGHT);
            step(Direction.RIGHT);
            step(Direction.RIGHT);

            assertEquals(0, player.getScore());
            assertNull(view.result);
        });
    }

    // Walking back over an empty cell does not collect the petition again.
    @Test
    public void testItemsOnlyCollectedOnce() {
        onFxThread(() -> {
            startNewGame();
            removeEnemies();
            clearItems();
            board.getCell(new Position(1, 2)).setReward(new RegularReward());

            step(Direction.RIGHT);
            step(Direction.LEFT);
            step(Direction.RIGHT);

            assertEquals(10, player.getScore());
            assertEquals(1, player.getTotalCollectedRewards());
        });
    }

    // - Enemies -

    // An enemy moves one cell every two ticks toward the player and catches them.
    @Test
    public void testEnemyChasesAndCatchesPlayer() {
        onFxThread(() -> {
            startNewGame();
            removeEnemies();
            clearItems();
            MovingEnemy enemy = new MovingEnemy("Elon Musk", new Position(1, 4));
            board.getEnemies().add(enemy);

            tick(2);
            assertEquals(3, enemy.getPosition().getCol());
            assertNull(view.result);

            tick(2);
            assertEquals(2, enemy.getPosition().getCol());
            assertNull(view.result);

            tick(2);
            assertEquals(GameState.LOST, view.result);
        });
    }

    // Moving onto an enemy's cell loses the game.
    @Test
    public void testPlayerWalksIntoEnemy() {
        onFxThread(() -> {
            startNewGame();
            removeEnemies();
            clearItems();
            board.getEnemies().add(new MovingEnemy("Sam Altman", new Position(1, 2)));

            step(Direction.RIGHT);

            assertEquals(GameState.LOST, view.result);
        });
    }

    // With the real board's enemies, a player who stands still is caught.
    @Test
    public void testRealEnemiesEventuallyCatchIdlePlayer() {
        onFxThread(() -> {
            startNewGame();
            clearItems();

            tick(200);

            assertEquals(GameState.LOST, view.result);
            assertEquals(1, view.resultCount);
        });
    }

    // - Winning -

    // Collecting all 10 petitions and reaching the exit wins the game.
    @Test
    public void testWinAfterCollectingAllPetitions() {
        onFxThread(() -> {
            startNewGame();
            removeEnemies();
            clearItems();
            int[][] petitions = {
                    {1, 3}, {1, 5}, {1, 7}, {1, 9}, {1, 11},
                    {1, 13}, {1, 15}, {1, 17}, {1, 19}, {5, 20}
            };
            for (int[] p : petitions) {
                board.getCell(new Position(p[0], p[1])).setReward(new RegularReward());
            }

            walkToExit();

            assertPlayerAt(14, 20);
            assertEquals(10, player.getTotalCollectedRewards());
            assertTrue(player.getScore() >= 100, "score should include all 10 petitions");
            assertEquals(GameState.WON, view.result);
            assertEquals(1, view.resultCount);
        });
    }

    // Reaching the exit without all petitions does not win.
    @Test
    public void testExitWithoutAllPetitionsDoesNotWin() {
        onFxThread(() -> {
            startNewGame();
            removeEnemies();
            clearItems();

            walkToExit();

            assertPlayerAt(14, 20);
            assertEquals(0, player.getTotalCollectedRewards());
            assertNull(view.result);
        });
    }


    // - Game over -

    // After the game ends, input and ticks do nothing.
    @Test
    public void testNothingChangesAfterGameEnds() {
        onFxThread(() -> {
            startNewGame();
            removeEnemies();
            clearItems();
            board.getCell(new Position(1, 2)).setPunishment(new Punishment());
            step(Direction.RIGHT);
            assertEquals(GameState.LOST, view.result);
            int rendersAtEnd = view.renderCount;

            step(Direction.DOWN);
            tick(5);

            assertPlayerAt(1, 2);
            assertEquals(rendersAtEnd, view.renderCount);
            assertEquals(1, view.resultCount);
        });
    }

    // - Pause -

    // Pausing stops ticks and input; resuming ignores keys pressed before.
    @Test
    public void testPauseStopsGameAndResumeClearsInput() {
        onFxThread(() -> {
            startNewGame();
            removeEnemies();

            controller.handleInput(Direction.RIGHT);
            controller.togglePause();
            assertEquals(Boolean.TRUE, view.pauseShown);

            controller.update();
            assertPlayerAt(1, 1);

            controller.handleInput(Direction.DOWN);
            controller.update();
            assertPlayerAt(1, 1);

            controller.togglePause();
            assertEquals(Boolean.FALSE, view.pauseShown);

            controller.update();
            assertPlayerAt(1, 1);

            step(Direction.DOWN);
            assertPlayerAt(2, 1);
        });
    }

    // Pause cannot be used once the game is over.
    @Test
    public void testPauseDoesNothingAfterGameEnds() {
        onFxThread(() -> {
            startNewGame();
            removeEnemies();
            clearItems();
            board.getCell(new Position(1, 2)).setPunishment(new Punishment());
            step(Direction.RIGHT);
            view.pauseShown = null;

            controller.togglePause();

            assertNull(view.pauseShown);
        });
    }


    // - Bonus shield -

    // A bonus appears on a valid cell and disappears after 20 ticks.
    @Test
    public void testBonusSpawnsAndExpires() {
        onFxThread(() -> {
            startNewGame();
            removeEnemies();

            // The shield appears randomly (3% per tick), so wait for it
            Position bonusPos = null;
            BonusReward bonus = null;
            for (int i = 0; i < 2000 && bonus == null; i++) {
                controller.update();
                for (int row = 0; row < board.getRows() && bonus == null; row++) {
                    for (int col = 0; col < board.getCols(); col++) {
                        Position pos = new Position(row, col);
                        if (board.getCell(pos).getReward() instanceof BonusReward) {
                            bonus = (BonusReward) board.getCell(pos).getReward();
                            bonusPos = pos;
                            break;
                        }
                    }
                }
            }
            assertNotNull(bonus, "a bonus reward should spawn");
            assertTrue(board.isWalkable(bonusPos));
            assertFalse(board.getCell(bonusPos).isStart());
            assertFalse(board.getCell(bonusPos).isExit());

            tick(19);
            assertSame(bonus, board.getCell(bonusPos).getReward());

            tick(1);
            assertNotSame(bonus, board.getCell(bonusPos).getReward());
        });
    }

    // - Keyboard -

    // WASD and arrow keys move the player in the right direction.
    @Test
    public void testKeyboardWasdAndArrows() {
        onFxThread(() -> {
            startNewGame();
            removeEnemies();
            Scene scene = createSceneWithKeyboard();

            press(scene, KeyCode.D);
            release(scene, KeyCode.D);
            press(scene, KeyCode.D);
            controller.update();
            assertPlayerAt(1, 2);
            release(scene, KeyCode.D);

            press(scene, KeyCode.DOWN);
            controller.update();
            assertPlayerAt(2, 2);
            release(scene, KeyCode.DOWN);

            press(scene, KeyCode.A);
            controller.update();
            assertPlayerAt(2, 1);
            release(scene, KeyCode.A);

            press(scene, KeyCode.UP);
            controller.update();
            assertPlayerAt(1, 1);
        });
    }

    // Holding a key moves every tick; releasing it stops the player.
    @Test
    public void testHoldingKeyKeepsMoving() {
        onFxThread(() -> {
            startNewGame();
            removeEnemies();
            Scene scene = createSceneWithKeyboard();

            press(scene, KeyCode.RIGHT);
            tick(3);
            assertPlayerAt(1, 4);

            release(scene, KeyCode.RIGHT);
            tick(3);
            assertPlayerAt(1, 4);
        });
    }

    // Releasing a different key does not stop the current movement.
    @Test
    public void testReleasingOtherKeyDoesNotStop() {
        onFxThread(() -> {
            startNewGame();
            removeEnemies();
            Scene scene = createSceneWithKeyboard();

            press(scene, KeyCode.D);
            release(scene, KeyCode.S);
            tick(2);

            assertPlayerAt(1, 3);
        });
    }

    // Keys that are not game controls are ignored.
    @Test
    public void testNonGameKeysIgnored() {
        onFxThread(() -> {
            startNewGame();
            removeEnemies();
            Scene scene = createSceneWithKeyboard();

            press(scene, KeyCode.SPACE);
            release(scene, KeyCode.SPACE);
            tick(2);

            assertPlayerAt(1, 1);
        });
    }
}