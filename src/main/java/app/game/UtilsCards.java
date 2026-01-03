package app.game;

import java.util.*;

public class UtilsCards {

    private static List<Card> masterDeck;

    /**
     * Sorts cards from highest to the lowest.
     * (Ace is a special case not following CardRank ordinal)
     *
     * @param cards cards to sort
     */
    public static void sortCards(List<Card> cards) {
        cards.sort((c1, c2) -> {
            int c1Val = c1.getRank()==CardRank.ACE ? 14 : c1.getRank().getValue();
            int c2Val = c2.getRank()==CardRank.ACE ? 14 : c2.getRank().getValue();
            return Integer.compare(c2Val, c1Val);
        });
    }

    public static List<Card> getFullDeck(){
        if(masterDeck == null){
            List<Card> deck = new ArrayList<>();
            for (CardSuit suit : CardSuit.values()) {
                for (CardRank rank : CardRank.values()) {
                    deck.add(Card.get(suit, rank));
                }
            }
            // Lock the master deck so you don't accidentally delete an Ace later
            masterDeck = Collections.unmodifiableList(deck);
        }
        return new ArrayList<>(masterDeck);
    }

    /**
     * Returns the counts of a suits given a list of cards
     *
     * @return Map key = suit, value = count
     */
    public static Map<CardSuit, Integer> suitCounts(List<Card> cards) {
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
}
