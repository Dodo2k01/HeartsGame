package app.game;

import app.game.players.Player;
import app.game.state.Game;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

// TODO: Implement Hearts variants!
public class RuleSet {

  /**
   * Gets the point penalty for a given card. Is applied when a player takes the deck.
   *
   * @param card The card for which to get the penalty
   * @return The penalty
   */
  public int getPenalty(Card card) {
    if (card.equals(Card.get(CardSuit.SPADES, CardRank.QUEEN))) {
      return 13;
    } else if (card.getSuit() == CardSuit.HEARTS) {
      return 1;
    }
    return 0;
  }

  private boolean hasCardMatching(Player player, Predicate<Card> predicate) {
    for (Card card : player.getHand()) {
      if (predicate.test(card)) {
        return true;
      }
    }
    return false;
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
    if (game.isDiscardPhase() && player.hasCard(card)) {
      return true;
    }
    if (!player.hasCard(card)) {
      return false;
    }

    Card twoOfClubs = Card.get(CardSuit.CLUBS, CardRank.TWO);
    ArrayList<Card> pile = game.getPile();

    // Special rules at the beginning of the round
    if (game.getPile().isEmpty()) {
      if (game.getTrickNumber() == 0) {
        return card.equals(twoOfClubs);
      }
      if (card.getSuit() == CardSuit.HEARTS){
        return game.getHeartsBroken()
                || !this.hasCardMatching(player, c -> c.getSuit() != CardSuit.HEARTS);
      }
      return true;
    }

    // Edge case: Players may not place hearts or queen of spades on the very first trick, unless
    // forced to
    if (this.getPenalty(card) > 0 && game.getTrickNumber() == 0) {
      return !this.hasCardMatching(player, c -> this.getPenalty(c) <= 0);
    }

    boolean isSameSuit = card.getSuit() == pile.get(0).getSuit();
    boolean noMatchingCard = !this.hasCardMatching(player, c -> c.getSuit() == pile.get(0).getSuit());
    // Players must follow suit whenever possible
    boolean canPlay = isSameSuit
            || noMatchingCard;
    return canPlay;
  }

  public List<Card> getLegalMoves(Game game, Player playerToMove) {
    if (playerToMove == null) {
      throw new IllegalStateException("Player " + playerToMove + " doesn't exist in the game");
    }
    if (!playerToMove.equals(game.getCurrentPlayerToMove())){
      throw new IllegalStateException("Player " + playerToMove + " is not the one that should be moving!");
    }
    List<Card> fullHand = new ArrayList<>(playerToMove.getHand());
    List<Card> legalMoves = new ArrayList<>(playerToMove.getHand());
    legalMoves.removeIf(card -> !this.canPlayCard(game, playerToMove, card));
    // --- DEBUGGING BLOCK ---
    // Only print if we found NO legal moves, but we HAVE cards in hand
    if (legalMoves.isEmpty() && !fullHand.isEmpty()) {
      System.err.println("!!! CRITICAL: No legal moves found for " + playerToMove.getPlayerName() + " !!!");
      System.err.println("Hand: " + fullHand);
      System.err.println("Trick #: " + game.getTrickNumber());
      System.err.println("Pile: " + game.getPile());

      if (!game.getPile().isEmpty()) {
        System.err.println("Lead Suit: " + game.getPile().get(0).getSuit());
      }

      // Now replay the logic with prints ONLY for this crash
      System.err.println("--- REPLAYING LOGIC ---");
      for (Card c : fullHand) {
        System.err.println("Testing Card: " + c);
        boolean debugRes = debugCanPlayCard(game, playerToMove, c); // Call the debug helper
        System.err.println("Result: " + debugRes);
      }
      System.err.println("-----------------------");

      // Optional: Fail hard so you don't miss it
      throw new IllegalStateException("Simulated player has no legal moves!");
    }
    return legalMoves;
  }

  // A helper method that copies canPlayCard logic but with prints
  // Copy-paste your canPlayCard code here and ADD prints back
  private boolean debugCanPlayCard(Game game, Player player, Card card) {
    System.err.println("  > Checking card: " + card);

    if (game.isDiscardPhase() && player.hasCard(card)) return true;
    if (!player.hasCard(card)) {
      System.err.println("  > FAIL: Player doesn't have card");
      return false;
    }

    ArrayList<Card> pile = game.getPile();
    if (pile.isEmpty()) {
      System.err.println("  > Pile is empty");
      if (game.getTrickNumber() == 0) {
        boolean res = card.equals(Card.get(CardSuit.CLUBS, CardRank.TWO));
        System.err.println("  > Trick 0, is 2 of Clubs? " + res);
        return res;
      }
      if (card.getSuit() == CardSuit.HEARTS) {
        boolean broken = game.getHeartsBroken();
        boolean onlyHearts = !this.hasCardMatching(player, c -> c.getSuit() != CardSuit.HEARTS);
        System.err.println("  > Hearts lead. Broken: " + broken + ", OnlyHearts: " + onlyHearts);
        return broken || onlyHearts;
      }
      return true;
    }

    // Edge case: Trick 0 points
    if (this.getPenalty(card) > 0 && game.getTrickNumber() == 0) {
      boolean safe = !this.hasCardMatching(player, c -> this.getPenalty(c) <= 0);
      System.err.println("  > Trick 0 Penalty Card. Has Safe Cards? " + !safe);
      if (!safe) return false;
    }

    boolean suitMatch = card.getSuit() == pile.get(0).getSuit();
    boolean voidSuit = !this.hasCardMatching(player, c -> c.getSuit() == pile.get(0).getSuit());

    System.err.println("  > Suit Match: " + suitMatch);
    System.err.println("  > Void in Suit: " + voidSuit);

    return suitMatch || voidSuit;
  }

  public int sumPenalties(Player player) {
    int penalties = 0;
    for (Card c : player.getCollectedCards()) penalties += getPenalty(c);
    return penalties;
  }

  /** Checks if the game is over */
  public boolean isGameOver(Game game) {
    // If any player has 100 or more points, the game is over
    return Arrays.stream(game.getPlayers()).anyMatch(p -> p.getScore() >= 100);
  }

  public final ArrayList<Card> moonCards =
      Stream.concat(
              IntStream.rangeClosed(1, 13)
                  .mapToObj(i -> Card.get(CardSuit.HEARTS, CardRank.getCardRank((byte) i))),
              Stream.of(Card.get(CardSuit.SPADES, CardRank.QUEEN)))
          .collect(Collectors.toCollection(ArrayList::new));

  /**
   * Get the penalty for a player at the end of a round
   *
   * @param game The game
   * @param player The player to apply penalties to
   */
  public int getPenalty(Game game, Player player) {
    Player shotTheMoonPlayer = null;

    for (Player p : game.getPlayers()) {
      int penalty = sumPenalties(p);
      if (penalty == 26) {
        shotTheMoonPlayer = p;
        break;
      }
    }
    // if a player successfully shoots the moon (earns all 26 points) we take those points from him,
    // for the rest of the players we add the points to their penalty point sums
    if (shotTheMoonPlayer != null) {
      if (!shotTheMoonPlayer.equals(player)) {
        return 26;
      } else return -26;
    } else return 0;
  }
}
