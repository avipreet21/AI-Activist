package com.aiactivist;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import static org.junit.jupiter.api.Assertions.*;

import javafx.application.Platform;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.BorderPane;

public class GameViewTest {

    @BeforeAll
    public static void setUp() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException e) {
        }
    }

    /*
    Parameters: Game state, statistics, board
    Characteristics:
        -> Game state: Start, Running, Paused, Won, Lost
        -> Statistics: Initial values  updated values
        -> Board: Walls, rewards, enemies, and player
    Constraints: N/A
    */

    @Test
    public void testCanvas() {
        GameView view = new GameView();

        assertNotNull(view.getCanvas());
        assertEquals(Board.COLS * 32, view.getCanvas().getWidth());
        assertEquals(Board.ROWS * 32, view.getCanvas().getHeight());
    }

    @Test
    public void testStartScreen() {
        GameView view = new GameView();

        StackPane screen = view.showStartScreen(() -> {});

        assertNotNull(screen);
        assertFalse(screen.getChildren().isEmpty());
    }

    @Test
    public void testGameLayout() {
        GameView view = new GameView();

        BorderPane root = view.showGameStat();

        assertNotNull(root);
        assertNotNull(root.getTop());
        assertNotNull(root.getCenter());
        assertNotNull(root.getBottom());
    }

    @Test
    public void testRenderBoard() {
        GameView view = new GameView();
        Board board = new Board();
        MainCharacter player = new MainCharacter(board.getStartPosition());

        assertDoesNotThrow(() -> view.render(board, player));
    }

    @Test
    public void testGameLayoutTwice() {
        GameView view = new GameView();

        BorderPane first = view.showGameStat();
        BorderPane second = view.showGameStat();

        assertSame(first, second);
    }

    @Test
    public void testStatsBeforeGameScreen() {
        GameView view = new GameView();

        assertDoesNotThrow(() -> view.updateGameStat(10, 30, 1, 10));
    }

    @Test
    public void testPauseBeforeGameScreen() {
        GameView view = new GameView();

        assertDoesNotThrow(() -> view.updatePauseDisplay(true));
    }

    @Test
    public void testResultBeforeGameScreen() {
        GameView view = new GameView();
        MainCharacter player = new MainCharacter(new Position(1, 1));

        assertDoesNotThrow(() -> view.showGameResult(GameState.WON, player, 60));
    }
}