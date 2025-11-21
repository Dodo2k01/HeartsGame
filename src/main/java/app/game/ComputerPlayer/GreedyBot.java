package app.game.ComputerPlayer;

import app.game.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class GreedyBot extends Player {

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
            if (followingSuit) {
                //Case 1 - Queen of spades danger
                if (leadingSuit == CardSuit.SPADES) {
                    Card QofS = new Card(CardSuit.SPADES, CardRank.QUEEN);
                    //If I have Queen and someone played AofS or KofS I discard the QofS
                    for (Card h : this.getHand()) {
                        if (h.equals(QofS)) {
                            Card AofS = new Card(CardSuit.SPADES, CardRank.ACE);
                            Card KofS = new Card(CardSuit.SPADES, CardRank.KING);
                            for (Card p : game.getPile()) {
                                if (p.equals(AofS) || p.equals(KofS)) {
                                    return h;
                                }
                            }
                        }
                    }
                    //I discard the highest Spade below the Queen
                    for (byte i = CardRank.JACK.getValue(); i > 1; i--) {
                        for (Card c : this.getHand()) {
                            if (c.getRank().getValue() == i) {
                                return c;
                            }
                        }
                    }
                    //I return King first because someone might have AofS and take QofS instead
                    for (Card c : this.getHand()) {
                        if (c.equals(new Card(CardSuit.SPADES, CardRank.KING))) return c;
                    }
                    //I can only return AofS, and it's the only card i have
                    return legalMoves.get(0);
                }
                //CASE 2
                if (leadingSuit == CardSuit.HEARTS) {
                    if (game.getPile().size() == game.getPlayers().length - 1) { //this means I'm the last player to move
                        Card highestHeart = game.getPile().get(0);
                        if (highestHeart.equals(new Card(CardSuit.HEARTS, CardRank.ACE))) {
                            for (byte i = CardRank.KING.getValue(); i > 1; i--) {
                                for (Card c : legalMoves) {
                                    if (c.getRank().getValue() == i) {
                                        return c;
                                    }
                                }
                            }
                        }
                        for (Card c : game.getPile()) {
                            if (c.getRank().getValue() > highestHeart.getRank().getValue() && c.getSuit() == CardSuit.HEARTS) {
                                highestHeart = c;
                            }
                        }
                        for (byte i = highestHeart.getRank().getValue(); i > 1; i--) {
                            for (Card c : legalMoves) {
                                if (c.getRank().getValue() == i) {
                                    return c;
                                }
                            }
                        }
                        return legalMoves.get(0);
                    }
                    //There are some players playing after me
                    Player[] players = game.getPlayers();
                    int n = players.length;
                    int myIdx = (game.getFirstPlayerOffset() + game.getPile().size()) % n;
                    int remainingPlayers = game.getPlayers().length - game.getPile().size() - 1;
                    List<Player> playersToMove = new ArrayList<>();
                    for(int i = 1; i <= remainingPlayers; i++) {
                        playersToMove.add(players[(myIdx+i) % n]);
                    }

                }
                // 0 1 2 3
                // 3 0 1 2
                // 2 3 0 1
                // 1 2 3 0
            }



        }
        return null;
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
}
