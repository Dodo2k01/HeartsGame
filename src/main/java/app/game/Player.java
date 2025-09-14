package app.game;

import java.util.ArrayList;

public abstract class Player {
  private PlayerType type;
  private ArrayList<Card> hand;
  private int score = 0;

  public Player(PlayerType type) {
    this.type = type;
    this.hand = new ArrayList<>();
  }

  /**
   * Gets the type of player.
   *
   * @return The type of player.
   */
  public PlayerType getType() {
    return this.type;
  }

  /**
   * Gets the hand of the player (the cards in the player's hand).
   *
   * @return The hand of the player.
   */
  public ArrayList<Card> getHand() {
    return this.hand;
  }

  /**
   * Adds a card to the player's hand.
   *
   * @param card The card to add.
   */
  public void addCard(Card card) {
    this.hand.add(card);
  }

  /**
   * Adds a list of cards to the player's hand.
   *
   * @param cards The list of cards to add.
   */
  public void addCards(ArrayList<Card> cards) {
    this.hand.addAll(cards);
  }

  /**
   * Removes a card from the player's hand.
   *
   * @param card The card to remove.
   */
  public void removeCard(Card card) {
    if (!this.hand.remove(card)) {
      throw new IllegalStateException("The player tried to remove a card that they do not have.");
    }
    ;
  }

  /**
   * Checks if the player has a card in their hand.
   *
   * @param card The card to check for.
   * @return True if the player has the card, false otherwise.
   */
  public boolean hasCard(Card card) {
    return this.hand.contains(card);
  }

  /**
   * Gives a penalty to the player.
   *
   * @param penalty The penalty to give.
   * @return
   */
  public void givePenalty(int penalty) {
    this.score = Math.max(0, this.score + penalty);
  }

  /** Resets the player's score. */
  public void resetScore() {
    this.score = 0;
  }

  /**
   * Plays a turn.
   *
   * @param game The game.
   * @return The card played.
   */
  public abstract Card playTurn(Game game);
}
