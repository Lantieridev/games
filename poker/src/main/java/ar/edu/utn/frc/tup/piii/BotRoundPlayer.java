package ar.edu.utn.frc.tup.piii;

import java.util.*;

// TODO: Bonus track -> ¿Que tipo de cambios le harias a esta clase para que tenga mayor
//  integligencia y no solo apueste siempre??? Te animas? -> Solo si ya terminaste los puntos de evaluación.
public class BotRoundPlayer extends RoundPlayer {

    public BotRoundPlayer(Player player, Boolean dealer) {
        super(player, dealer);
    }

    public BotRoundPlayer() {
        super();
    }

    private static final int RAISE_AMOUNT = 20;
    private static final int LARGE_BET_THRESHOLD = 50;

    @Override
    protected void playPreFlop(List<Card> tableCards, RoundStage roundStage, List<RoundPlayer> players, Integer bucketChip) {
        decideAction(tableCards, players);
    }

    @Override
    protected void playFlop(List<Card> tableCards, RoundStage roundStage, List<RoundPlayer> players, Integer bucketChip) {
        decideAction(tableCards, players);
    }

    @Override
    protected void playTurn(List<Card> tableCards, RoundStage roundStage, List<RoundPlayer> players, Integer bucketChip) {
        decideAction(tableCards, players);
    }

    @Override
    protected void playRiver(List<Card> tableCards, RoundStage roundStage, List<RoundPlayer> players, Integer bucketChip) {
        decideAction(tableCards, players);
    }

    private void decideAction(List<Card> tableCards, List<RoundPlayer> players) {
        List<Card> handCards = getHandCards();
        if (handCards == null || handCards.isEmpty()) {
            doCall(players);
            return;
        }
        List<Card> availableCards = new ArrayList<>(handCards);
        if (tableCards != null) {
            availableCards.addAll(tableCards);
        }

        if (isStrongHand(handCards, availableCards)) {
            doRaise(players);
            return;
        }

        int chipsToCall = Math.max(0, getCurrentMaxBet(players) - getBetChips());
        if (isMediumHand(handCards) || chipsToCall <= LARGE_BET_THRESHOLD) {
            doCall(players);
        } else {
            setFolded(true);
        }
    }

    private boolean isStrongHand(List<Card> handCards, List<Card> availableCards) {
        if (availableCards.size() >= 5 && (
                HandEvaluator.isRoyalFlush(availableCards)
                        || HandEvaluator.isStraightFlush(availableCards)
                        || HandEvaluator.isPoker(availableCards)
                        || HandEvaluator.isFlush(availableCards)
                        || HandEvaluator.isStraight(availableCards))) {
            return true;
        }
        if (HandEvaluator.countTrios(availableCards) > 0 || HandEvaluator.countPairs(availableCards) >= 1) {
            return true;
        }
        if (handCards.size() == 2 && availableCards.size() == 2) {
            Card c1 = handCards.get(0);
            Card c2 = handCards.get(1);
            return c1.getCardSuit() == c2.getCardSuit()
                    && c1.getCardSymbol().getValue() >= 10
                    && c2.getCardSymbol().getValue() >= 10;
        }
        return false;
    }

    private boolean isMediumHand(List<Card> handCards) {
        for (Card c : handCards) {
            if (c.getCardSymbol().getValue() >= 11) {
                return true;
            }
        }
        return false;
    }

    private void doRaise(List<RoundPlayer> players) {
        int currentMaxBet = getCurrentMaxBet(players);
        int chipsToCall = Math.max(0, currentMaxBet - getBetChips());
        int totalBet = (currentMaxBet == 0 ? 0 : chipsToCall) + RAISE_AMOUNT;
        if (totalBet < super.getPlayer().getChips()) {
            bet(totalBet);
        } else {
            doAllIn();
        }
    }

    private void doCall(List<RoundPlayer> players) {
        int betChips = this.getBetChips();
        int currentMaxBet = getCurrentMaxBet(players);
        if(currentMaxBet == 0 && super.getPlayer().getChips() > 0) {
            bet(10);
            return;
        }
        Integer chipsToCall = currentMaxBet - betChips;
        if (chipsToCall < super.getPlayer().getChips()) {
            bet(chipsToCall);
        } else {
            doAllIn();
        }
    }

    private void doAllIn() {
        super.setAllIn(true);
        bet(this.getPlayer().getChips());
    }
}
