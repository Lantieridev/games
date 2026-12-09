package ar.edu.utn.frc.tup.p3;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BattleShipAiTargetingTest {

    @Test
    void afterAHitAiTargetsOrthogonallyAdjacentCellNext() {
        BattleShipGame game = new BattleShipGame(new Player(), new Player());
        // Place a single player ship at (5, 5)
        game.setPlayerShips(List.of(new Ship(new Position(5, 5), ShipStatus.AFLOAT)));

        // Force the AI's first shot to hit (5, 5) by filling all other 99 cells in appShots
        for (int r = 0; r < 10; r++) {
            for (int c = 0; c < 10; c++) {
                if (r != 5 || c != 5) {
                    game.getAppShots().add(new Position(r, c));
                }
            }
        }

        game.generateAppShot();
        assertEquals(100, game.getAppShots().size());

        // Now clear appShots except (5, 5) so all 4 orthogonal neighbors are available
        game.getAppShots().clear();
        game.getAppShots().add(new Position(5, 5));

        game.generateAppShot();
        Position nextShot = game.getAppShots().get(game.getAppShots().size() - 1);
        int manhattan = Math.abs(nextShot.getRow() - 5) + Math.abs(nextShot.getColumn() - 5);
        assertEquals(1, manhattan, "Expected orthogonal neighbor of (5,5), got: " + nextShot.getRow() + "," + nextShot.getColumn());
    }
}
