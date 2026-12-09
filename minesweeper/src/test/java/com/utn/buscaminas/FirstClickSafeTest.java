package com.utn.buscaminas;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FirstClickSafeTest {

    @Test
    void firstClickNeverDetonatesAMineEvenWhenTargetingAMinedCell() {
        Game game = new Game("Tester", Difficulty.EASY, 42L);
        Board board = game.getBoard();

        // Find a cell that currently has a mine
        int minedRow = -1;
        int minedCol = -1;
        for (int r = 0; r < board.getSize() && minedRow == -1; r++) {
            for (int c = 0; c < board.getSize(); c++) {
                if (board.getCell(r, c).isMined()) {
                    minedRow = r;
                    minedCol = c;
                    break;
                }
            }
        }
        assertTrue(minedRow != -1, "Board should have at least one mine");

        boolean revealed = game.revealCell(minedRow, minedCol);
        assertTrue(revealed);
        assertFalse(game.isGameOver(), "First click must not end the game");
        assertFalse(board.getCell(minedRow, minedCol).isMined(), "First clicked cell must not be mined");

        // Total mine count must be preserved
        int totalMines = 0;
        for (int r = 0; r < board.getSize(); r++) {
            for (int c = 0; c < board.getSize(); c++) {
                if (board.getCell(r, c).isMined()) {
                    totalMines++;
                }
            }
        }
        assertEquals(board.getMinesCount(), totalMines);
    }

    @Test
    void relocateMineIsNoOpForOutOfBoundsOrUnminedCell() {
        Board board = new Board(Difficulty.EASY, 42L);
        board.relocateMine(-1, 0);
        board.relocateMine(0, -1);
        board.relocateMine(board.getSize(), 0);
        board.relocateMine(0, board.getSize());

        for (int r = 0; r < board.getSize(); r++) {
            for (int c = 0; c < board.getSize(); c++) {
                if (!board.getCell(r, c).isMined()) {
                    board.relocateMine(r, c);
                    assertFalse(board.getCell(r, c).isMined());
                    return;
                }
            }
        }
    }
}
