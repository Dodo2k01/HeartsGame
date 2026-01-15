package app.game;

import java.util.*;

public class UtilsCards {
private static List<CardRank> cardRanksFromAceTo2 = null;
  /**
   * Sorts cards from highest to the lowest. (Ace is a special case not following CardRank ordinal)
   *
   * @param cards cards to sort
   */
  public static void sortCards(List<Card> cards) {
    cards.sort(
        (c1, c2) -> {
          int c1Val = c1.getRank() == CardRank.ACE ? 14 : c1.getRank().getValue();
          int c2Val = c2.getRank() == CardRank.ACE ? 14 : c2.getRank().getValue();
          return Integer.compare(c2Val, c1Val);
        });
  }

  /**
   * Returns the counts of a suits given a list of cards
   *
   * @return Map key = suit, value = count
   */
  public static Map<CardSuit, Integer> suitCounts(List<Card> cards) {
    Map<CardSuit, Integer> suitCounts = new HashMap<>();
    for (CardSuit s : CardSuit.values()) {
      int count = 0;
      for (Card c : cards) {
        if (c.getSuit().equals(s)) {
          count++;
        }
      }
      if (count == 0) continue;
      suitCounts.put(s, count);
    }
    return suitCounts;
  }

  public static List<CardRank> getCardRanksFromAceTo2() {
    if (cardRanksFromAceTo2 == null) {
      cardRanksFromAceTo2 = new ArrayList<>(CardRank.values().length);
      cardRanksFromAceTo2.add(CardRank.ACE);
      for (int i = CardRank.values().length - 1; i >= 1; i--) {
        cardRanksFromAceTo2.add(CardRank.values()[i]);
      }
    }
    return Collections.unmodifiableList(cardRanksFromAceTo2);
  }
}
