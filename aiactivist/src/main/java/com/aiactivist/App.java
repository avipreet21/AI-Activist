package com.aiactivist;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    
    @Override
    public void start(Stage stage) {
        GameView view = new GameView();
        GameController controller = new GameController(view);

        Scene scene = new Scene(view.showStartScreen(() -> {
            Scene gameScene = new Scene(view.showGameStat(), 1600, 950);

            stage.setScene(gameScene);
            stage.setMaximized(true);

            controller.setupKeyboardInput(stage.getScene());
            view.setOnPause(controller::togglePause);
            view.setOnRestart(() -> restartGame(stage));
            controller.startGame();
        }));

        stage.setTitle("AI Activist");
        stage.setScene(scene);
        stage.show();
    }

    /**
    * Restarts the game with a new view and controller.
    */
    private void restartGame(Stage stage) {

        // Create a new game view and controller
        GameView view = new GameView();
        GameController controller = new GameController(view);

        // Create a new game scene
        Scene gameScene = new Scene(view.showGameStat(), 1600, 950);

        stage.setScene(gameScene);
        stage.setMaximized(true);

        // Set up keyboard and button controls
        controller.setupKeyboardInput(gameScene);
        view.setOnPause(controller::togglePause);
        view.setOnRestart(() -> restartGame(stage));

        // Start the new game
        controller.startGame();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}