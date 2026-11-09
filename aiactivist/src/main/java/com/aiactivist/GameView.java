package com.aiactivist;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class GameView {
    // Default pixel 
    private static final int TILE_SIZE = 32;
    private Canvas canvas;
    private GraphicsContext gc;

    public GameView() {
        int height = Board.ROWS * TILE_SIZE;
        int width = Board.COLS * TILE_SIZE;
        canvas = new Canvas(width, height);
        gc = canvas.getGraphicsContext2D();
    }


    public void render(Board board, MainCharacter mainCharacter, 
        int elapsedSeconds) {

    }

    public void showGameResult(GameState state, MainCharacter mainCharacter, 
        int elapsedSeconds) {

    }
}