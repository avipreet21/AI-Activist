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
            controller.startGame();
        }));

        stage.setTitle("AI Activist");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}