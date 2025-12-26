package app.game;

import java.util.*;

public class UtilsCards {
    /**
     * Sorts cards from highest to the lowest.
     * (Ace is a special case not following CardRank ordinal)
     *
     * @param cards
     */
    public static void sortCards(List<Card> cards) {
        cards.sort((c1, c2) -> {
            int c1Val = c1.getRank()==CardRank.ACE ? 14 : c1.getRank().getValue();
            int c2Val = c2.getRank()==CardRank.ACE ? 14 : c2.getRank().getValue();
            return Integer.compare(c2Val, c1Val);
        });
    }

    public static List<Card> getFullDeck(){
        ArrayList<Card> deck = new ArrayList<>();
        for (CardSuit suit : CardSuit.values()) {
            for (CardRank rank : CardRank.values()) {
                deck.add(new Card(suit, rank));
            }
        }
        return deck;
    }
}
