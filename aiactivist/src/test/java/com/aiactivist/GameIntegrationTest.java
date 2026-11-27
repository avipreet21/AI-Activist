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
}