package app.game;

import app.game.GameState.Game;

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
    if (game.isDiscardPhase() && player.hasCard(card)) {return true;}
    Card twoOfClubs = Card.get(CardSuit.CLUBS, CardRank.TWO);
    ArrayList<Card> pile = game.getPile();

    if (!player.hasCard(card)) return false;

    // Special rules at the beginning of the round
    if (game.getPile().isEmpty()) {
      if (game.getTrickNumber() == 0) return card.equals(twoOfClubs);
      if (card.getSuit() == CardSuit.HEARTS)
        return game.getHeartsBroken()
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

  public List<Card> getLegalMoves(Game game, Player playerToMove){
    Player player = null;
    for (Player p : game.getPlayers()) {if (p.equals(playerToMove)) {player = p;}}
    if (player == null) {throw new IllegalStateException("Player " + playerToMove + " doesn't exist in the game");}
    List<Card> legalMoves = new ArrayList<>(player.getHand());
    legalMoves.removeIf(card -> !this.canPlayCard(game, playerToMove, card));
    return legalMoves;
  }

  /** Checks if the game is over */
  public boolean isGameOver(Game game) {
    // If any player has 100 or more points, the game is over
    return Arrays.stream(game.getPlayers()).anyMatch(p -> p.getScore() >= 100);
  }

  private ArrayList<Card> moonCards =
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
      boolean shotTheMoon = this.moonCards.stream().allMatch(p.getCollectedCards()::contains);
      if (shotTheMoon) {
        shotTheMoonPlayer = p;
      }
    }
    // if a player successfully shoots the moon (earns all 26 points) we take those points from him,
    // for the rest of the players we add the points to their penalty point sums
    if (shotTheMoonPlayer != null) {
      if (!shotTheMoonPlayer.equals(player)) {
        return 26;
      }
      return -26;
    }
    else {
      //Since we add the points after each trick we don't add any more points if there is no shootTheMoonPlayer
      return 0;
     // return player.getCollectedCards().stream().mapToInt(this::getPenalty).sum();
    }
  }

}
