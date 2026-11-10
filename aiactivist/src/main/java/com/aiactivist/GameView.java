package com.aiactivist;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

/**
 * 
 * Represents the visual display of the maze
 */
public class GameView {

    // Default pixel size
    private static final int TILE_SIZE = 32;
    private Canvas canvas;
    private GraphicsContext gc;

    private Image wallImage;
    private Image floorImage;
    private Image playerImage;
    
    private Image sundarImage;
    private Image elonImage;
    private Image samImage;
    private Image darioImage;

    private Image petitionImage;
    private Image bonusPetitionImage;
    private Image chipImage;
    private Image exitImage;

    public GameView() {
        int height = Board.ROWS * TILE_SIZE;
        int width = Board.COLS * TILE_SIZE;
        canvas = new Canvas(width, height);
        gc = canvas.getGraphicsContext2D();

        wallImage = new Image(getClass().getResourceAsStream("/images/wall.png"));
        floorImage = new Image(getClass().getResourceAsStream("/images/floor.png"));
        playerImage = new Image(getClass().getResourceAsStream("/images/player.png"));

        sundarImage = new Image(getClass().getResourceAsStream("/images/sundar.png"));
        elonImage = new Image(getClass().getResourceAsStream("/images/elon.png"));
        samImage = new Image(getClass().getResourceAsStream("/images/sam.png"));  
        darioImage = new Image(getClass().getResourceAsStream("/images/dario.png"));

        petitionImage = new Image(getClass().getResourceAsStream("/images/petition.png"));
        bonusPetitionImage = new Image(getClass().getResourceAsStream("/images/bonuspetition.png"));
        chipImage = new Image(getClass().getResourceAsStream("/images/chip.png"));  
        exitImage = new Image(getClass().getResourceAsStream("/images/exit.png"));
    }

    /**
     * displays the board by displaying all components of the maze onto this
     * canvas
     * 
     * @param board contains all the necessary information to display this maze
     * @param mainCharacter the player character
     */
    public void render(Board board, MainCharacter mainCharacter) {
        // Creates the maze
        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                Cell cell = board.getCell(new Position(row, col));

                // Each cell is 32 by 32, we need to calculate where to draw
                int x = col * TILE_SIZE;
                int y = row * TILE_SIZE;

                if (cell.isWall()) {
                    gc.drawImage(wallImage, x, y, TILE_SIZE, TILE_SIZE);
                } else {
                    gc.drawImage(floorImage, x, y, TILE_SIZE, TILE_SIZE);
                }
            }
        }

        // Add rewards and punishments.
        for (int row = 0; row < board.getRows(); row++) {
            for (int col = 0; col < board.getCols(); col++) {
                Cell cell = board.getCell(new Position(row, col));
                int x = col * TILE_SIZE;
                int y = row * TILE_SIZE;

                if (cell.getPunishment() != null) {
                    gc.drawImage(chipImage, x, y, TILE_SIZE, TILE_SIZE);
                } else if (cell.getReward() instanceof RegularReward) {
                    gc.drawImage(petitionImage, x, y, TILE_SIZE, TILE_SIZE);
                } else if (cell.getReward() instanceof BonusReward) {
                    gc.drawImage(bonusPetitionImage, x, y, TILE_SIZE, TILE_SIZE);
                }
            }
        }

        // Draw Exit
        Position exitPosition = board.getExitPosition();
        int x = exitPosition.getCol() * TILE_SIZE;
        int y = exitPosition.getRow() * TILE_SIZE;
        gc.drawImage(exitImage, x, y, TILE_SIZE, TILE_SIZE);

        // Draw Enemy
        for (MovingEnemy enemy : board.getEnemies()) {
            Position position = enemy.getPosition();
            x = position.getCol() * TILE_SIZE;
            y = position.getRow() * TILE_SIZE;

            // Different types of enemies
            if (enemy.getName().equals("Sundar Pichai")) {
                gc.drawImage(sundarImage, x, y, TILE_SIZE, TILE_SIZE);
            } else if (enemy.getName().equals("Elon Musk")) {
                gc.drawImage(elonImage, x, y, TILE_SIZE, TILE_SIZE);
            } else if (enemy.getName().equals("Sam Altman")) {
                gc.drawImage(samImage, x, y, TILE_SIZE, TILE_SIZE);
            } else {
                gc.drawImage(darioImage, x, y, TILE_SIZE, TILE_SIZE);
            }
        }

        // Draw player
        Position playerPos = mainCharacter.getPosition();
        x = playerPos.getCol() * TILE_SIZE;
        y = playerPos.getRow() * TILE_SIZE;
        gc.drawImage(playerImage, x, y, TILE_SIZE, TILE_SIZE);
    }

    /**
     * returns the current canvas
     * 
     * @return the current canvas
     */
    public Canvas getCanvas() {
        return canvas;
    }

    public void showGameResult(GameState state, MainCharacter mainCharacter, 
        int elapsedSeconds) {
            
    }
}