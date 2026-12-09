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

    @Test
    void generateAppFleetPositions_placesContiguousShipsOfExpectedSizes() {
        game.generateAppFleetPositions();
        List<Ship> fleet = game.getAppShips();
        assertEquals(20, fleet.size());

        // Group cells into 4-connected components
        java.util.Set<Position> remaining = new java.util.HashSet<>();
        for (Ship s : fleet) {
            remaining.add(s.getPosition());
        }
        java.util.List<Integer> componentSizes = new java.util.ArrayList<>();
        while (!remaining.isEmpty()) {
            Position start = remaining.iterator().next();
            java.util.Queue<Position> queue = new java.util.LinkedList<>();
            java.util.List<Position> component = new java.util.ArrayList<>();
            queue.add(start);
            remaining.remove(start);
            while (!queue.isEmpty()) {
                Position curr = queue.poll();
                component.add(curr);
                int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                for (int[] d : dirs) {
                    Position next = new Position(curr.getRow() + d[0], curr.getColumn() + d[1]);
                    if (remaining.remove(next)) {
                        queue.add(next);
                    }
                }
            }
            componentSizes.add(component.size());
            boolean sameRow = component.stream().map(Position::getRow).distinct().count() == 1;
            boolean sameCol = component.stream().map(Position::getColumn).distinct().count() == 1;
            assertTrue(sameRow || sameCol, "Ship component must be a straight line: " + component);
        }
        componentSizes.sort(java.util.Comparator.reverseOrder());
        assertEquals(List.of(5, 4, 3, 3, 3, 2), componentSizes);
    }

    @Test
    void canPlaceShip_rejectsOutOfBoundsAndOverlapping() {
        List<Ship> fleet = new java.util.ArrayList<>();
        assertTrue(game.canPlaceShip(fleet, new Position(0, 0), 4, true));
        assertTrue(game.placeShip(fleet, new Position(0, 0), 4, true));
        assertEquals(4, fleet.size());

        // Overlapping
        org.junit.jupiter.api.Assertions.assertFalse(game.canPlaceShip(fleet, new Position(0, 2), 3, false));
        // Out of bounds horizontal
        org.junit.jupiter.api.Assertions.assertFalse(game.canPlaceShip(fleet, new Position(0, 8), 3, true));
        // Out of bounds vertical
        org.junit.jupiter.api.Assertions.assertFalse(game.canPlaceShip(fleet, new Position(8, 0), 3, false));
    }
}
