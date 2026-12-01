package com.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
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
