package app.game;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.Predicate;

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

  private boolean hasCardMatching(Player player, Predicate<Card> predicate) {
    return player.getHand().stream().anyMatch(predicate);
  }

  /**
   * Checks if a card can be played given the current state.
   *
   * @param game The game state
   * @param player The player who is playing the card
   * @param card The card to check
   * @return True if the card can be played, false otherwise
   */
  public boolean canPlayCard(Game game, Player player, Card card) {
    Card twoOfClubs = new Card(CardSuit.CLUBS, CardRank.TWO);
    ArrayList<Card> pile = game.getPile();

    if (!player.hasCard(card)) return false;

    // Special rules at the beginning of the round
    if (game.getPile().isEmpty()) {
      if (game.getRoundNumber() == 0) return card.equals(twoOfClubs);
      if (card.getSuit() == CardSuit.HEARTS)
        return game.hasHeartsBroken()
            || !this.hasCardMatching(player, c -> c.getSuit() != CardSuit.HEARTS);
      return true;
    }

    // Edge case: Players may not place hearts or queen of spades on the very first round, unless
    // forced to
    if (this.getPenalty(card) > 0 && game.getRoundNumber() == 0) {
      return !this.hasCardMatching(player, c -> this.getPenalty(c) <= 0);
    }

    // Players must follow suit whenever possible
    return card.getSuit() == pile.get(0).getSuit()
        || !this.hasCardMatching(player, c -> c.getSuit() == pile.get(0).getSuit());
  }

  /** Checks if the game is over */
  public boolean isGameOver(Game game) {
    // If any player has 100 or more points, the game is over
    return Arrays.stream(game.getPlayers()).anyMatch(p -> p.getScore() >= 100);
  }
}
