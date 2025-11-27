package app.game.ComputerPlayer;

import app.game.*;
import app.game.Game.Game;

import java.util.*;

public class GreedyBot extends Player {

    public GreedyBot() {
        super(PlayerType.AI);
    }

    @Override
    public Card playTurn(Game game) {
        Card QofS = new Card(CardSuit.SPADES, CardRank.QUEEN);
        Card AofS = new Card(CardSuit.SPADES, CardRank.ACE);
        Card KofS = new Card(CardSuit.SPADES, CardRank.KING);
        boolean unseenQofS = remainingCardsSuit(game, CardSuit.SPADES).stream().anyMatch(QofS::equals);
        if(game.isDiscardPhase()){
            //Get rid of the possibility of taking QofS, therefore discard QofS or higher Spades if exist
            for (Card c : this.getHand()) {
                if (c.equals(QofS)) return c;
            }
            for (Card c : this.getHand()) {
                if (c.equals(AofS)) return c;
            }
            for (Card c : this.getHand()) {
                if (c.equals(KofS)) return c;
            }

            //If few cards (<=3) of one suit discard suit,
            // so then bot can not follow the suit and discard penalty cards
            Map<CardSuit, Integer> suitCounts = suitCounts(this.getHand());
            int min = Collections.min(suitCounts.values());
            if(min<=3) {
                for (var c : this.getHand()) {
                    if (suitCounts.get(c.getSuit()) == min) {return c;}
                }
            }

            //Discard high hearts
            for (Card c : this.getHand()) {
                if (c.getSuit().equals(CardSuit.HEARTS)) return c;
            }
            //if no hearts just discard high cards
            for (Card c : this.getHand()) {
                return c;
            }
        }
        List<Card> legalMoves = new ArrayList<>();
        for (Card c : this.getHand()) {
            boolean canPlayC = game.getRuleSet().canPlayCard(game, this, c);
            if (canPlayC) legalMoves.add(c);
        }
        Utils.sortCards(legalMoves);
        //If just one legal move return the card
        if (legalMoves.size() == 1) {
            return legalMoves.getFirst();
        }
        //logic for when I'm not the first player
        if (!game.getPile().isEmpty()) {
            CardSuit leadingSuit = game.getPile().getFirst().getSuit();
            boolean followingSuit = false;
            for (Card c : legalMoves) {
                if (c.getSuit().equals(leadingSuit)) {
                    followingSuit = true;
                    break;
                }
            }
            if (followingSuit) {
                if (unseenQofS && leadingSuit == CardSuit.SPADES) { //Case 1 - Queen of spades danger
                    //If I have Queen and someone played AofS or KofS I discard the QofS
                    for (Card h : legalMoves) {
                        if (h.equals(QofS)) {
                            for (Card p : game.getPile()) {
                                if (p.equals(AofS) || p.equals(KofS)) {
                                    return h;
                                }
                            }
                        }
                    }
                    int highestPileValue = 0;
                    for (Card c : game.getPile()) {
                        int val = c.getRank() == CardRank.ACE ? 14 : c.getRank().getValue();
                        if (c.getSuit()==leadingSuit && val > highestPileValue) {
                            highestPileValue = val;
                        }
                    }
                    //I discard the highest Spade below the Highest Pile Val
                    for (int i = highestPileValue; i > 1; i--) {
                        for (Card c : legalMoves) {
                            if (c.getRank().getValue() == i) {
                                return c;
                            }
                        }
                    }
                    //otherwise return lowest spade
                    return legalMoves.getLast();
                }
                //CASE 2 HEARTS
                if (leadingSuit == CardSuit.HEARTS) {
                    List<Player> playersToMove = getPlayersToMove(game);
                    if (playersToMove.isEmpty()) { //this means I'm the last player to move
                        var pile = game.getPile();
                        int highestRank = 0;
                        for (Card c : pile){
                            if(c.getSuit().equals(CardSuit.HEARTS)){
                                int value = c.getRank() == CardRank.ACE ? 14 : c.getRank().getValue();
                                if (value > highestRank) {
                                    highestRank = value;
                                }
                            }
                        }
                        for (Card c : legalMoves) {
                            byte rank = c.getRank() == CardRank.ACE ? 14 : c.getRank().getValue();
                            if(rank < highestRank){
                                return c;}
                        }
                    }

                    int dangerThreshold = computeDangerThreshold(game, leadingSuit);
                    for (Card c : legalMoves) {
                        int myVal = c.getRank()==CardRank.ACE ? 14 : c.getRank().getValue(); // Handle Ace=14 logic here
                        if (myVal < dangerThreshold) {
                            return c; // This is your highest card that is strictly lower than the danger
                        }
                    }
                }
                //QofS gone and leadingSuit == Spades or Diamonds or Clubs
                int dangerThreshold = computeDangerThreshold(game, leadingSuit);
                for (Card c : legalMoves) {
                    int myVal = c.getRank().getValue() == 1 ? 14 : c.getRank().getValue();
                    if (myVal < dangerThreshold) {
                        return c;
                    }
                }
                //else return the lowest card of the leading suit - no better moves available
                return legalMoves.getLast();
            }
            /// Rest of the logic for NOT following the suit
            //get rid of QofS if possible
            for (Card c : legalMoves) {
                if(c.equals(new Card(CardSuit.SPADES, CardRank.QUEEN))) {return c;}
            }
            //get rid of hearts if possible
            for (Card c : legalMoves) {
                if(c.getSuit().equals(CardSuit.HEARTS)) {
                    return c;}
            }
            //void a suit. im computing which suit is the least cards
            Map<CardSuit, Integer> suitCounts = suitCounts(legalMoves);
            int min = Collections.min(suitCounts.values());
            for(var c : legalMoves){
                if(suitCounts.get(c.getSuit()) == min) {return c;}
            }
        }
        /// I'm the first one to move
//        if(unseenQofS) {
//            if(!this.getHand().contains(QofS)
//                    &&!this.getHand().contains(AofS)
//                    &&!this.getHand().contains(KofS)) {
//                for (int i = legalMoves.size()-1; i >= 0; i--) {
//                    var c = legalMoves.get(i);
//                    if(c.getSuit().equals(CardSuit.SPADES)) {return c;}
//                }
//            }
//        }
        //void suit if hearts are not broken
        if(!game.hasHeartsBroken()){
            Map<CardSuit, Integer> cardSuits = suitCounts(legalMoves);
            int min = Collections.min(cardSuits.values());
            if(cardSuits.containsKey(CardSuit.HEARTS)
                    && cardSuits.get(CardSuit.HEARTS) == min
                    && cardSuits.keySet().size() != 1) {
                cardSuits.remove(CardSuit.HEARTS);
                min = Collections.min(cardSuits.values());
            }

            for (int i = legalMoves.size() - 1; i >= 0; i--) {
                var c = legalMoves.get(i);
                if (c.getSuit() == CardSuit.HEARTS) continue;
                if (unseenQofS) {
                    if (c.equals(QofS)) {
                        continue;
                    }
                    if (c.equals(AofS)) {
                        continue;
                    }
                    if (c.equals(KofS)) {
                        continue;
                    }
                }
                if (cardSuits.get(c.getSuit()) == min) {
                    return c;
                }
            }
        }
        //return the lowest card possible
        for(int i = legalMoves.size() - 1; i >= 0; i--) {
            if(legalMoves.get(i).getSuit().equals(CardSuit.HEARTS)) {continue;}
            return legalMoves.get(i);
        }
        return legalMoves.getLast();
    }

