package app.game;

import app.game.Game.Game;

import java.util.ArrayList;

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
    this.playerName = "Player " + type.name() + "#" + ++ID;
  }

  @Override
  public Player clone() throws CloneNotSupportedException {
    Player copy = (Player) super.clone();
    copy.hand = new ArrayList<>(this.hand);
    copy.collectedCards = new ArrayList<>(this.collectedCards);
    return copy;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Player player = (Player) o;
    return this.playerName.equals(player.getPlayerName());
  }

  /**
   * Get player ID.
   *
   * @return ID
   */
  public int getID(){
    return ID;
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
  public ArrayList<Card> getHand() {
    return this.hand;
  }

  public void setHand(ArrayList<Card> hand) {
    this.hand = hand;
  }

  /**
   * Gets the collected cards of the player (the cards in the player's collected cards).
   *
   * @return The collected cards of the player.
   */
  public ArrayList<Card> getCollectedCards() {
    return this.collectedCards;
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
    this.hand.remove(card);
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
}
