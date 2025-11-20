package app.game.ComputerPlayer;

import app.game.*;
import app.game.ComputerPlayer.Utils;

import java.util.Map;
import java.util.*;
import java.util.stream.Collectors;

public class HeuristicPlayer extends Player {

//    private Game game;
    private boolean shootMoonStrategy = false; //player strategy false by default
    private final int worlds = 10;

    public HeuristicPlayer() {
        super(PlayerType.AI);
    }

    @Override
    public Card playTurn(Game game) {
        //Discarding phase
        Map<CardSuit, List<Card>> cardSuits = sortedCardSuits();
        shootingMoon(game);
        if (game.isDiscardPhase()) {
            //TODO evaluate discarding logic
            if(shootMoonStrategy) {
                //TODO to rethink discarding strategy when shooting the moon
                //decided to go with shoot moon strategy thus discarding based on shoot moon strategy
                //I get rid of low hearts to take them later with my high cards
                Card lowestHeart = cardSuits.get(CardSuit.HEARTS).get(0);
                if (lowestHeart.getRank().getValue() <= 7) return lowestHeart;
                //I get rid of one suit completely if possible
                CardSuit minSuit = determineMinSuit(cardSuits);
                return cardSuits.get(minSuit).get(0);
            }
            else {
                //TODO to rethink discarding strategy when playing normally
                for (Card c : getHand()){
                    if (c.equals(new Card(CardSuit.SPADES, CardRank.QUEEN))) return c;
                }
                if (cardSuits.get(CardSuit.HEARTS) != null) {
                    Card highestHeart = cardSuits.get(CardSuit.HEARTS).getLast();
                    CardRank rank = highestHeart.getRank();
                    if (rank == CardRank.ACE
                            || rank == CardRank.KING
                            || rank == CardRank.QUEEN
                            || rank == CardRank.TEN
                            || rank == CardRank.NINE) return highestHeart;
                }
                else {
                    CardSuit minSuit = determineMinSuit(cardSuits);
                    return cardSuits.get(minSuit).get(0);
                }
            }
        }
        else { //standard trick playing
            if (shootMoonStrategy) {

            }
            else {
                Map<Card, Double> cardScore = new HashMap<>();
                List<Card> legalMoves = new ArrayList<>();
                for (Card c : getHand()) {
                    if (game.getRuleSet().canPlayCard(game, this, c)) legalMoves.add(c);
                }
                for (Card c : legalMoves) {
                    for (int i = 0; i < worlds; i++) {

                    }
                }
                for (int i = 0; i < worlds; i++) {
                    try {
                        Game state = Utils.determinize(game, this);
                        Card card = evaluateHand(legalMoves);
                        return card;
                    } catch (Exception e) {
                        System.out.println(e);
                    }
                }
            }
        }
        return null;
    }

    private Card evaluateHand(List<Card> legalMoves) {
        return null;
    }

    /**
    * Computes the suit that is the least present in the this.hand to determine which suit to void
    *
    * @return the least present suit in hand
    *
    */
    private CardSuit determineMinSuit(Map<CardSuit, List<Card>> cardSuits){
        CardSuit minSuit = null;
        int minSize = Integer.MAX_VALUE;
        for (var cards : cardSuits.values()) {
            if (cards.size() < minSize) {
                minSize = cards.size();
                minSuit = cards.get(0).getSuit();
            } else if (cards.size() == minSize && minSuit != null) {
                int lowestRank = cardSuits.get(minSuit).get(0).getRank().getValue();
                minSuit = cards.get(0).getRank().getValue() < lowestRank ? cards.get(0).getSuit() : minSuit;
            }
        }
        return minSuit;
    }

    private Map<CardSuit, List<Card>> sortedCardSuits() {
        Map<CardSuit, List<Card>> cardSuits = this.getHand().stream().collect(Collectors.groupingBy(Card::getSuit, Collectors.toList()));
        for (List<Card> suitList : cardSuits.values()) {
            suitList.sort((c1, c2) -> {
                // Place Ace last, otherwise sort by rank value
                if (c1.getRank() == CardRank.ACE && c2.getRank() != CardRank.ACE) return 1;
                if (c2.getRank() == CardRank.ACE && c1.getRank() != CardRank.ACE) return -1;
                return Integer.compare(c1.getRank().getValue(), c2.getRank().getValue());
            });
        }
        return cardSuits;
    }

