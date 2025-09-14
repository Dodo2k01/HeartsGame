package app.game;

import java.util.ArrayList;

public class Game {
  private Player[] players;
  private ArrayList<Card> pile = new ArrayList<>();

  public Game(Player[] players) {
    if (players.length < 2) {
      throw new IllegalArgumentException("There must be at least 2 players to play the game.");
    }
    this.players = players;
  }

  /**
   * Get the list of players playing the game.
   *
   * @return The list of players playing the game.
   */
  public Player[] getPlayers() {
    return this.players;
  }

  /**
   * Get the pile of cards on the table, with the last element being the most recent (top) card.
   *
   * @return The pile of cards.
   */
  public ArrayList<Card> getPile() {
    return this.pile;
  }

  /** Plays a round of hearts. */
  public void playRound() {
    for (Player player : this.players) {
      Card playedCard = player.playTurn(this);
      player.removeCard(playedCard);
      pile.add(playedCard);
    }

    // First card determines the suit of the round
    CardSuit suit = pile.get(0).getSuit();
  }
}
