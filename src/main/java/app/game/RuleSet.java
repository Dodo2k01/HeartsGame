package app.game;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class RuleSet {

  private static final int MAX_SCORE = 100;
  private static final int QUEEN_OF_SPADES_PENALTY = 13;
  private static final int HEART_PENALTY = 1;
  private static final int MOON_SHOOT_PENALTY = 26;

  private static final List<Card> MOON_CARDS =
      Collections.unmodifiableList(
          Stream.concat(
                  IntStream.rangeClosed(1, 13)
                      .mapToObj(i -> new Card(CardSuit.HEARTS, CardRank.getCardRank((byte) i))),
                  Stream.of(new Card(CardSuit.SPADES, CardRank.QUEEN)))
              .collect(Collectors.toList()));

  /**
   * Gets the point penalty for a given card. Is applied when a player takes the deck.
   *
   * @param card The card for which to get the penalty
   * @return The penalty
   */
  public int getPenalty(Card card) {
    if (card.getSuit() == CardSuit.SPADES && card.getRank() == CardRank.QUEEN) {
      return QUEEN_OF_SPADES_PENALTY;
    } else if (card.getSuit() == CardSuit.HEARTS) {
      return HEART_PENALTY;
    }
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
      if (game.getTrickNumber() == 0) return card.equals(twoOfClubs);
      if (card.getSuit() == CardSuit.HEARTS)
        return game.hasHeartsBroken()
            || !this.hasCardMatching(player, c -> c.getSuit() != CardSuit.HEARTS);
      return true;
    }

    // Edge case: Players may not place hearts or queen of spades on the very first trick, unless
    // forced to
    if (this.getPenalty(card) > 0 && game.getTrickNumber() == 0) {
      return !this.hasCardMatching(player, c -> this.getPenalty(c) <= 0);
    }

    // Players must follow suit whenever possible
    return card.getSuit() == pile.get(0).getSuit()
        || !this.hasCardMatching(player, c -> c.getSuit() == pile.get(0).getSuit());
  }

  /** Checks if the game is over */
  public boolean isGameOver(Game game) {
    // If any player has 100 or more points, the game is over
    return Arrays.stream(game.getPlayers()).anyMatch(p -> p.getScore() >= MAX_SCORE);
  }

  /**
   * Get the penalty for a player at the end of a round
   *
   * @param game The game
   * @param player The player to apply penalties to
   */
  public int getPenalty(Game game, Player player) {
    Player shotTheMoonPlayer = null;

    for (Player p : game.getPlayers()) {
      boolean shotTheMoon = MOON_CARDS.stream().allMatch(p.getCollectedCards()::contains);
      if (shotTheMoon) {
        shotTheMoonPlayer = p;
        break;
      }
    }

    if (shotTheMoonPlayer != null) {
      if (shotTheMoonPlayer != player) {
        return MOON_SHOOT_PENALTY;
      }
      return 0;
    } else {
      return player.getCollectedCards().stream().mapToInt(this::getPenalty).sum();
    }
  }
}
