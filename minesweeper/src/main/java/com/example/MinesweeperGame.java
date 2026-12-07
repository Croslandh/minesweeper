package com.example;

/**
 * Coordinates a Minesweeper game, including its board, difficulty, mode, and end state.
 */
public class MinesweeperGame {
    private GameBoard board;
    private Difficulty difficulty;
    private ScoreManager scoreManager;
    private GameMode currentMode;
    private boolean gameOver;

    /**
     * Creates a game using the beginner difficulty.
     */
    public MinesweeperGame() {
        this(Difficulty.BEGINNER);
    }

    /**
     * Creates a game with the supplied difficulty.
     * A {@code null} difficulty is replaced with the beginner difficulty.
     *
     * @param difficulty the difficulty to use, or {@code null} for beginner
     */
    public MinesweeperGame(Difficulty difficulty) {
        this.difficulty = difficulty == null ? Difficulty.BEGINNER : difficulty;
        this.scoreManager = new ScoreManager();
        this.currentMode = GameMode.REVEAL;
        this.gameOver = false;
        this.board = new GameBoard(this.difficulty);
    }

    /**
     * Starts a new game using the current difficulty, resets the board, selects
     * reveal mode, and clears the game-over state.
     */
    public void startNewGame() {
        board = new GameBoard(difficulty);
        currentMode = GameMode.REVEAL;
        gameOver = false;
    }

    /**
     * Switches between reveal mode and flag mode.
     */
    public void toggleMode() {
        if (currentMode == GameMode.REVEAL) {
            currentMode = GameMode.FLAG;
        } else {
            currentMode = GameMode.REVEAL;
        }
    }

    /**
     * Handles a cell click using the current mode. Flag mode toggles the cell's
     * flag. Reveal mode places mines on the first valid click, then reveals the
     * cell and checks whether the game has ended. Clicks are ignored when the
     * game is over or the position is outside the board.
     *
     * @param row the zero-based row of the clicked cell
     * @param col the zero-based column of the clicked cell
     * @throws IllegalArgumentException if the first reveal cannot leave enough
     *         positions outside the protected area for all configured mines
     */
    public void handleCellClick(int row, int col) {
        if (gameOver || board == null) {
            return;
        }

        Cell cell = board.getCell(row, col);
        if (cell == null) {
            return;
        }

        if (currentMode == GameMode.FLAG) {
            cell.toggleFlag();
            return;
        }

        if (!board.hasMinesPlaced()) {
            board.placeMines(row, col);
        }

        board.revealCell(row, col);

        if (cell.isMine() && cell.isRevealed()) {
            endGame();
            return;
        }

        checkWin();
    }

    /**
     * Checks whether the player has won. The player wins when every non-mine cell
     * is revealed and no mine is revealed. A win marks the game as over.
     *
     * @return {@code true} if the player has won; {@code false} if a safe cell
     *         remains unrevealed, a mine is revealed, or no board is available
     */
    public boolean checkWin() {
        if (board == null) {
            return false;
        }

        for (int row = 0; row < board.getRows(); row++) {
            for (int column = 0; column < board.getColumns(); column++) {
                Cell cell = board.getCell(row, column);
                if (cell.isMine() && cell.isRevealed()) {
                    return false;
                }
                if (!cell.isMine() && !cell.isRevealed()) {
                    return false;
                }
            }
        }

        if (!gameOver) {
            endGame();
        }
        return true;
    }

    /**
     * Marks the game as over.
     */
    public void endGame() {
        gameOver = true;
    }

    /**
     * Returns the game's board.
     *
     * @return the current game board
     */
    public GameBoard getBoard() {
        return board;
    }

    /**
     * Returns the game's difficulty.
     *
     * @return the current difficulty
     */
    public Difficulty getDifficulty() {
        return difficulty;
    }

    /**
     * Returns the score manager used by the game.
     *
     * @return the score manager
     */
    public ScoreManager getScoreManager() {
        return scoreManager;
    }

    /**
     * Returns the mode used for the next cell click.
     *
     * @return the current game mode
     */
    public GameMode getCurrentMode() {
        return currentMode;
    }

    /**
     * Reports whether the game is over.
     *
     * @return {@code true} if the game is over
     */
    public boolean isGameOver() {
        return gameOver;
    }

    /**
     * Changes the difficulty and starts a fresh game in reveal mode. If the
     * supplied difficulty is {@code null}, the current game is left unchanged.
     *
     * @param difficulty the new difficulty
     */
    public void setDifficulty(Difficulty difficulty) {
        if (difficulty != null) {
            this.difficulty = difficulty;
            startNewGame();
        }
    }
}
