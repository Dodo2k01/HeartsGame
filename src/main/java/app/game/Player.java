package app.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Player implements Cloneable {
  private PlayerType type;
  private ArrayList<Card> hand;
  private ArrayList<Card> collectedCards;
  private int score = 0;
  private String playerName;
  private static int ID = 0;

  public Player(PlayerType type) {
    this.type = type;
    this.hand = new ArrayList<>();
    this.collectedCards = new ArrayList<>();
    this.playerName = "Player " + type.name() + "#" + ID++;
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
   * Gets the player name.
   *
   * @return player name.
   */
  public String getPlayerName() {
    return this.playerName;
  }

  /**
   * Gets the hand of the player (the cards in the player's hand).
   *
   * @return The hand of the player.
   */
  public List<Card> getHand() {
    return Collections.unmodifiableList(this.hand);
  }

  /**
   * Gets the collected cards of the player (the cards in the player's collected cards).
   *
   * @return The collected cards of the player.
   */
  public List<Card> getCollectedCards() {
    return Collections.unmodifiableList(this.collectedCards);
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
  public void addCards(List<Card> cards) {
    this.hand.addAll(cards);
  }

  /**
   * Adds a list of cards to the player's collected cards.
   *
   * @param cards The list of cards to add.
   */
  public void addCollectedCards(List<Card> cards) {
    this.collectedCards.addAll(cards);
  }

  /**
   * Removes a card from the player's hand.
   *
   * @param card The card to remove.
   */
  public void removeCard(Card card) {
    this.hand.remove(card);
  }

  /** Clears the player's hand. */
  public void clearHand() {
    this.hand.clear();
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

  /** Clear collected cards. */
  public void clearCollectedCards() {
    this.collectedCards.clear();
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

  /**
   * Gets the score of the player.
   *
   * @return The score of the player.
   */
  public int getScore() {
    return this.score;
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

  @Override
  public Player clone() {
    try {
      Player cloned = (Player) super.clone();

      cloned.hand = new ArrayList<>();
      for (Card card : this.hand) {
        cloned.hand.add(card.clone());
      }

      cloned.collectedCards = new ArrayList<>();
      for (Card card : this.collectedCards) {
        cloned.collectedCards.add(card.clone());
      }
      return cloned;
    } catch (CloneNotSupportedException e) {
      throw new RuntimeException(e);
    }
  }
}
