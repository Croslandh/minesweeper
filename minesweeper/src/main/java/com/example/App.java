package com.example;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Displays the Minesweeper game in a JavaFX window and connects its controls
 * to the game logic.
 */
public class App extends Application {
    private static final double CELL_SIZE = 38.0;
    private static final double CELL_GAP = 3.0;

    private MinesweeperGame game;
    private GridPane boardGrid;
    private StackPane boardHolder;
    private Button[][] cellButtons;
    private double cellSize = CELL_SIZE;
    private Label selectedDifficultyLabel;
    private Label mineCounterLabel;
    private Label statusLabel;
    private ComboBox<String> difficultySelector;
    private RadioButton revealModeButton;
    private RadioButton flagModeButton;

    /**
     * Builds and displays the game window.
     *
     * @param primaryStage the main window supplied by the JavaFX runtime
     */
    @Override
    public void start(Stage primaryStage) {
        game = new MinesweeperGame(Difficulty.BEGINNER);

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #0b1220;");
        root.setTop(createHeader());

        StackPane boardArea = createBoardArea();
        BorderPane.setMargin(boardArea, new Insets(8, 16, 16, 16));
        root.setCenter(boardArea);

        rebuildBoard();
        Scene scene = new Scene(root, 850, 740);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.X) {
                toggleMode();
                event.consume();
            }
        });
        primaryStage.setTitle("Minesweeper");
        primaryStage.setMinWidth(560);
        primaryStage.setMinHeight(500);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Starts the JavaFX application.
     *
     * @param args command-line arguments passed to the JavaFX launcher
     */
    public static void main(String[] args) {
        launch(args);
    }

    private VBox createHeader() {
        Label title = new Label("MINESWEEPER");
        title.setStyle("-fx-text-fill: #f8fafc; -fx-font-size: 26px; "
                + "-fx-font-weight: bold;");

        selectedDifficultyLabel = new Label();
        selectedDifficultyLabel.setStyle("-fx-text-fill: #cbd5e1; -fx-font-size: 14px;");

        mineCounterLabel = new Label();
        mineCounterLabel.setStyle("-fx-text-fill: #fbbf24; -fx-font-size: 16px; "
                + "-fx-font-weight: bold;");

        HBox titleRow = new HBox(16, title, spacer(), mineCounterLabel);
        titleRow.setAlignment(Pos.CENTER_LEFT);

        difficultySelector = new ComboBox<String>(
                FXCollections.observableArrayList("Beginner", "Intermediate", "Expert"));
        difficultySelector.setValue("Beginner");
        difficultySelector.setOnAction(event -> changeDifficulty());

        Label difficultyCaption = new Label("Difficulty");
        difficultyCaption.setStyle("-fx-text-fill: #cbd5e1;");

        ToggleGroup modeGroup = new ToggleGroup();
        revealModeButton = new RadioButton("Reveal Mode");
        flagModeButton = new RadioButton("Flag Mode");
        revealModeButton.setToggleGroup(modeGroup);
        flagModeButton.setToggleGroup(modeGroup);
        revealModeButton.setSelected(true);
        revealModeButton.setStyle("-fx-text-fill: #e2e8f0;");
        flagModeButton.setStyle("-fx-text-fill: #e2e8f0;");
        revealModeButton.setOnAction(event -> selectMode(GameMode.REVEAL));
        flagModeButton.setOnAction(event -> selectMode(GameMode.FLAG));

        Button restartButton = new Button("Restart");
        restartButton.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-background-radius: 6;");
        restartButton.setOnAction(event -> restartGame());

        Label modeHint = new Label("Press X to toggle Reveal/Flag mode");
        modeHint.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 12px;");

        FlowPane controls = new FlowPane(14, 12, difficultyCaption, difficultySelector,
                revealModeButton, flagModeButton, restartButton, modeHint);
        controls.setAlignment(Pos.CENTER_LEFT);

        statusLabel = new Label("Good luck!");
        statusLabel.setStyle("-fx-text-fill: #93c5fd; -fx-font-size: 16px; "
                + "-fx-font-weight: bold;");

        VBox header = new VBox(12, titleRow, controls, selectedDifficultyLabel, statusLabel);
        header.setPadding(new Insets(20, 24, 12, 24));
        header.setStyle("-fx-background-color: #111c30;");
        return header;
    }

    private StackPane createBoardArea() {
        boardGrid = new GridPane();
        boardGrid.setAlignment(Pos.CENTER);
        boardGrid.setHgap(CELL_GAP);
        boardGrid.setVgap(CELL_GAP);

        boardHolder = new StackPane(boardGrid);
        boardHolder.setAlignment(Pos.CENTER);
        boardHolder.setPadding(new Insets(16));
        boardHolder.setStyle("-fx-background-color: #0b1220;");
        boardHolder.widthProperty().addListener((observable, oldWidth, newWidth) -> resizeCells());
        boardHolder.heightProperty().addListener(
                (observable, oldHeight, newHeight) -> resizeCells());
        return boardHolder;
    }

    private void rebuildBoard() {
        GameBoard board = game.getBoard();
        cellButtons = new Button[board.getRows()][board.getColumns()];
        boardGrid.getChildren().clear();

        for (int row = 0; row < board.getRows(); row++) {
            for (int column = 0; column < board.getColumns(); column++) {
                final int cellRow = row;
                final int cellColumn = column;

                Button cellButton = new Button();
                cellButton.setPadding(Insets.EMPTY);
                cellButton.setMinSize(CELL_SIZE, CELL_SIZE);
                cellButton.setPrefSize(CELL_SIZE, CELL_SIZE);
                cellButton.setMaxSize(CELL_SIZE, CELL_SIZE);
                cellButton.setFocusTraversable(false);
                cellButton.setOnAction(
                        event -> handleCellClick(cellRow, cellColumn));

                cellButtons[row][column] = cellButton;
                boardGrid.add(cellButton, column, row);
            }
        }

        resizeCells();
        refreshBoard();
    }

    private void resizeCells() {
        if (cellButtons == null || boardHolder.getWidth() <= 0 || boardHolder.getHeight() <= 0) {
            return;
        }

        GameBoard board = game.getBoard();
        Insets insets = boardHolder.getInsets();
        double availableWidth = boardHolder.getWidth() - insets.getLeft() - insets.getRight();
        double availableHeight = boardHolder.getHeight() - insets.getTop() - insets.getBottom();
        double widthPerCell = (availableWidth - boardGrid.getHgap() * (board.getColumns() - 1))
                / board.getColumns();
        double heightPerCell = (availableHeight - boardGrid.getVgap() * (board.getRows() - 1))
                / board.getRows();
        cellSize = Math.max(1.0, Math.min(widthPerCell, heightPerCell));

        for (Button[] row : cellButtons) {
            for (Button cellButton : row) {
                cellButton.setMinSize(cellSize, cellSize);
                cellButton.setPrefSize(cellSize, cellSize);
                cellButton.setMaxSize(cellSize, cellSize);
            }
        }

        refreshBoard();
    }

    private void handleCellClick(int row, int column) {
        Cell clickedCell = game.getBoard().getCell(row, column);
        game.handleCellClick(row, column);

        if (clickedCell.isMine() && clickedCell.isRevealed()) {
            statusLabel.setText("Game Over");
            statusLabel.setStyle("-fx-text-fill: #f87171; -fx-font-size: 16px; "
                    + "-fx-font-weight: bold;");
        } else if (game.checkWin()) {
            statusLabel.setText("You Win!");
            statusLabel.setStyle("-fx-text-fill: #4ade80; -fx-font-size: 16px; "
                    + "-fx-font-weight: bold;");
        } else {
            statusLabel.setText("Good luck!");
            statusLabel.setStyle("-fx-text-fill: #93c5fd; -fx-font-size: 16px; "
                    + "-fx-font-weight: bold;");
        }

        refreshBoard();
    }

    private void refreshBoard() {
        GameBoard board = game.getBoard();
        int flaggedCells = 0;

        for (int row = 0; row < board.getRows(); row++) {
            for (int column = 0; column < board.getColumns(); column++) {
                Cell cell = board.getCell(row, column);
                Button button = cellButtons[row][column];

                if (cell.isFlagged()) {
                    flaggedCells++;
                    button.setText("\u2691");
                    button.setStyle(cellFontStyle() + "-fx-background-color: #d97706; "
                            + "-fx-text-fill: #fff7ed; -fx-font-weight: bold; "
                            + "-fx-background-radius: 4; "
                            + "-fx-border-radius: 4;");
                } else if (cell.isRevealed() && cell.isMine()) {
                    button.setText("M");
                    button.setStyle(cellFontStyle() + "-fx-background-color: #b91c1c; "
                            + "-fx-text-fill: white; -fx-font-weight: bold; "
                            + "-fx-background-radius: 4; -fx-border-radius: 4;");
                } else if (cell.isRevealed()) {
                    int adjacentMines = cell.getAdjacentMineCount();
                    button.setText(adjacentMines == 0 ? "" : Integer.toString(adjacentMines));
                    button.setStyle(cellFontStyle() + "-fx-background-color: #cbd5e1; "
                            + "-fx-text-fill: " + numberColor(adjacentMines) + "; "
                            + "-fx-font-weight: bold; -fx-background-radius: 4; "
                            + "-fx-border-radius: 4;");
                } else {
                    button.setText("");
                    button.setStyle("-fx-background-color: #1e3a5f; "
                            + "-fx-text-fill: #f8fafc; -fx-border-color: #355779; "
                            + "-fx-background-radius: 4; -fx-border-radius: 4;");
                }

                button.setDisable(game.isGameOver() || cell.isRevealed());
            }
        }

        mineCounterLabel.setText("Mines: " + board.getMineCount()
                + " | Flags: " + flaggedCells);
        selectedDifficultyLabel.setText("Difficulty: " + difficultySelector.getValue());
    }

    private String cellFontStyle() {
        return "-fx-font-size: " + Math.max(7.0, Math.min(18.0, cellSize * 0.55)) + "px; ";
    }

    private void restartGame() {
        game.startNewGame();
        revealModeButton.setSelected(true);
        statusLabel.setText("Good luck!");
        statusLabel.setStyle("-fx-text-fill: #93c5fd; -fx-font-size: 16px; "
                + "-fx-font-weight: bold;");
        rebuildBoard();
    }

    private void changeDifficulty() {
        String selection = difficultySelector.getValue();
        if (selection == null) {
            return;
        }

        game.setDifficulty(difficultyFromName(selection));
        revealModeButton.setSelected(true);
        statusLabel.setText("Good luck!");
        statusLabel.setStyle("-fx-text-fill: #93c5fd; -fx-font-size: 16px; "
                + "-fx-font-weight: bold;");
        rebuildBoard();
    }

    private void selectMode(GameMode mode) {
        if (game.getCurrentMode() != mode) {
            game.toggleMode();
        }
        revealModeButton.setSelected(game.getCurrentMode() == GameMode.REVEAL);
        flagModeButton.setSelected(game.getCurrentMode() == GameMode.FLAG);
    }

    private void toggleMode() {
        GameMode nextMode = game.getCurrentMode() == GameMode.REVEAL
                ? GameMode.FLAG
                : GameMode.REVEAL;
        selectMode(nextMode);
    }

    private Difficulty difficultyFromName(String name) {
        switch (name) {
            case "Intermediate":
                return Difficulty.INTERMEDIATE;
            case "Expert":
                return Difficulty.EXPERT;
            case "Beginner":
            default:
                return Difficulty.BEGINNER;
        }
    }

    private String numberColor(int adjacentMines) {
        switch (adjacentMines) {
            case 1:
                return "#1d4ed8";
            case 2:
                return "#15803d";
            case 3:
                return "#b91c1c";
            case 4:
                return "#6d28d9";
            case 5:
                return "#9a3412";
            case 6:
                return "#0e7490";
            case 7:
                return "#334155";
            default:
                return "#0f172a";
        }
    }

    private Region spacer() {
        Region region = new Region();
        HBox.setHgrow(region, Priority.ALWAYS);
        return region;
    }
}
