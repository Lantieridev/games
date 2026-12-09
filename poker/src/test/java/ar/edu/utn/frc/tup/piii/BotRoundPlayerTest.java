package ar.edu.utn.frc.tup.piii;

import ar.edu.utn.frc.tup.lciii.terminal.LetterByLetterPrinter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BotRoundPlayerTest {

    private BotRoundPlayer bot;
    private List<RoundPlayer> players;

    @BeforeEach
    public void setup() {
        LetterByLetterPrinter.DISABLE_COLORS = true;
        Player player = new Player("Bot1", 1000, true);
        bot = new BotRoundPlayer(player, false);
        players = new ArrayList<>();
        players.add(bot);
    }

    @Test
    public void testPlayPreFlop_NoCurrentBet_BetsOpeningAmount() {
        bot.playPreFlop(List.of(), RoundStage.PRE_FLOP, players, 0);
        assertEquals(10, bot.getBetChips());
    }

    @Test
    public void testPlayFlop_MatchesExistingBet() {
        Player rival = new Player("Bot2", 1000, true);
        RoundPlayer rivalPlayer = new BotRoundPlayer(rival, false);
        rivalPlayer.setBetChips(50);
        players.add(rivalPlayer);

        bot.playFlop(List.of(), RoundStage.FLOP, players, 50);

        assertEquals(50, bot.getBetChips());
        assertFalse(bot.getAllIn());
    }

    @Test
    public void testPlayTurn_CallAmountExceedsChips_GoesAllIn() {
        Player shortStack = new Player("Bot1", 30, true);
        BotRoundPlayer shortBot = new BotRoundPlayer(shortStack, false);
        List<RoundPlayer> localPlayers = new ArrayList<>();
        localPlayers.add(shortBot);

        Player rival = new Player("Bot2", 1000, true);
        RoundPlayer rivalPlayer = new BotRoundPlayer(rival, false);
        rivalPlayer.setBetChips(500);
        localPlayers.add(rivalPlayer);

        shortBot.playTurn(List.of(), RoundStage.TURN, localPlayers, 500);

        assertTrue(shortBot.getAllIn());
        assertEquals(30, shortBot.getBetChips());
        assertEquals(0, shortStack.getChips());
    }

    @Test
    public void testPlayRiver_DelegatesToDoCall() {
        bot.playRiver(List.of(), RoundStage.RIVER, players, 0);
        assertEquals(10, bot.getBetChips());
    }

    @Test
    public void testPlayFlop_WeakHandLargeBet_Folds() {
        bot.setHandCards(List.of(
                new Card(CardSuit.CLUBS, CardSymbol.TWO),
                new Card(CardSuit.DIAMONDS, CardSymbol.SEVEN)
        ));
        List<Card> table = List.of(
                new Card(CardSuit.SPADES, CardSymbol.NINE),
                new Card(CardSuit.HEARTS, CardSymbol.JACK),
                new Card(CardSuit.CLUBS, CardSymbol.KING)
        );
        Player rival = new Player("Bot2", 1000, true);
        RoundPlayer rivalPlayer = new BotRoundPlayer(rival, false);
        rivalPlayer.setBetChips(200);
        players.add(rivalPlayer);

        bot.playFlop(table, RoundStage.FLOP, players, 200);

        assertTrue(bot.getFolded());
        assertEquals(0, bot.getBetChips());
    }

    @Test
    public void testPlayFlop_MediumHand_Calls() {
        bot.setHandCards(List.of(
                new Card(CardSuit.CLUBS, CardSymbol.ACE),
                new Card(CardSuit.DIAMONDS, CardSymbol.SEVEN)
        ));
        List<Card> table = List.of(
                new Card(CardSuit.SPADES, CardSymbol.NINE),
                new Card(CardSuit.HEARTS, CardSymbol.JACK),
                new Card(CardSuit.CLUBS, CardSymbol.THREE)
        );
        Player rival = new Player("Bot2", 1000, true);
        RoundPlayer rivalPlayer = new BotRoundPlayer(rival, false);
        rivalPlayer.setBetChips(50);
        players.add(rivalPlayer);

        bot.playFlop(table, RoundStage.FLOP, players, 50);

        assertFalse(bot.getFolded());
        assertEquals(50, bot.getBetChips());
    }

    @Test
    public void testPlayFlop_StrongHand_Raises() {
        bot.setHandCards(List.of(
                new Card(CardSuit.SPADES, CardSymbol.ACE),
                new Card(CardSuit.DIAMONDS, CardSymbol.ACE)
        ));
        List<Card> table = List.of(
                new Card(CardSuit.SPADES, CardSymbol.NINE),
                new Card(CardSuit.HEARTS, CardSymbol.JACK),
                new Card(CardSuit.CLUBS, CardSymbol.THREE)
        );
        Player rival = new Player("Bot2", 1000, true);
        RoundPlayer rivalPlayer = new BotRoundPlayer(rival, false);
        rivalPlayer.setBetChips(50);
        players.add(rivalPlayer);

        bot.playFlop(table, RoundStage.FLOP, players, 50);

        assertFalse(bot.getFolded());
        assertTrue(bot.getBetChips() > 50);
    }
}
