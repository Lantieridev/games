package ar.edu.utn.frc.tup.p3;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BattleShipGameTest {

    private Player player;
    private Player appPlayer;
    private BattleShipGame game;

    @BeforeEach
    void setUp() {
        player = new Player("Martin", 0, 0);
        appPlayer = new Player("APP", 0, 0);
        game = new BattleShipGame(player, appPlayer);
    }

    @Test
    void calculateScores_addsSunkEnemyShipsToScoreAndIncrementsWinnerGamesWon() {
        Ship pShip1 = new Ship(new Position(0, 0), ShipStatus.AFLOAT);
        Ship pShip2 = new Ship(new Position(0, 1), ShipStatus.SUNKEN);
        Ship aShip1 = new Ship(new Position(1, 0), ShipStatus.SUNKEN);
        Ship aShip2 = new Ship(new Position(1, 1), ShipStatus.SUNKEN);

        game.setPlayerShips(List.of(pShip1, pShip2));
        game.setAppShips(List.of(aShip1, aShip2));

        assertTrue(game.isFinish());
        game.calculateScores();

        assertEquals(2, player.getScore());
        assertEquals(1, appPlayer.getScore());
        assertEquals(1, player.getGamesWon());
        assertEquals(0, appPlayer.getGamesWon());
    }

    @Test
    void calculateScores_accumulatesAcrossMultipleMatches() {
        player.setScore(10);
        player.setGamesWon(2);
        appPlayer.setScore(5);
        appPlayer.setGamesWon(1);

        game.setPlayerShips(List.of(new Ship(new Position(0, 0), ShipStatus.SUNKEN)));
        game.setAppShips(List.of(new Ship(new Position(1, 0), ShipStatus.AFLOAT)));

        assertTrue(game.isFinish());
        game.calculateScores();

        assertEquals(10, player.getScore());
        assertEquals(6, appPlayer.getScore());
        assertEquals(2, player.getGamesWon());
        assertEquals(2, appPlayer.getGamesWon());
    }

    @Test
    void goodbyeMessage_printsWinnerAndScores() {
        game.setPlayerShips(List.of(new Ship(new Position(0, 0), ShipStatus.AFLOAT)));
        game.setAppShips(List.of(new Ship(new Position(1, 0), ShipStatus.SUNKEN)));
        game.isFinish();
        game.calculateScores();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(out));
        try {
            game.goodbyeMessage();
        } finally {
            System.setOut(originalOut);
        }

        String output = out.toString();
        assertTrue(output.contains("Martin"));
        assertTrue(output.contains("1"));
    }

    @Test
    void printGameStatus_displaysCurrentScores() {
        player.setScore(3);
        appPlayer.setScore(1);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(out));
        try {
            game.printGameStatus();
        } finally {
            System.setOut(originalOut);
        }

        String output = out.toString();
        assertTrue(output.contains("3"));
        assertTrue(output.contains("1"));
    }
}
