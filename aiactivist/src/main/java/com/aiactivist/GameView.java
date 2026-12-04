package com.aiactivist;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.transform.Scale;
import javafx.scene.layout.GridPane;
import javafx.scene.control.Button;
import javafx.scene.control.Labeled;

/**
 * 
 * Represents the visual display of the maze
 */
public class GameView {

    // Default pixel size
    private static final int TILE_SIZE = 32;
    private Canvas canvas;
    private GraphicsContext gc;

    // Main UI layout
    private BorderPane root;
    // Game statistics
    private Label scoreLabel;
    private Label timerLabel;
    private Label petitionsLabel;

    // Petition collection progress
    private ProgressBar petitionsProgress;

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

    private Label petitionCountLabel;

    private Button pauseButton;
    private Runnable pauseHandler;
    private Runnable restartHandler;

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
        renderEnemies(board);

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


    /**
    * Creates the game start screen.
    */
    public StackPane showStartScreen(Runnable onStart) {
        StackPane startScreen = new StackPane();
        startScreen.setStyle("-fx-background-color: #08263a;");

        // ===== Title =====
        Label title = new Label("AI ACTIVIST");
        title.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 52px;" +
            "-fx-font-weight: bold;"
        );

        Label subtitle = new Label(
            "FIGHT FOR PRIVACY. BUILD PUBLIC SUPPORT."
        );
        subtitle.setStyle(
            "-fx-text-fill: #66d9ff;" +
            "-fx-font-size: 17px;"
        );

        VBox header = new VBox(8, title, subtitle);
        header.setAlignment(Pos.CENTER);

        // ===== Characters =====
        Label characterTitle = new Label(
            "THE ACTIVIST VS. THE AI EXECUTIVES"
        );
        characterTitle.setStyle(
            "-fx-text-fill: #1ed6ff;" +
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;"
        );

        HBox characters = new HBox(24,
            createStartCharacter("SUNDAR", "/images/sundar.png", 90, "#ffd54f", false),
            createStartCharacter("ELON", "/images/elon.png", 105, "#7dc7ff", false),
            createStartCharacter("YOU", "/images/player.png", 160, "#66ffcc", true),
            createStartCharacter("SAM", "/images/sam.png", 105, "#d291ff", false),
            createStartCharacter("DARIO", "/images/dario.png", 90, "#ffb38a", false)
        );

        characters.setAlignment(Pos.BOTTOM_CENTER);

        VBox characterPanel = new VBox(25, characterTitle, characters);
        characterPanel.setAlignment(Pos.CENTER);
        characterPanel.setPadding(new Insets(25));
        characterPanel.setStyle(
            "-fx-border-color: #1ed6ff;" +
            "-fx-border-width: 2;"
        );

        // ===== Mission =====
        Label missionTitle = createSectionTitle("MISSION");

        Label missionText = new Label(
            "Collect petitions to build public support.\n\n" +
            "Avoid enemies and AI chips.\n\n" +
            "Reach the exit after collecting all petitions!"
        );

