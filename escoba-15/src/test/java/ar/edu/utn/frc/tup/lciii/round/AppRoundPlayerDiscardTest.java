package ar.edu.utn.frc.tup.lciii.round;

import ar.edu.utn.frc.tup.lciii.terminal.LetterByLetterPrinter;

import ar.edu.utn.frc.tup.lciii.Card;
import ar.edu.utn.frc.tup.lciii.CardSuit;
import ar.edu.utn.frc.tup.lciii.terminal.LetterByLetterPrinter;
import ar.edu.utn.frc.tup.lciii.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AppRoundPlayerDiscardTest {

    @BeforeEach
    void setup() {
        LetterByLetterPrinter.DISABLE_COLORS = true;
    }

    @Test
    void avoidsDiscardingSevenOfOrosWhenSaferCardExists() {
        AppRoundPlayer app = new AppRoundPlayer(new User("App", 0));
        Card twoCopas = new Card(CardSuit.COPAS, 2, 2);
        Card sevenOros = new Card(CardSuit.OROS, 7, 7);
        app.setHandCards(new ArrayList<>(List.of(twoCopas, sevenOros)));

        List<Card> table = new ArrayList<>(List.of(new Card(CardSuit.BASTOS, 1, 1)));
        app.playTurn(table);

        assertEquals(List.of(sevenOros), app.getHandCards());
        assertEquals(2, table.size());
    }

    @Test
    void prefersDiscardingNonOroLowValueCardOverOroOrSeven() {
        AppRoundPlayer app = new AppRoundPlayer(new User("App", 0));
        Card threeEspadas = new Card(CardSuit.ESPADAS, 3, 3);
        Card sevenBastos = new Card(CardSuit.BASTOS, 7, 7);
        Card fourOros = new Card(CardSuit.OROS, 4, 4);
        app.setHandCards(new ArrayList<>(List.of(threeEspadas, sevenBastos, fourOros)));

        List<Card> table = new ArrayList<>(List.of(new Card(CardSuit.COPAS, 1, 1)));
        app.playTurn(table);

        assertEquals(List.of(sevenBastos, fourOros), app.getHandCards());
    }
}
