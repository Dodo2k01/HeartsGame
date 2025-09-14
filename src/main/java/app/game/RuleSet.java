package app.game;

// TODO: Implement Hearts variants!
public class RuleSet {

  /**
   * Gets the point penalty for a given card. Is applied when a player takes the deck.
   *
   * @param card The card for which to get the penalty
   * @return The penalty
   */
  public int getPenalty(Card card) {
    if (card.getSuit() == CardSuit.SPADES && card.getRank() == CardRank.QUEEN) {
      return 13;
    } else if (card.getSuit() == CardSuit.HEARTS) {
      return 1;
    }
    /*else if(card.getSuit() == CardSuit.SPADES && card.getRank() == CardRank.JACK) {
      return -10;
    }*/
    return 0;
  }
}