    private void shootingMoon (Game game) {
        if (!game.isDiscardPhase()) {
            boolean notCollectedQSpades = game.getCardTracker().getPlayedCards().values().stream().flatMap(List::stream)
                            .anyMatch(c -> c.getSuit()==CardSuit.SPADES
                            && c.getRank()==CardRank.QUEEN
                            && !this.getCollectedCards().contains(c));
            if (notCollectedQSpades) {this.shootMoonStrategy = false;}
            if (!notCollectedQSpades && game.hasHeartsBroken()){
                boolean notCollectedHeart = game.getCardTracker().getPlayedCards().values().stream().flatMap(List::stream)
                            .anyMatch(c -> (c.getSuit() == CardSuit.HEARTS
                            && !this.getCollectedCards().contains(c)));
                if (notCollectedHeart) {this.shootMoonStrategy = false;}
            }
        }
        else {
            int moonScore = 0;
            var cardSuits = sortedCardSuits();
            for (var cards : cardSuits.values()) {
                for (var c : cards) {
                    if (c.getSuit() == CardSuit.HEARTS) {
                        if (cards.size() >= 8) moonScore += 5;
                        switch (c.getRank()) {
                            case ACE:
                                moonScore += 10;
                            case KING:
                                moonScore += 8;
                            case QUEEN:
                                moonScore += 6;
                            case JACK:
                                moonScore += 3;
                            case TEN:
                                moonScore += 2;
                        }
                    } else if (c.getSuit() == CardSuit.SPADES) {
                        boolean hasQSpades = cards.stream().anyMatch(ca -> ca.getRank() == CardRank.QUEEN);
                        boolean hasASpade = cards.stream().anyMatch(ca -> (ca.getRank() == CardRank.ACE));
                        boolean hasKSpade = cards.stream().anyMatch(ca -> ca.getRank() == CardRank.KING);
                        if (hasQSpades) moonScore += 15;
                        if (hasASpade) moonScore += 10;
                        if (hasKSpade) moonScore += 8;
                        if (cards.size() >= 2 && hasQSpades && hasASpade) moonScore += 5;
                        if (cards.size() >= 7) moonScore += 5;
                    } else {
                        if (cards.size() >= 7) moonScore += 10;
                        if (cards.size() == 1) moonScore += 5;
                        switch (c.getRank()) {
                            case ACE:
                                moonScore += 5;
                            case KING:
                                moonScore += 4;
                            case QUEEN:
                                moonScore += 3;
                        }
                    }
                    if (cardSuits.size() % 4 != 0) moonScore += (cardSuits.size() % 4) * 5;
                }
            }
            int aggressive = 40;
            int moderate = 60;
            int highChance = 90;
            double threshold = Math.random();
            if (threshold < 0.33333) threshold = aggressive;
            else if (threshold < 0.666666) threshold = moderate;
            else threshold = highChance;
            shootMoonStrategy = threshold <= moonScore;
        }
    }
}

/*   //separate lists for each suit
        Map<CardSuit, List<Card>> cardSuits = getHand().stream().collect(Collectors.groupingBy(Card::getSuit, Collectors.toList()));

        // 1st requirement for successful moon shoot - long suit in any suit
        boolean hasLongSuit = cardSuits.values().stream().anyMatch(c -> c.size() >= 6);
        if (!hasLongSuit) {return false;}

        // 2nd requirement - high Heart cards
        boolean aceHeart = cardSuits.get(CardSuit.HEARTS).stream().anyMatch(card -> card.getRank() == CardRank.ACE);
        if (!aceHeart) return false;
        boolean kingHeart = cardSuits.get(CardSuit.HEARTS).stream().anyMatch(card -> card.getRank() == CardRank.KING);
        boolean queenHeart = cardSuits.get(CardSuit.HEARTS).stream().anyMatch(card -> card.getRank() == CardRank.QUEEN);
        if (!(queenHeart || kingHeart)) {return false;}

        // 3rd requirement - at least 2 spades and one of them Queen or above
        boolean spadesHighCard = cardSuits.get(CardSuit.SPADES).stream().anyMatch(card -> (card.getRank().getValue() >= CardRank.QUEEN.getValue() || card.getRank() == CardRank.ACE));
        if(!spadesHighCard || !(cardSuits.get(CardSuit.SPADES).size() < 2)) {return false;}

        // 4th requirement - not a lot of low cards unless all the highest 3
        long numLowHearts = cardSuits.get(CardSuit.HEARTS).stream().filter(c -> c.getRank().getValue() <= CardRank.SIX.getValue()).count();
        if (numLowHearts >= 2 && !(kingHeart && queenHeart)) return false;

        // 5th requirement - at least 2 aces and 6 high cards(Q, K or A)
        boolean highCardCount = getHand().stream().filter(c -> (c.getRank().getValue() >= CardRank.QUEEN.getValue() || c.getRank() == CardRank.ACE)).count() >=6;
        if (!highCardCount) return false;

        return true;
    }
 */


