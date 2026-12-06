package com.aiactivist;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import javafx.application.Platform;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.event.Event;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class GameControllerTest {

    // Start the JavaFX toolkit once, so Timeline and keyboard events work.
    @BeforeAll
    static void startJavaFX() throws Exception {
        CountDownLatch ready = new CountDownLatch(1);
        try {
            Platform.startup(ready::countDown);
        } catch (IllegalStateException alreadyStarted) {
            Platform.runLater(ready::countDown);
        }
        assertTrue(ready.await(10, TimeUnit.SECONDS), "JavaFX did not start");
    }

    static <T> T onFX(Callable<T> action) throws Exception {
        if (Platform.isFxApplicationThread()) return action.call();
        FutureTask<T> task = new FutureTask<>(action);
        Platform.runLater(task);
        return task.get(10, TimeUnit.SECONDS);
    }

    GameController game;
    GameView view;
    Board board;
    MainCharacter player;

    void set(String name, Object value) throws Exception {
        Field f = GameController.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(game, value);
    }

    Object get(String name) throws Exception {
        Field f = GameController.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(game);
    }

    boolean free(Position pos) throws Exception {
        Method m = GameController.class.getDeclaredMethod("isFreeForBonus", Position.class);
        m.setAccessible(true);
        return (boolean) m.invoke(game, pos);
    }

    void updateBonus() throws Exception {
        Method m = GameController.class.getDeclaredMethod("updateBonus");
        m.setAccessible(true);
        m.invoke(game);
    }

    @BeforeEach
    void setup() throws Exception {
        view = new GameView();
        game = new GameController(view);
        board = new Board();
        board.getEnemies().clear();
        player = new MainCharacter(new Position(1, 1));
        set("board", board);
        set("mainCharacter", player);
        set("state", GameState.RUNNING);
    }

    @Test
    void movesRight() {
        game.handleInput(Direction.RIGHT);
        game.update();
        assertEquals(2, player.getPosition().getCol());
    }

    @Test
    void cannotMoveIntoWall() {
        game.handleInput(Direction.LEFT);
        game.update();
        assertEquals(1, player.getPosition().getCol());
    }

    @Test
    void updateWithoutInput() {
        game.update();
        assertEquals(1, player.getPosition().getRow());
        assertEquals(1, player.getPosition().getCol());
    }

    @Test
    void collectsRegularReward() {
        player.getPosition().setRow(2);
        player.getPosition().setCol(4);
        game.handleInput(Direction.RIGHT);
        game.update();
        assertEquals(10, player.getScore());
        assertEquals(1, player.getTotalCollectedRewards());
        assertNull(board.getCell(new Position(2, 5)).getReward());
    }

    @Test
    void collectsBonusReward() {
        board.getCell(new Position(1, 2)).setReward(new BonusReward(20));
        game.handleInput(Direction.RIGHT);
        game.update();
        assertEquals(20, player.getScore());
        assertNull(board.getCell(new Position(1, 2)).getReward());
    }

    @Test
    void collectsActiveBonus() throws Exception {
        BonusReward bonus = new BonusReward(20);
        board.getCell(new Position(1, 2)).setReward(bonus);
        set("activeBonus", bonus);
        set("activeBonusPosition", new Position(1, 2));
        game.handleInput(Direction.RIGHT);
        game.update();
        assertEquals(20, player.getScore());
        assertNull(get("activeBonus"));
        assertNull(get("activeBonusPosition"));
    }

    @Test
    void testNullInput() throws Exception {
        game.handleInput(null);
        assertNull(get("pendingDirection"));
    }

    @Test
    void bonusCannotSpawnOutsideBoard() throws Exception {
        assertFalse(free(new Position(-1, 0)));
    }

    @Test
    void bonusCannotSpawnOnWall() throws Exception {
        assertFalse(free(new Position(0, 0)));
    }

    @Test
    void bonusCannotSpawnOnStart() throws Exception {
        assertFalse(free(new Position(1, 1)));
    }

    @Test
    void bonusCannotSpawnOnExit() throws Exception {
        assertFalse(free(board.getExitPosition()));
    }

    @Test
    void bonusCannotSpawnOnReward() throws Exception {
        assertFalse(free(new Position(2, 5)));
    }

    @Test
    void bonusCannotSpawnOnPunishment() throws Exception {
        board.getCell(new Position(1, 2)).setPunishment(new Punishment());
        assertFalse(free(new Position(1, 2)));
    }

    @Test
    void bonusCannotSpawnOnPlayer() throws Exception {
        player.getPosition().setCol(2);
        assertFalse(free(new Position(1, 2)));
    }

    @Test
    void bonusCannotSpawnOnEnemy() throws Exception {
        board.getEnemies().add(new MovingEnemy("Enemy", new Position(1, 2)));
        assertFalse(free(new Position(1, 2)));
    }

    @Test
    void bonusCanSpawnOnEmptyCell() throws Exception {
        assertTrue(free(new Position(1, 2)));
    }

    @Test
    void bonusExpires() throws Exception {
        BonusReward bonus = new BonusReward(1);
        Position pos = new Position(1, 2);
        board.getCell(pos).setReward(bonus);
        set("activeBonus", bonus);
        set("activeBonusPosition", pos);
        updateBonus();
        assertTrue(bonus.isExpired());
        assertNull(board.getCell(pos).getReward());
        assertNull(get("activeBonus"));
    }

    @Test
    void bonusDoesNotExpireEarly() throws Exception {
        BonusReward bonus = new BonusReward(5);
        Position pos = new Position(1, 2);
        board.getCell(pos).setReward(bonus);
        set("activeBonus", bonus);
        set("activeBonusPosition", pos);
        updateBonus();
        assertFalse(bonus.isExpired());
        assertSame(bonus, board.getCell(pos).getReward());
    }

    @Test
    void playerDoesNotWinWithoutAllRewards() throws Exception {
        Position exit = board.getExitPosition();
        player.getPosition().setRow(exit.getRow());
        player.getPosition().setCol(exit.getCol());
        game.checkGameStatus();
        assertEquals(GameState.RUNNING, get("state"));
    }

    @Test
    void testEndGame() throws Exception {
        game.endGame(GameState.LOST);
        assertEquals(GameState.LOST, get("state"));
    }

    @Test
    void testPauseAndResume() throws Exception {
        onFX(() -> {
            game.togglePause();
            assertEquals(GameState.PAUSED, get("state"));
            game.togglePause();
            assertEquals(GameState.RUNNING, get("state"));
            game.togglePause(); // Stop the timeline when the test finishes.
            return null;
        });
    }

    @Test
    void testEnemyCatchesPlayer() throws Exception {
        board.getEnemies().add(new MovingEnemy("Enemy", new Position(1, 1)));
        game.update();
        assertEquals(GameState.LOST, get("state"));
    }

    @Test
    void testEnemyDifferentColumn() throws Exception {
        board.getEnemies().add(new MovingEnemy("Enemy", new Position(1, 10)));
        game.update();
        assertEquals(GameState.RUNNING, get("state"));
    }

    @Test
    void testEnemyDifferentRow() throws Exception {
        board.getEnemies().add(new MovingEnemy("Enemy", new Position(10, 1)));
        game.update();
        assertEquals(GameState.RUNNING, get("state"));
    }

    // Only the tests below use mocked dependencies.
    void setupMocks() throws Exception {
        view = mock(GameView.class);
        board = mock(Board.class);
        player = mock(MainCharacter.class);
        game = new GameController(view);
        set("board", board);
        set("mainCharacter", player);
        set("state", GameState.RUNNING);
    }

    @Test
    void losesWhenScoreIsNegative() throws Exception {
        setupMocks();
        when(player.getScore()).thenReturn(-10);
        game.checkGameStatus();
        assertEquals(GameState.LOST, get("state"));
        verify(view).showGameResult(eq(GameState.LOST), eq(player), anyInt());
    }

    @Test
    void winsWithAllRewardsAtExit() throws Exception {
        setupMocks();
        Cell exit = mock(Cell.class);
        when(player.getPosition()).thenReturn(new Position(14, 20));
        when(board.getCell(any(Position.class))).thenReturn(exit);
        when(exit.isExit()).thenReturn(true);
        when(player.getTotalCollectedRewards()).thenReturn(10);
        when(board.getRequiredRegularRewards()).thenReturn(10);

        game.checkGameStatus();
        assertEquals(GameState.WON, get("state"));
        verify(view).showGameResult(eq(GameState.WON), eq(player), anyInt());
    }

    @Test
    void cannotWinAwayFromExit() throws Exception {
        setupMocks();
        Cell cell = mock(Cell.class);
        when(player.getPosition()).thenReturn(new Position(1, 2));
        when(board.getCell(any(Position.class))).thenReturn(cell);
        when(player.getTotalCollectedRewards()).thenReturn(10);
        when(board.getRequiredRegularRewards()).thenReturn(10);

        game.checkGameStatus();
        assertEquals(GameState.RUNNING, get("state"));
        verify(view, never()).showGameResult(any(), any(), anyInt());
    }

    @Test
    void collisionBeforeEnemyMovesEndsGame() throws Exception {
        setupMocks();
        MovingEnemy enemy = mock(MovingEnemy.class);
        when(player.getPosition()).thenReturn(new Position(1, 1));
        when(enemy.getPosition()).thenReturn(new Position(1, 1));
        when(board.getEnemies()).thenReturn(List.of(enemy));

        game.update();
        assertEquals(GameState.LOST, get("state"));
        verify(enemy, never()).update(any(), any());
    }

    @Test
    void collisionAfterEnemyMovesEndsGame() throws Exception {
        setupMocks();
        MovingEnemy enemy = mock(MovingEnemy.class);
        when(player.getPosition()).thenReturn(new Position(1, 1));
        when(enemy.getPosition()).thenReturn(
                new Position(1, 2), new Position(1, 1));
        when(board.getEnemies()).thenReturn(List.of(enemy));
        
        set("tickCount", 1);
        game.update();
        assertEquals(GameState.LOST, get("state"));
        verify(enemy).update(board, player);
    }

    @Test
    void endGameUpdatesView() throws Exception {
        setupMocks();
        game.endGame(GameState.WON);
        assertEquals(GameState.WON, get("state"));
        verify(view).updateGameStat(anyInt(), anyInt(), anyInt(), anyInt());
        verify(view).showGameResult(eq(GameState.WON), eq(player), anyInt());
    }

    @Test
    void noNewBonusWhenOneIsAlreadyActive() throws Exception {
        setupMocks();
        BonusReward existing = new BonusReward(5);
        set("activeBonus", existing);
        game.spawnBonus();
        assertSame(existing, get("activeBonus"));
        verify(board, never()).getRows();
    }

    // New tests targeting methods that remained red in JaCoCo.

    @Test
    void startGameInitializesBoardAndPlayer() throws Exception {
        setupMocks(); // No real window or rendering needed.
        onFX(() -> {
            game.startGame();
            try {
                assertEquals(GameState.RUNNING, get("state"));
                assertNotNull(get("board"));
                assertNotNull(get("mainCharacter"));
                verify(view).render(any(Board.class), any(MainCharacter.class));
            } finally {
                game.togglePause(); // Stop the JavaFX animation timer.
            }
            return null;
        });
    }

  @Test
void keyboardPressesAndReleases() throws Exception {
    onFX(() -> {
        Scene scene = new Scene(new Group());
        game.setupKeyboardInput(scene);

        KeyCode[] keys = {
            KeyCode.W, KeyCode.UP,
            KeyCode.S, KeyCode.DOWN,
            KeyCode.A, KeyCode.LEFT,
            KeyCode.D, KeyCode.RIGHT
        };

        Direction[] directions = {
            Direction.UP, Direction.UP,
            Direction.DOWN, Direction.DOWN,
            Direction.LEFT, Direction.LEFT,
            Direction.RIGHT, Direction.RIGHT
        };

        for (int i = 0; i < keys.length; i++) {

            // Simulate pressing a movement key
            KeyEvent press = new KeyEvent(
                    KeyEvent.KEY_PRESSED, "", "", keys[i],
                    false, false, false, false);

            Event.fireEvent(scene, press);

            // Both directions should store the keyboard input
            assertEquals(directions[i], get("pendingDirection"));
            assertEquals(directions[i], get("heldDirection"));

            // Simulate releasing the movement key
            KeyEvent release = new KeyEvent(
                    KeyEvent.KEY_RELEASED, "", "", keys[i],
                    false, false, false, false);

            Event.fireEvent(scene, release);

            // Continuous movement should stop
            assertNull(get("heldDirection"));

            // Buffered input should remain until the next tick
            assertEquals(directions[i], get("pendingDirection"));
        }

        // Clear buffered input before testing non-movement keys
        set("pendingDirection", null);

        // Pressing SPACE should not register movement
        Event.fireEvent(scene, new KeyEvent(
                KeyEvent.KEY_PRESSED, "", "", KeyCode.SPACE,
                false, false, false, false));

        assertNull(get("pendingDirection"));
        assertNull(get("heldDirection"));

        // Releasing SPACE should not register movement
        Event.fireEvent(scene, new KeyEvent(
                KeyEvent.KEY_RELEASED, "", "", KeyCode.SPACE,
                false, false, false, false));

        assertNull(get("pendingDirection"));
        assertNull(get("heldDirection"));

        return null;
    });
}

    @Test
    void keyboardReleaseOfDifferentKeyKeepsDirection() throws Exception {
        onFX(() -> {
            Scene scene = new Scene(new Group());
            game.setupKeyboardInput(scene);
            game.handleInput(Direction.RIGHT);
            Event.fireEvent(scene, new KeyEvent(KeyEvent.KEY_RELEASED, "", "",
                    KeyCode.W, false, false, false, false));
            assertEquals(Direction.RIGHT, get("pendingDirection"));
            return null;
        });
    }

    @Test
    void bonusSpawnsAtAFreeCell() throws Exception {
        set("random", new Random() {
            @Override public double nextDouble() { return 0.0; }
            @Override public int nextInt(int bound) { return 0; }
        });
        game.spawnBonus();
        BonusReward bonus = (BonusReward) get("activeBonus");
        Position position = (Position) get("activeBonusPosition");
        assertNotNull(bonus);
        assertNotNull(position);
        assertSame(bonus, board.getCell(position).getReward());
    }

    @Test
    void bonusDoesNotSpawnWhenChanceFails() throws Exception {
        set("random", new Random() {
            @Override public double nextDouble() { return 0.5; }
        });
        game.spawnBonus();
        assertNull(get("activeBonus"));
    }

    @Test
    void bonusDoesNotSpawnWithoutFreeCells() throws Exception {
        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                board.getCell(new Position(row, col)).setWall(true);
            }
        }
        set("random", new Random() {
            @Override public double nextDouble() { return 0.0; }
        });
        game.spawnBonus();
        assertNull(get("activeBonus"));
    }

}
