package com.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MinesweeperGameTest {

    @Test
    void winsWhenEveryNonMineCellIsRevealed() {
        MinesweeperGame game = createGameWithMineAt(1, 1);
        revealSafeCells(game);

        assertTrue(game.checkWin());
        assertTrue(game.isGameOver());
    }

    @Test
    void doesNotWinWhileASafeCellRemainsUnrevealed() {
        MinesweeperGame game = createGameWithMineAt(1, 1);
        game.getBoard().getCell(0, 0).reveal();
        game.getBoard().getCell(0, 1).reveal();

        assertFalse(game.checkWin());
        assertFalse(game.isGameOver());
    }

    @Test
    void correctlyFlaggedMineDoesNotNeedToBeRevealedToWin() {
        MinesweeperGame game = createGameWithMineAt(1, 1);
        revealSafeCells(game);
        Cell mine = game.getBoard().getCell(1, 1);
        mine.toggleFlag();

        assertTrue(game.checkWin());
        assertTrue(mine.isFlagged());
        assertFalse(mine.isRevealed());
    }

    @Test
    void incorrectlyFlaggedSafeCellDoesNotCountAsRevealed() {
        MinesweeperGame game = createGameWithMineAt(1, 1);
        game.getBoard().getCell(0, 0).reveal();
        game.getBoard().getCell(0, 1).reveal();
        Cell flaggedSafeCell = game.getBoard().getCell(1, 0);
        flaggedSafeCell.toggleFlag();

        assertFalse(flaggedSafeCell.isRevealed());
        assertFalse(game.checkWin());
    }

    @Test
    void revealingAMineDoesNotCountAsWinning() {
        MinesweeperGame game = createGameWithMineAt(1, 1);
        game.getBoard().getCell(1, 1).reveal();

        assertFalse(game.checkWin());
    }

    @Test
    void revealedMinePreventsWinEvenWhenEverySafeCellIsRevealed() {
        MinesweeperGame game = createGameWithMineAt(1, 1);
        revealSafeCells(game);
        game.getBoard().getCell(1, 1).reveal();

        assertFalse(game.checkWin());
    }

    @Test
    void defaultAndNullDifficultyUseBeginnerSettings() {
        MinesweeperGame defaultGame = new MinesweeperGame();
        MinesweeperGame nullDifficultyGame = new MinesweeperGame(null);

        assertEquals(Difficulty.BEGINNER, defaultGame.getDifficulty());
        assertEquals(GameMode.REVEAL, defaultGame.getCurrentMode());
        assertFalse(defaultGame.isGameOver());
        assertNotNull(defaultGame.getBoard());
        assertNotNull(defaultGame.getScoreManager());

        assertEquals(Difficulty.BEGINNER, nullDifficultyGame.getDifficulty());
        assertEquals(Difficulty.BEGINNER.getRows(), nullDifficultyGame.getBoard().getRows());
        assertEquals(Difficulty.BEGINNER.getColumns(),
                nullDifficultyGame.getBoard().getColumns());
    }

    @Test
    void toggleModeSwitchesBetweenRevealAndFlag() {
        MinesweeperGame game = new MinesweeperGame();

        game.toggleMode();
        assertEquals(GameMode.FLAG, game.getCurrentMode());

        game.toggleMode();
        assertEquals(GameMode.REVEAL, game.getCurrentMode());
    }

    @Test
    void startNewGameReplacesTheBoardAndRestoresInitialState() {
        MinesweeperGame game = new MinesweeperGame(new Difficulty(5, 5, 2));
        GameBoard oldBoard = game.getBoard();
        oldBoard.placeMines(2, 2);
        game.toggleMode();
        game.endGame();

        game.startNewGame();

        assertNotSame(oldBoard, game.getBoard());
        assertFalse(game.getBoard().hasMinesPlaced());
        assertEquals(GameMode.REVEAL, game.getCurrentMode());
        assertFalse(game.isGameOver());
        assertEquals(new Difficulty(5, 5, 2), game.getDifficulty());
    }

    @Test
    void setDifficultyIgnoresNullAndResetsGameForANewDifficulty() {
        MinesweeperGame game = new MinesweeperGame(new Difficulty(5, 5, 2));
        GameBoard originalBoard = game.getBoard();
        game.toggleMode();
        game.endGame();

        game.setDifficulty(null);

        assertSame(originalBoard, game.getBoard());
        assertEquals(GameMode.FLAG, game.getCurrentMode());
        assertTrue(game.isGameOver());

        Difficulty newDifficulty = new Difficulty(4, 6, 3);
        game.setDifficulty(newDifficulty);

        assertNotSame(originalBoard, game.getBoard());
        assertEquals(newDifficulty, game.getDifficulty());
        assertEquals(4, game.getBoard().getRows());
        assertEquals(6, game.getBoard().getColumns());
        assertEquals(GameMode.REVEAL, game.getCurrentMode());
        assertFalse(game.isGameOver());
    }

    @Test
    void invalidAndPostGameClicksDoNothing() {
        MinesweeperGame game = new MinesweeperGame(new Difficulty(5, 5, 2));

        game.handleCellClick(-1, 0);
        game.handleCellClick(0, 5);

        assertFalse(game.getBoard().hasMinesPlaced());
        assertFalse(game.getBoard().getCell(0, 0).isRevealed());

        game.endGame();
        game.handleCellClick(0, 0);

        assertFalse(game.getBoard().hasMinesPlaced());
        assertFalse(game.getBoard().getCell(0, 0).isRevealed());
    }

    @Test
    void flagModeDoesNotPlaceMinesAndRevealModeRespectsTheFlag() {
        MinesweeperGame game = new MinesweeperGame(new Difficulty(5, 5, 2));
        Cell cell = game.getBoard().getCell(0, 0);
        game.toggleMode();

        game.handleCellClick(0, 0);

        assertTrue(cell.isFlagged());
        assertFalse(game.getBoard().hasMinesPlaced());

        game.toggleMode();
        game.handleCellClick(0, 0);

        assertTrue(game.getBoard().hasMinesPlaced());
        assertTrue(cell.isFlagged());
        assertFalse(cell.isRevealed());
    }

    @Test
    void clickingAMineAfterFirstRevealEndsTheGame() {
        MinesweeperGame game = new MinesweeperGame(new Difficulty(5, 5, 15));

        game.handleCellClick(2, 2);

        assertTrue(game.getBoard().hasMinesPlaced());
        assertFalse(game.isGameOver());
        int[] minePosition = findMinePosition(game.getBoard());
        Cell mine = game.getBoard().getCell(minePosition[0], minePosition[1]);
        assertFalse(mine.isRevealed());

        game.handleCellClick(minePosition[0], minePosition[1]);

        assertTrue(mine.isRevealed());
        assertTrue(game.isGameOver());
    }

    @Test
    void checkingForAWinAgainAfterGameOverDoesNotChangeTheResult() {
        MinesweeperGame game = createGameWithMineAt(1, 1);
        revealSafeCells(game);

        assertTrue(game.checkWin());
        assertTrue(game.checkWin());
        assertTrue(game.isGameOver());
    }

    private int[] findMinePosition(GameBoard board) {
        for (int row = 0; row < board.getRows(); row++) {
            for (int column = 0; column < board.getColumns(); column++) {
                if (board.getCell(row, column).isMine()) {
                    return new int[]{row, column};
                }
            }
        }
        throw new AssertionError("Expected the configured board to contain mines.");
    }

    private MinesweeperGame createGameWithMineAt(int mineRow, int mineColumn) {
        MinesweeperGame game = new MinesweeperGame(new Difficulty(2, 2, 1));
        game.getBoard().getCell(mineRow, mineColumn).setMine(true);
        return game;
    }

    private void revealSafeCells(MinesweeperGame game) {
        for (int row = 0; row < game.getBoard().getRows(); row++) {
            for (int column = 0; column < game.getBoard().getColumns(); column++) {
                Cell cell = game.getBoard().getCell(row, column);
                if (!cell.isMine()) {
                    cell.reveal();
                }
            }
        }
    }
}