    private int computeDangerThreshold(Game game, CardSuit suit) {
        List<Card> remCards = remainingCardsSuit(game, suit);
        int dangerThreshold = remCards.isEmpty() ? Integer.MAX_VALUE : remCards.getFirst().getRank().getValue();
        if (dangerThreshold == 1) dangerThreshold = 14; //ACE case
        for (Card c : game.getPile()) {
            if(c.getSuit() != suit) continue;
            int value = c.getRank() == CardRank.ACE ? 14 : c.getRank().getValue();
            if (value > dangerThreshold) {
                dangerThreshold = value;
            }
        }
        return dangerThreshold;
    }
    /**
     * Returns the counts of a suits given a list of cards
     *
     * @return Map key = count, value = CardSuit
     */
    private Map<CardSuit, Integer> suitCounts(List<Card> cards) {
        Map<CardSuit, Integer> suitCounts = new HashMap<>();
        for(CardSuit s : CardSuit.values()) {
            int count = 0;
            for(Card c : cards) {
                if(c.getSuit().equals(s)) {count++;}
            }
            if (count == 0) continue;
            suitCounts.put(s, count);
        }
        return suitCounts;
    }

    /**
     * Gets all the players that will play a card after me in a trick
     * @param game current game state
     * @return List of Player to move after me
     */
    private List<Player> getPlayersToMove(Game game) {
        List<Player> playersToMove = new ArrayList<>();
        Player[] players = game.getPlayers();
        int n = players.length;
        int myIdx = (game.getFirstPlayerOffset() + game.getPile().size()) % n;
        int remainingPlayers = game.getPlayers().length - game.getPile().size() - 1;
        for(int i = 1; i <= remainingPlayers; i++) {
            playersToMove.add(players[(myIdx+i) % n]);
        }
        return playersToMove;
    }


    /**
     * Gets all the unused cards of a specified suit and returns them sorted from highest to lowest
     * @param game current game state
     * @param desiredSuit suit we filter for and sort
     * @return List<Cards> of desired suit from highest to lowest remaining in the game
     * (this.hand cards are excluded)
     */
    private List<Card> remainingCardsSuit(Game game, CardSuit desiredSuit) {
        ArrayList<Card> remainingCards = new ArrayList<>();
        for (CardSuit suit : CardSuit.values()) {
            for (CardRank rank : CardRank.values()) {
                remainingCards.add(new Card(suit, rank));
            }
        }
        ArrayList<Card> knownCards = new ArrayList<>(this.getHand());
        for (var l : game.getCardTracker().getPlayedCards().values()){knownCards.addAll(l);}
//        System.out.println(knownCards);
        remainingCards.removeIf(c -> knownCards.contains(c));
        remainingCards.removeIf(c -> c.getSuit() != desiredSuit);
//        System.out.println(remainingCards);
        Utils.sortCards(remainingCards);
        return remainingCards;
    }

//    public static void main(String[] args) {
//        Card QofS = new Card(CardSuit.SPADES, CardRank.QUEEN);
//        Card AofS = new Card(CardSuit.SPADES, CardRank.ACE);
//        Card KofS = new Card(CardSuit.SPADES, CardRank.KING);
//        Card nineOfH = new Card(CardSuit.HEARTS, CardRank.NINE);
//        Card threeOfH = new Card(CardSuit.HEARTS, CardRank.THREE);
//        Card sevenOfD = new Card(CardSuit.DIAMONDS, CardRank.SEVEN);
//        var var = new GreedyBot();
//        List<Card> cards = Arrays.asList(QofS, AofS, KofS, nineOfH, threeOfH, sevenOfD);
//        System.out.println(cards);
//        Utils.sortCards(cards);
//        System.out.println(cards);
//        var suitCounts = var.suitCounts(cards);
//        System.out.println(suitCounts.values());
//        System.out.println(Collections.min(suitCounts.values()));
//    }
}
