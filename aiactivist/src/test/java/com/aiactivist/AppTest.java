package com.aiactivist;

import java.util.List;
import java.util.ArrayList;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;

import org.junit.jupiter.api.*;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

import org.mockito.MockedConstruction;
import static org.mockito.Mockito.*;

class AppTest {

    @BeforeAll
    static void startJavaFX() throws Exception {
        CountDownLatch ready = new CountDownLatch(1);

        try {
            Platform.startup(ready::countDown);
        } catch (IllegalStateException e) {
            Platform.runLater(ready::countDown);
        }

        assertTrue(ready.await(10, TimeUnit.SECONDS));
        Platform.setImplicitExit(false);
    }

    // Run tests on the JavaFX application thread.
    private void onFX(Runnable action) throws Exception {
        FutureTask<Void> task = new FutureTask<>(action, null);
        Platform.runLater(task);
        task.get(10, TimeUnit.SECONDS);
    }

    // Find a button by its text.
    private Button findButton(Node node, String text) {
        if (node instanceof Button button &&
                button.getText().equals(text)) {
            return button;
        }

        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) {
                Button result = findButton(child, text);

                if (result != null) {
                    return result;
                }
            }
        }

        return null;
    }

    @Test
    void testApplicationStartup() throws Exception {
        onFX(() -> {
            Stage stage = new Stage();

            try {
                App app = new App();
                app.start(stage);

                assertEquals("AI Activist", stage.getTitle());
                assertTrue(stage.isShowing());
                assertNotNull(stage.getScene());

                assertNotNull(findButton(
                        stage.getScene().getRoot(),
                        "START GAME"));
            } finally {
                stage.close();
            }
        });
    }

    @Test
    void testStartGame() throws Exception {
        onFX(() -> {
            Stage stage = new Stage();

            try {
                App app = new App();
                app.start(stage);

                Scene startScene = stage.getScene();

                Button startButton = findButton(
                        startScene.getRoot(), "START GAME");

                assertNotNull(startButton);

                startButton.fire();

                Scene gameScene = stage.getScene();

                assertNotSame(startScene, gameScene);
                assertNotNull(gameScene);

                Button pauseButton = findButton(
                        gameScene.getRoot(), "Ⅱ PAUSE");

                assertNotNull(pauseButton);

                // Stop the game timer.
                pauseButton.fire();

                assertEquals("▶ RESUME",
                        pauseButton.getText());
            } finally {
                stage.close();
            }
        });
    }

    @Test
    void testPauseAndResume() throws Exception {
        onFX(() -> {
            Stage stage = new Stage();

            try {
                App app = new App();
                app.start(stage);

                Button startButton = findButton(
                        stage.getScene().getRoot(),
                        "START GAME");

                assertNotNull(startButton);
                startButton.fire();

                Button pauseButton = findButton(
                        stage.getScene().getRoot(),
                        "Ⅱ PAUSE");

                assertNotNull(pauseButton);

                // Pause the game.
                pauseButton.fire();
                assertEquals("▶ RESUME",
                        pauseButton.getText());

                // Resume the game.
                pauseButton.fire();
                assertEquals("Ⅱ PAUSE",
                        pauseButton.getText());

                // Stop the timer before closing.
                pauseButton.fire();
                assertEquals("▶ RESUME",
                        pauseButton.getText());
            } finally {
                stage.close();
            }
        });
    }
    
    @Test
    void testRestartGame() throws Exception {
        onFX(() -> {
            Stage stage = new Stage();

            List<GameView> views = new ArrayList<>();

            try (MockedConstruction<GameController> controllers =
                    mockConstruction(GameController.class,
                            (mock, context) -> {
                                views.add((GameView)
                                        context.arguments().get(0));
                            })) {

                App app = new App();
                app.start(stage);

                Button startButton = findButton(
                        stage.getScene().getRoot(),
                        "START GAME");

                assertNotNull(startButton);
                startButton.fire();

                assertEquals(1, controllers.constructed().size());

                // Restart the game twice.
                for (int i = 0; i < 2; i++) {
                    Scene oldScene = stage.getScene();

                    MainCharacter player =
                            new MainCharacter(new Position(1, 1));

                    views.get(i).showGameResult(
                            GameState.LOST, player, 30);

                    Button restartButton = findButton(
                            oldScene.getRoot(), "PLAY AGAIN");

                    assertNotNull(restartButton);
                    restartButton.fire();

                    assertNotSame(oldScene, stage.getScene());

                    assertEquals(i + 2,
                            controllers.constructed().size());

                    GameController newController =
                            controllers.constructed().get(i + 1);

                    verify(newController).startGame();
                    verify(newController).setupKeyboardInput(
                            stage.getScene());

                    assertNotNull(findButton(
                            stage.getScene().getRoot(),
                            "Ⅱ PAUSE"));
                }

            } finally {
                stage.close();
            }
        });
    }
}