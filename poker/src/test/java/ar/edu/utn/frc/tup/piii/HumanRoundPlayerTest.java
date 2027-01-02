package ar.edu.utn.frc.tup.piii;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class HumanRoundPlayerTest {

    @Test
    void preFlopBetRetriesAfterNonNumericAmount() {
        HumanRoundPlayer human = new HumanRoundPlayer(new Player("Alice", 200, false), false);
        human.scanner = new Scanner(new ByteArrayInputStream("0\nabc\n50\n".getBytes(StandardCharsets.UTF_8)));

        human.playPreFlop(List.of(), RoundStage.PRE_FLOP, List.of(human), 0);

        assertEquals(50, human.getBetChips());
        assertEquals(150, human.getPlayer().getChips());
    }

    @Test
    void afterPreFlopRejectsOutOfRangeOptionFour() {
        HumanRoundPlayer human = new HumanRoundPlayer(new Player("Alice", 200, false), false);
        human.scanner = new Scanner(new ByteArrayInputStream("4\n1\n".getBytes(StandardCharsets.UTF_8)));

        human.playFlop(List.of(), RoundStage.FLOP, List.of(human), 0);

        assertTrue(human.getFolded());
    }
}