        missionText.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 16px;"
        );
        missionText.setWrapText(true);

        VBox missionBox = new VBox(20, missionTitle, missionText);
        missionBox.setPrefWidth(420);
        missionBox.setPadding(new Insets(24));
        missionBox.setStyle(
            "-fx-border-color: #1ed6ff;" +
            "-fx-border-width: 2;"
        );

        // ===== Controls =====
        Label controlsTitle = createSectionTitle("CONTROLS");

        HBox keys = new HBox(60,
            createKeyGrid(false),
            createKeyGrid(true)
        );
        keys.setAlignment(Pos.CENTER);

        Label controlsText = new Label(
            "MOVE WITH ARROW KEYS OR WASD"
        );
        controlsText.setStyle(
            "-fx-text-fill: #9bb8cc;" +
            "-fx-font-size: 13px;"
        );

        VBox controlsBox = new VBox(
            20, controlsTitle, keys, controlsText
        );
        controlsBox.setAlignment(Pos.CENTER);
        controlsBox.setPrefWidth(420);
        controlsBox.setPadding(new Insets(24));
        controlsBox.setStyle(
            "-fx-border-color: #1ed6ff;" +
            "-fx-border-width: 2;"
        );

        // Mission and Controls side by side
        HBox information = new HBox(20, missionBox, controlsBox);
        information.setAlignment(Pos.CENTER);

        // ===== Start Button =====
        Button startButton = new Button("START GAME");
        startButton.setPrefSize(260, 55);

        startButton.setStyle(
            "-fx-background-color: #1ed6ff;" +
            "-fx-text-fill: #08263a;" +
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;" +
            "-fx-cursor: hand;"
        );

        startButton.setOnAction(event -> {
            if (onStart != null) {
                onStart.run();
            }
        });

        // ===== Main Layout =====
        VBox layout = new VBox(
            35,
            header,
            characterPanel,
            information,
            startButton
        );

        layout.setAlignment(Pos.CENTER);
        layout.setPadding(new Insets(35));

        startScreen.getChildren().add(layout);

        return startScreen;
    }


    /**
    * Creates and returns the main game UI layout.
    */
    public BorderPane showGameStat() {
        if (root != null) {
            return root;
        }

        root = new BorderPane();
        root.setStyle("-fx-background-color: #08263a;");

        // ===== Top Header =====
        Label mainTitle = new Label("AI ACTIVIST");
        mainTitle.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 34px;" +
            "-fx-font-weight: bold;"
        );

        Label subtitle = new Label("FIGHT FOR PRIVACY. BUILD PUBLIC SUPPORT.");
        subtitle.setStyle(
            "-fx-text-fill: #66d9ff;" +
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;"
        );

        VBox titleBox = new VBox(4, mainTitle, subtitle);
        titleBox.setAlignment(Pos.CENTER_LEFT);

        scoreLabel = new Label("000");
        timerLabel = new Label("00:00");
        petitionsLabel = new Label("00 / 10");

        pauseButton = new Button("Ⅱ PAUSE");

        pauseButton.setOnAction(event -> {
            if (pauseHandler != null) {
                pauseHandler.run();
            }
        });

        VBox scoreBox = createStatBox("PUBLIC SUPPORT", scoreLabel);
        VBox timeBox = createStatBox("TIME", timerLabel);
        VBox petitionBox = createStatBox("PETITIONS", petitionsLabel);
        VBox gameBox = createStatBox("GAME", pauseButton);

        pauseButton.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #fff2a8;" +
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 0;" +
            "-fx-cursor: hand;"
        );

