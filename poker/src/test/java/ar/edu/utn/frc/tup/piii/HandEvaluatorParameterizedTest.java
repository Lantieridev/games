package ar.edu.utn.frc.tup.piii;

import ar.edu.utn.frc.tup.lciii.terminal.LetterByLetterPrinter;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HandEvaluatorParameterizedTest {

    @BeforeEach
    void setup() {
        LetterByLetterPrinter.DISABLE_COLORS = true;
    }

    private static Card c(CardSuit suit, CardSymbol symbol) {
        return new Card(suit, symbol);
    }

    static Stream<Arguments> handClassificationCases() {
        return Stream.of(
                Arguments.of("Royal Flush", List.of(
                        c(CardSuit.SPADES, CardSymbol.TEN),
                        c(CardSuit.SPADES, CardSymbol.JACK),
                        c(CardSuit.SPADES, CardSymbol.QUEEN),
                        c(CardSuit.SPADES, CardSymbol.KING),
                        c(CardSuit.SPADES, CardSymbol.ACE)
                ), true, true, false, true, true, 0, 0),
                Arguments.of("Straight Flush", List.of(
                        c(CardSuit.HEARTS, CardSymbol.FIVE),
                        c(CardSuit.HEARTS, CardSymbol.SIX),
                        c(CardSuit.HEARTS, CardSymbol.SEVEN),
                        c(CardSuit.HEARTS, CardSymbol.EIGHT),
                        c(CardSuit.HEARTS, CardSymbol.NINE)
                ), false, true, false, true, true, 0, 0),
                Arguments.of("Four of a Kind", List.of(
                        c(CardSuit.HEARTS, CardSymbol.KING),
                        c(CardSuit.DIAMONDS, CardSymbol.KING),
                        c(CardSuit.CLUBS, CardSymbol.KING),
                        c(CardSuit.SPADES, CardSymbol.KING),
                        c(CardSuit.HEARTS, CardSymbol.TWO)
                ), false, false, true, false, false, 0, 0),
                Arguments.of("Full House", List.of(
                        c(CardSuit.HEARTS, CardSymbol.TEN),
                        c(CardSuit.DIAMONDS, CardSymbol.TEN),
                        c(CardSuit.CLUBS, CardSymbol.TEN),
                        c(CardSuit.SPADES, CardSymbol.FOUR),
                        c(CardSuit.HEARTS, CardSymbol.FOUR)
                ), false, false, false, false, false, 1, 1),
                Arguments.of("Flush", List.of(
                        c(CardSuit.CLUBS, CardSymbol.TWO),
                        c(CardSuit.CLUBS, CardSymbol.FIVE),
                        c(CardSuit.CLUBS, CardSymbol.NINE),
                        c(CardSuit.CLUBS, CardSymbol.JACK),
                        c(CardSuit.CLUBS, CardSymbol.ACE)
                ), false, false, false, true, false, 0, 0),
                Arguments.of("Straight (wheel)", List.of(
                        c(CardSuit.HEARTS, CardSymbol.ACE),
                        c(CardSuit.CLUBS, CardSymbol.TWO),
                        c(CardSuit.DIAMONDS, CardSymbol.THREE),
                        c(CardSuit.SPADES, CardSymbol.FOUR),
                        c(CardSuit.HEARTS, CardSymbol.FIVE)
                ), false, false, false, false, true, 0, 0),
                Arguments.of("Three of a Kind", List.of(
                        c(CardSuit.HEARTS, CardSymbol.SEVEN),
                        c(CardSuit.DIAMONDS, CardSymbol.SEVEN),
                        c(CardSuit.CLUBS, CardSymbol.SEVEN),
                        c(CardSuit.SPADES, CardSymbol.KING),
                        c(CardSuit.HEARTS, CardSymbol.TWO)
                ), false, false, false, false, false, 1, 0),
                Arguments.of("Two Pair", List.of(
                        c(CardSuit.HEARTS, CardSymbol.JACK),
                        c(CardSuit.DIAMONDS, CardSymbol.JACK),
                        c(CardSuit.CLUBS, CardSymbol.FOUR),
                        c(CardSuit.SPADES, CardSymbol.FOUR),
                        c(CardSuit.HEARTS, CardSymbol.ACE)
                ), false, false, false, false, false, 0, 2),
                Arguments.of("One Pair", List.of(
                        c(CardSuit.HEARTS, CardSymbol.NINE),
                        c(CardSuit.DIAMONDS, CardSymbol.NINE),
                        c(CardSuit.CLUBS, CardSymbol.TWO),
                        c(CardSuit.SPADES, CardSymbol.FIVE),
                        c(CardSuit.HEARTS, CardSymbol.KING)
                ), false, false, false, false, false, 0, 1),
                Arguments.of("High Card", List.of(
                        c(CardSuit.HEARTS, CardSymbol.TWO),
                        c(CardSuit.DIAMONDS, CardSymbol.FIVE),
                        c(CardSuit.CLUBS, CardSymbol.EIGHT),
                        c(CardSuit.SPADES, CardSymbol.JACK),
                        c(CardSuit.HEARTS, CardSymbol.ACE)
                ), false, false, false, false, false, 0, 0)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("handClassificationCases")
    void classifiesHandPredicatesCorrectly(
            String label,
            List<Card> cards,
            boolean expectedRoyalFlush,
            boolean expectedStraightFlush,
            boolean expectedPoker,
            boolean expectedFlush,
            boolean expectedStraight,
            int expectedTrios,
            int expectedPairs
    ) {
        assertEquals(expectedRoyalFlush, HandEvaluator.isRoyalFlush(cards), label + " royalFlush");
        assertEquals(expectedStraightFlush, HandEvaluator.isStraightFlush(cards), label + " straightFlush");
        assertEquals(expectedPoker, HandEvaluator.isPoker(cards), label + " poker");
        assertEquals(expectedFlush, HandEvaluator.isFlush(cards), label + " flush");
        assertEquals(expectedStraight, HandEvaluator.isStraight(cards), label + " straight");
        assertEquals(expectedTrios, HandEvaluator.countTrios(cards), label + " trios");
        assertEquals(expectedPairs, HandEvaluator.countPairs(cards), label + " pairs");
    }

    static Stream<Arguments> rankComparisonCases() {
        List<Card> royal = List.of(
                c(CardSuit.SPADES, CardSymbol.TEN), c(CardSuit.SPADES, CardSymbol.JACK),
                c(CardSuit.SPADES, CardSymbol.QUEEN), c(CardSuit.SPADES, CardSymbol.KING),
                c(CardSuit.SPADES, CardSymbol.ACE));
        List<Card> straightFlush = List.of(
                c(CardSuit.HEARTS, CardSymbol.FIVE), c(CardSuit.HEARTS, CardSymbol.SIX),
                c(CardSuit.HEARTS, CardSymbol.SEVEN), c(CardSuit.HEARTS, CardSymbol.EIGHT),
                c(CardSuit.HEARTS, CardSymbol.NINE));
        List<Card> fourKind = List.of(
                c(CardSuit.HEARTS, CardSymbol.KING), c(CardSuit.DIAMONDS, CardSymbol.KING),
                c(CardSuit.CLUBS, CardSymbol.KING), c(CardSuit.SPADES, CardSymbol.KING),
                c(CardSuit.HEARTS, CardSymbol.TWO));
        List<Card> fullHouse = List.of(
                c(CardSuit.HEARTS, CardSymbol.TEN), c(CardSuit.DIAMONDS, CardSymbol.TEN),
                c(CardSuit.CLUBS, CardSymbol.TEN), c(CardSuit.SPADES, CardSymbol.FOUR),
                c(CardSuit.HEARTS, CardSymbol.FOUR));
        List<Card> highAce = List.of(
                c(CardSuit.HEARTS, CardSymbol.TWO), c(CardSuit.DIAMONDS, CardSymbol.FIVE),
                c(CardSuit.CLUBS, CardSymbol.EIGHT), c(CardSuit.SPADES, CardSymbol.JACK),
                c(CardSuit.HEARTS, CardSymbol.ACE));
        List<Card> highKing = List.of(
                c(CardSuit.HEARTS, CardSymbol.TWO), c(CardSuit.DIAMONDS, CardSymbol.FIVE),
                c(CardSuit.CLUBS, CardSymbol.EIGHT), c(CardSuit.SPADES, CardSymbol.TEN),
                c(CardSuit.HEARTS, CardSymbol.KING));

        return Stream.of(
                Arguments.of("Royal Flush beats Straight Flush",
                        Map.entry(royal, PokerHandRank.ROYAL_FLUSH),
                        Map.entry(straightFlush, PokerHandRank.STRAIGHT_FLUSH),
                        true),
                Arguments.of("Four of a Kind beats Full House",
                        Map.entry(fourKind, PokerHandRank.POKER),
                        Map.entry(fullHouse, PokerHandRank.FULL_HOUSE),
                        true),
                Arguments.of("Full House does not beat Four of a Kind",
                        Map.entry(fullHouse, PokerHandRank.FULL_HOUSE),
                        Map.entry(fourKind, PokerHandRank.POKER),
                        false),
                Arguments.of("Ace high beats King high on same rank",
                        Map.entry(highAce, PokerHandRank.HIGH_CARD),
                        Map.entry(highKing, PokerHandRank.HIGH_CARD),
                        true)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("rankComparisonCases")
    void comparesHandsCorrectly(
            String label,
            Map.Entry<List<Card>, PokerHandRank> hand1,
            Map.Entry<List<Card>, PokerHandRank> hand2,
            boolean expectedBetter
    ) {
        assertEquals(expectedBetter, HandEvaluator.isBetterHand(hand1, hand2), label);
    }
}
