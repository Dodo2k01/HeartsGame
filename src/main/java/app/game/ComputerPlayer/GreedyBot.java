package app.game.ComputerPlayer;

import app.game.*;

import java.util.*;

public class GreedyBot extends Player {

    Random random = new Random();

    public GreedyBot() {
        super(PlayerType.AI);
    }

    @Override
    public Card playTurn(Game game) {
        List<Card> legalMoves = new ArrayList<>();
        for (Card c : this.getHand()) {
            if (!game.getRuleSet().canPlayCard(game, this, c)) continue;
            legalMoves.add(c);
        }
        Utils.sortCards(legalMoves);
        if (legalMoves.size() == 1) {
            return legalMoves.get(0);
        }
        //logic for when I'm not the first player
        if (!game.getPile().isEmpty()) {
            CardSuit leadingSuit = game.getPile().get(0).getSuit();
            boolean followingSuit = false;
            for (Card c : legalMoves) {
                if (c.getSuit().equals(leadingSuit)) {
                    followingSuit = true;
                    break;
                }
            }
            Card QofS = new Card(CardSuit.SPADES, CardRank.QUEEN);
            Card AofS = new Card(CardSuit.SPADES, CardRank.ACE);
            Card KofS = new Card(CardSuit.SPADES, CardRank.KING);
            boolean QofS_used = findHighestUnusedCards(game, leadingSuit).stream().noneMatch(QofS::equals);
            if (followingSuit) {
                if (leadingSuit == CardSuit.SPADES && !QofS_used) { //Case 1 - Queen of spades danger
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
                    //I discard the highest Spade below the Queen
                    for (byte i = CardRank.JACK.getValue(); i > 1; i--) {
                        for (Card c : legalMoves) {
                            if (c.getRank().getValue() == i) {
                                return c;
                            }
                        }
                    }
                    //I return King first because someone might have AofS and take QofS instead
                    for (Card c : legalMoves) {
                        if (c.equals(new Card(CardSuit.SPADES, CardRank.KING))) return c;
                    }
                    //I can only return AofS, and it's the only card i can play
                    return legalMoves.get(0);
                }
                //CASE 2 HEARTS
                if (leadingSuit == CardSuit.HEARTS) {
                    List<Player> playersToMove = getPlayersToMove(game);
                    if (playersToMove.isEmpty()) { //this means I'm the last player to move
                        Card highestHeartPile = findHighestHeartPile(game, legalMoves);
                        for (byte i = highestHeartPile.getRank().getValue(); i > 1; i--) {
                            for (Card c : legalMoves) {
                                if (c.getRank().getValue() == i) {
                                    return c;
                                }
                            }
                        }
                        return legalMoves.get(0);
                    }
                    int dangerThreshold = findHighestUnusedCards(game, leadingSuit).get(0).getRank().getValue();
                    if (dangerThreshold == 1) dangerThreshold = 14;
                    for (Card c : legalMoves) {
                        int myVal = c.getRank().getValue() == 1 ? 14 : c.getRank().getValue(); // Handle Ace=14 logic here
                        if (myVal < dangerThreshold) {
                            return c; // This is your highest card that is strictly lower than the danger
                        }
                    }
                    return legalMoves.getLast(); //I return the lowest card of the leading suit
                }
                //QofS gone and leadingSuit == Spades or Diamonds or Clubs
                var remCards = findHighestUnusedCards(game, leadingSuit);
                int dangerThreshold = remCards.get(0).getRank().getValue();
                if (dangerThreshold == 1) dangerThreshold = 14;
                for (Card c : legalMoves) {
                    int myVal = c.getRank().getValue() == 1 ? 14 : c.getRank().getValue();
                    if (myVal < dangerThreshold) {
                        return c;
                    }
                }
                return legalMoves.getLast();
            }
            //get rid of QofS if possible
            for (Card c : legalMoves) {
                if(c.equals(new Card(CardSuit.SPADES, CardRank.QUEEN))) {return c;}
            }
            //get rid of hearts if possible
            for (Card c : legalMoves) {
                if(c.getSuit().equals(CardSuit.HEARTS)) {return c;}
            }
            //void a suit. im computing which suit is the least cards
            Map<Integer, CardSuit> suitCounts = new HashMap<>();
            for(CardSuit s : CardSuit.values()) {
                int count = 0;
                for(Card c : legalMoves) {
                    if(c.getSuit().equals(s)) {count++;}
                }
                if(count == 0) {continue;}
                suitCounts.put(count, s);
            }
            //Since legal moves is sorted A->K->Q->...->2 i can
            // return the first card of desired suit I encounter
            for(int i = 1; i <= 13; i++){
                if(suitCounts.containsKey(i)) {
                    CardSuit s = suitCounts.get(i);
                    for(Card c : legalMoves) {
                        if(c.getSuit().equals(s)) {
                            return c;
                        }
                    }
                }
            }
        }
        return legalMoves.get(0);
    }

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
     * Gets legalMoves and current highest card of the leading suit in the pile .
     * Returns the card that won't take the trick with penalty points if possible.
     * If there is a high "sequence" it randomly selects a card from it.
     *
     * @param highest highest card in the leading suit
     * @param leadingSuit leading suit
     * @param legalMoves possibilities
     * @return highest card that won't take the trick
     */
//    private Card highestLowerThan(Card highest, CardSuit leadingSuit, List<Card> legalMoves) {
//        List<Card> possibilities = new ArrayList<>();
//        if(highest.equals(new Card(leadingSuit, CardRank.ACE))){
//            for(byte i = CardRank.KING.getValue(); i > 1; i--) {
//                for (Card c : legalMoves) {
//                    if(c.getRank().getValue() == i) {
//                        possibilities.add(c);
//                    }
//                }
//            }
//        }
//        else{
//            for(byte i = highest.getRank().getValue(); i > 1; i--) {
//                for (Card c : legalMoves) {
//                    if(c.getRank().getValue() == i) {
//                        possibilities.add(c);
//                    }
//                }
//            }
//        }
//        if (possibilities.size() == 1) {
//            return possibilities.getFirst();
//        }
//        if(possibilities.isEmpty()){
//            return null;
//        }
//        List<Card> sequence = new ArrayList<>();
//        Card prev = possibilities.getLast();
//        for(int i = possibilities.size() - 1; i > 0; i--) {
//            if(prev.getRank().getValue() - 1 == possibilities.get(i-1).getRank().getValue()) {
//                sequence.add(possibilities.get(i));
//                prev = possibilities.get(i-1);
//            }
//            else break;
//        }
//        if(sequence.size() == 1) {return sequence.get(0);}
//        Random rand = new Random();
//        return sequence.get(rand.nextInt(sequence.size()));
//    }