pauseButton.setFocusTraversable(false);

        HBox statBoxes = new HBox(10, scoreBox, timeBox, petitionBox, gameBox);
        statBoxes.setAlignment(Pos.CENTER_RIGHT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox topHeader = new HBox(20, titleBox, spacer, statBoxes);
        topHeader.setAlignment(Pos.CENTER_LEFT);
        topHeader.setPadding(new Insets(18, 24, 18, 24));
        topHeader.setStyle(
            "-fx-border-color: transparent transparent #1ed6ff transparent;" +
            "-fx-border-width: 0 0 2 0;"
        );

        root.setTop(topHeader);

        // ===== Center Maze =====
        double mazeScale = 1.38;

        // Scale the existing Canvas without modifying render()
        Group scaledMaze = new Group(canvas);
        scaledMaze.getTransforms().add(
            new Scale(mazeScale, mazeScale, 0, 0)
        );

        // Reserve the correct layout size for the scaled maze
        double mazeWidth = canvas.getWidth() * mazeScale;
        double mazeHeight = canvas.getHeight() * mazeScale;

        Pane mazePane = new Pane(scaledMaze);
        mazePane.setPrefSize(mazeWidth, mazeHeight);
        mazePane.setMinSize(mazeWidth, mazeHeight);
        mazePane.setMaxSize(mazeWidth, mazeHeight);

        // Maze border
        StackPane mazeContainer = new StackPane(mazePane);
        mazeContainer.setAlignment(Pos.TOP_LEFT);
        mazeContainer.setPadding(new Insets(8));
        mazeContainer.setStyle(
            "-fx-border-color: #1ed6ff;" +
            "-fx-border-width: 2;"
        );


        // ===== Right Panel =====
        VBox rightPanel = createRightPanel();

        // ===== Main Content Row =====
        HBox middleRow = new HBox(20, mazeContainer, rightPanel);

        middleRow.setAlignment(Pos.TOP_LEFT);
        middleRow.setFillHeight(false);
        middleRow.setPadding(new Insets(20, 24, 10, 24));

        root.setCenter(middleRow);

        // ===== Bottom Characters Panel =====
        VBox bottomPanel = createCharactersPanel();
        BorderPane.setMargin(bottomPanel, new Insets(14, 24, 24, 24));

        root.setBottom(bottomPanel);

        return root;
    }

    private VBox createStatBox(String title, Labeled valueLabel) {
        Label titleLabel = new Label(title);
        titleLabel.setStyle(
            "-fx-text-fill: #9deaff;" +
            "-fx-font-size: 11px;" +
            "-fx-font-weight: bold;"
        );

        valueLabel.setStyle(
            "-fx-text-fill: #fff2a8;" +
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;"
        );

        VBox box = new VBox(6, titleLabel, valueLabel);
        box.setPadding(new Insets(10, 12, 10, 12));
        box.setMinWidth(120);
        box.setStyle(
            "-fx-border-color: #1ed6ff;" +
            "-fx-border-width: 2;" +
            "-fx-background-color: transparent;"
        );

        return box;
    }

    private VBox createRightPanel() {
        Label missionTitle = createSectionTitle("MISSION BRIEFING");
        Label missionText = new Label(
            "Collect every signed petition (+10)\n" +
            "to build public support.\n\n" +
            "Avoid executives and AI chips (-20).\n\n" +
            "Reach the exit after collecting all petitions."
        );
        missionText.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;"
        );
        missionText.setWrapText(true);
        missionText.setPrefWidth(335);
        missionText.setMinHeight(Region.USE_PREF_SIZE);

        Label petitionTitle = createSectionTitle("PETITIONS");
        petitionCountLabel = new Label("0 OF 10 COLLECTED");
        petitionCountLabel.setStyle(
            "-fx-text-fill: #ffe66d;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;"
        );

        petitionsProgress = new ProgressBar(0);
        petitionsProgress.setPrefWidth(320);
        petitionsProgress.setPrefHeight(14);
        petitionsProgress.setMinHeight(14);
        petitionsProgress.setStyle("-fx-accent: #8fd3ff;");

        Label controlTitle = new Label("MOVE WITH ARROW OR WASD KEYS");
        controlTitle.setStyle(
            "-fx-text-fill: #1ed6ff;" +
            "-fx-font-size: 16px;" +
            "-fx-font-weight: bold;"
        );

        HBox controls = new HBox(
            45,
            createKeyGrid(false),
            createKeyGrid(true)
        );

        controls.setAlignment(Pos.CENTER);

        Label tickInfo = new Label("ONE CELL EACH GAME TICK");
        tickInfo.setStyle(
            "-fx-text-fill: #9bb8cc;" +
            "-fx-font-size: 11px;"
        );

        VBox controlsSection = new VBox(
            12, controlTitle, controls, tickInfo
        );

        controlsSection.setAlignment(Pos.CENTER);

        VBox missionBox = new VBox(
            12,
            missionTitle,
            missionText,
            petitionTitle,
            petitionCountLabel,
            petitionsProgress,
            controlsSection
        );
        missionBox.setPadding(new Insets(18));
        missionBox.setMinHeight(Region.USE_PREF_SIZE);
        missionBox.setStyle(
            "-fx-border-color: #1ed6ff;" +
            "-fx-border-width: 2;"
        );

        Label rewardTitle = createSectionTitle("REWARDS/PUNISHMENT");

        HBox reward1 = createRewardRow(
            "PETITION", "+10", "#66ffcc", "/images/petition.png"
        );

        HBox reward2 = createRewardRow(
            "BONUS PETITION", "+20", "#ffd166", "/images/bonuspetition.png"
        );

        HBox reward3 = createRewardRow(
        "AI CHIP", "-20", "#ff4d6d", "/images/chip.png"
        );

        VBox rewardBox = new VBox(10, rewardTitle, reward1, reward2, reward3);
        rewardBox.setPadding(new Insets(18));
        rewardBox.setStyle(
            "-fx-border-color: #1ed6ff;" +
            "-fx-border-width: 2;"
        );

        VBox rightPanel = new VBox(12, missionBox, rewardBox);
        rightPanel.setPrefWidth(360);
        rightPanel.setMinWidth(360);

        return rightPanel;
    }

    private Label createSectionTitle(String text) {
        Label label = new Label(text);
        label.setStyle(
            "-fx-text-fill: #1ed6ff;" +
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;"
        );
        return label;
    }

    private HBox createRewardRow(
        String name,
        String value,
        String borderColor,
        String imagePath) {

        Label nameLabel = new Label(name);
        nameLabel.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 15px;" +
            "-fx-font-weight: bold;"
        );

        Label valueLabel = new Label(value);
        valueLabel.setStyle(
            "-fx-text-fill: " + borderColor + ";" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;"
        );

        VBox textBox = new VBox(4, nameLabel, valueLabel);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        ImageView iconView = createIcon(imagePath, 28);

        HBox row = new HBox(10, textBox, spacer, iconView);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10));
        row.setStyle(
            "-fx-border-color: " + borderColor + ";" +
            "-fx-border-width: 1.5;" +
            "-fx-background-color: transparent;"
        );

        return row;
    }

    private VBox createCharactersPanel() {
        Label title = createSectionTitle("CHARACTERS");

        HBox cardRow = new HBox(12,
            createCharacterCard(
                "ACTIVIST", "YOU • Player", "#66ffcc", "/images/player.png"
            ),
            createCharacterCard(
                "SUNDAR PICHAI", "ENEMY • Google", "#ffd54f", "/images/sundar.png"
            ),
            createCharacterCard(
                "ELON MUSK", "ENEMY • xAI", "#7dc7ff", "/images/elon.png"
            ),
            createCharacterCard(
                "SAM ALTMAN", "ENEMY • OpenAI", "#d291ff", "/images/sam.png"
            ),
            createCharacterCard(
                "DARIO AMODEI", "ENEMY • Anthropic", "#ffb38a", "/images/dario.png"
            )
        );

        VBox panel = new VBox(12, title, cardRow);
        panel.setPadding(new Insets(16));
        panel.setStyle(
            "-fx-border-color: #1ed6ff;" +
            "-fx-border-width: 2;"
        );

        return panel;
    }

    private HBox createCharacterCard(String name, String role, String borderColor, String imagePath) {

        ImageView iconView = createIcon(imagePath, 44);

        Label nameLabel = new Label(name);
        nameLabel.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;"
        );

        Label roleLabel = new Label(role);
        roleLabel.setStyle(
            "-fx-text-fill: " + borderColor + ";" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;"
        );

        VBox textBox = new VBox(8, nameLabel, roleLabel);
        textBox.setAlignment(Pos.CENTER_LEFT);

        HBox card = new HBox(12, iconView, textBox);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(14));
        card.setPrefWidth(250);
        card.setStyle(
            "-fx-border-color: " + borderColor + ";" +
            "-fx-border-width: 1.5;" +
            "-fx-background-color: transparent;"
        );

        return card;
    }


    /**
    * Creates a character display for the start screen.
    */
    private VBox createStartCharacter(String name, String imagePath, double imageSize, String borderColor, boolean isPlayer) {

        ImageView image = createIcon(imagePath, imageSize);
        image.setSmooth(false);

        // Character image frame
        StackPane imageFrame = new StackPane(image);
        imageFrame.setPadding(new Insets(isPlayer ? 16 : 10));
        imageFrame.setStyle(
            "-fx-border-color: " + borderColor + ";" +
            "-fx-border-width: " + (isPlayer ? 3 : 2) + ";" +
            "-fx-background-color: #12354a;"
        );

        // Character name
        Label nameLabel = new Label(name);
        nameLabel.setStyle(
            "-fx-text-fill: " + borderColor + ";" +
            "-fx-font-size: " + (isPlayer ? 20 : 15) + "px;" +
            "-fx-font-weight: bold;"
        );

        VBox character = new VBox(12, imageFrame, nameLabel);
        character.setAlignment(Pos.BOTTOM_CENTER);
        character.setMinWidth(isPlayer ? 200 : 160);

        return character;
    }


    /**
    * Updates the game statistics displayed in the UI.
    */
    public void updateGameStat(int score, int elapsedSeconds, int collected, int required) {

        if (root == null) {
            return;
        }

        // Update score
        scoreLabel.setText(
            String.format("%03d", score)
        );

        // Update timer
        int minutes = elapsedSeconds / 60;
        int seconds = elapsedSeconds % 60;

        timerLabel.setText(
            String.format("%02d:%02d", minutes, seconds)
        );

        // Update top-right petition count
        petitionsLabel.setText(
            String.format("%02d / %d", collected, required)
        );

        // Update right-side petition count
        petitionCountLabel.setText(
            collected + " OF " + required + " COLLECTED"
        );

        // Update progress bar
        double progress = required > 0
            ? (double) collected / required
            : 0;

        petitionsProgress.setProgress(
            Math.max(0, Math.min(1, progress))
        );
    }

    /**
    * Sets the action to perform when the pause button is clicked.
    */
    public void setOnPause(Runnable handler) {
        this.pauseHandler = handler;
    }

    /**
    * Sets the action to perform when the restart button is clicked.
    */
    public void setOnRestart(Runnable handler) {
        this.restartHandler = handler;
    }

    /**
    * Updates the pause button based on the game state.
    */
    public void updatePauseDisplay(boolean paused) {
        if (pauseButton != null) {
            pauseButton.setText(
                paused ? "▶ RESUME" : "Ⅱ PAUSE"
            );
        }
    
    }


    private ImageView createIcon(String resourcePath, double size) {
        Image image = new Image(getClass().getResourceAsStream(resourcePath));
        ImageView imageView = new ImageView(image);

        imageView.setFitWidth(size);
        imageView.setFitHeight(size);
        imageView.setPreserveRatio(true);

        return imageView;
    }


    public void showGameResult(GameState state, MainCharacter mainCharacter, int elapsedSeconds) {

        if (root == null) {
            return;
        }

        // Only display the result when the game ends
        if (state != GameState.WON && state != GameState.LOST) {
            return;
        }

        // Result title
        String resultText = state == GameState.WON
            ? "YOU WIN!"
            : "GAME OVER";

        Label resultTitle = new Label(resultText);

        resultTitle.setStyle(
            "-fx-font-size: 36px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: cyan;"
        );

        // Final score
        Label finalScore = new Label(
            "Final Score: " + mainCharacter.getScore()
        );

        // Final time
        int minutes = elapsedSeconds / 60;
        int seconds = elapsedSeconds % 60;

        Label finalTime = new Label(
            String.format("Time: %02d:%02d", minutes, seconds)
        );

        finalScore.setStyle("-fx-text-fill: white;");
        finalTime.setStyle("-fx-text-fill: white;");

        // Restart button
        Button restartButton = new Button("PLAY AGAIN");

        restartButton.setPrefSize(220, 50);

        restartButton.setStyle(
            "-fx-background-color: #1ed6ff;" +
            "-fx-text-fill: #08263a;" +
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;" +
            "-fx-cursor: hand;"
        );

        restartButton.setOnAction(event -> {
            if (restartHandler != null) {
                restartHandler.run();
            }
        });

        // Result screen layout
        VBox resultPanel = new VBox(
            20, resultTitle, finalScore, finalTime, restartButton
        );

        resultPanel.setAlignment(Pos.CENTER);

        // Replace the maze with the result screen
        root.setCenter(resultPanel);
            
    }
    
    private Label createKeyLabel(String text) {
        Label label = new Label(text);
        label.setStyle(
            "-fx-text-fill: white;" +
            "-fx-font-size: 20px;" +
            "-fx-font-weight: bold;"
        );
        label.setMinWidth(25);
        label.setAlignment(Pos.CENTER);
        return label;
    }

    private GridPane createKeyGrid(boolean wasd) {
        GridPane grid = new GridPane();

        grid.setHgap(12);
        grid.setVgap(8);
        grid.setAlignment(Pos.CENTER);

        if (wasd) {
            grid.add(createKeyLabel("W"), 1, 0);
            grid.add(createKeyLabel("A"), 0, 1);
            grid.add(createKeyLabel("S"), 1, 1);
            grid.add(createKeyLabel("D"), 2, 1);
        } else {
            grid.add(createKeyLabel("↑"), 1, 0);
            grid.add(createKeyLabel("←"), 0, 1);
            grid.add(createKeyLabel("↓"), 1, 1);
            grid.add(createKeyLabel("→"), 2, 1);
        }

        return grid;
    }

    public void renderEnemies(Board board) {
        for (MovingEnemy enemy : board.getEnemies()) {
            Position position = enemy.getPosition();
            int x = position.getCol() * TILE_SIZE;
            int y = position.getRow() * TILE_SIZE;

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
    }
}