    /**
     * Gets all the unused cards of a specified suit and returns them sorted from highest to lowest
     * @param game current game state
     * @param desiredSuit suit we filter for and sort
     * @return List<Cards> of desired suit from highest to lowest remaining in the game
     * (this.hand cards are excluded)
     */
    private List<Card> findHighestUnusedCards(Game game, CardSuit desiredSuit) {
        ArrayList<Card> remainingCards = new ArrayList<>();
        for (CardSuit suit : CardSuit.values()) {
            for (CardRank rank : CardRank.values()) {
                remainingCards.add(new Card(suit, rank));
            }
        }
        ArrayList<Card> knownCards = new ArrayList<>(this.getHand());
        for (var l : game.getCardTracker().getPlayedCards().values()){knownCards.addAll(l);}
        remainingCards.removeIf(c -> knownCards.stream().anyMatch(card -> card.equals(c)));
        remainingCards.removeIf(c -> !c.getSuit().equals(desiredSuit));
        Utils.sortCards(remainingCards);
        return remainingCards;
    }


    private Card findHighestHeartPile(Game game, List<Card> legalMoves) {
        Card highestHeart = game.getPile().getFirst();
        for(Card c : game.getPile()) {if(c.equals(new Card(CardSuit.HEARTS, CardRank.ACE))) {return c;}}
        if (highestHeart.equals(new Card(CardSuit.HEARTS, CardRank.ACE))) {
            for (byte i = CardRank.KING.getValue(); i > 1; i--) {
                for (Card c : legalMoves) {
                    if (c.getRank().getValue() == i) {
                        highestHeart = c;
                        break;
                    }
                }
            }
        }
        for (Card c : game.getPile()) {
            if (c.getRank().getValue() > highestHeart.getRank().getValue() && c.getSuit() == CardSuit.HEARTS) {
                highestHeart = c;
            }
        }
        return highestHeart;
    }
}
