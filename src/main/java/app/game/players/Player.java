package app.game.players;

import app.game.Card;
import app.game.PlayerFactory;
import app.game.state.Game;
import app.game.state.GameSimulation;
import java.util.ArrayList;
import java.util.Random;

public abstract class Player implements Cloneable {
  private PlayerType type;
  private ArrayList<Card> hand;
  private ArrayList<Card> collectedCards;
  private int score = 0;
  private String playerName;
  private int id;
  private static int ID_COUNTER = 0;

  public Player(PlayerType type) {
    this.type = type;
    this.hand = new ArrayList<>();
    this.collectedCards = new ArrayList<>();
    this.id = ++ID_COUNTER;
    this.playerName = "Player " + type.name() + "#" + this.id;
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
    if (o == null) {
      return false;
    }
    if (!(o instanceof Player)) {
      return false;
    }
    Player player = (Player) o;
    return player.id == this.id;
  }


  /**
   * Get player ID.
   *
   * @return ID
   */
  public int getID() {
    return id;
  }

  /**
   * ID is used for equals method thus we need to adjust the clone ID to match the original one.
   *
   * @param id id of a player
   */
  public void setID(int id) {
    this.id = id;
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

  public void setPlayerName(String playerName) {
    this.playerName = playerName;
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

  public void setCollectedCards(ArrayList<Card> collectedCards) {
    this.collectedCards = collectedCards;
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

  public long getHandMask() {
    long mask = 0L;
    for (Card card : this.hand) mask |= (1L << card.toIndex());
    return mask;
  }

  public long getCollectedCardsMask() {
    long mask = 0L;
    for (Card card : this.collectedCards) mask |= (1L << card.toIndex());
    return mask;
  }

  public void setHandFromMask(long mask) {
    this.hand.clear();
    while (mask != 0) {
      int i = Long.numberOfTrailingZeros(mask);
      this.hand.add(Card.getByIndex(i));
      mask &= ~(1L << i);
    }
  }

  public void setCollectedCardsFromMask(long mask) {
    this.collectedCards.clear();
    while (mask != 0) {
      int i = Long.numberOfTrailingZeros(mask);
      this.collectedCards.add(Card.getByIndex(i));
      mask &= ~(1L << i);
    }
  }

  /** Clear collected cards. */
  public void clearCollectedCards() {
    this.collectedCards.clear();
  }

  /**
   * Gives a penalty to the player. MODIFICATION: It allows to give negative penalties in a case of
   * shooting the moon! If a player shoots the moon (collects all 26 penalty points) we reduce his
   * score by those 26 points and give 26 to the other players. Giving negative points is required
   * because we want to calculate the scores "on the go" in the GUI!
   *
   * @param penalty The penalty to give.
   */
  public void givePenalty(int penalty) {
    this.score += penalty;
  }

  /**
   * Sets the score.
   *
   * @param score The score to set.
   */
  public void setScore(int score) {
    this.score = score;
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

  /**
   * For the GUI game a small delay for a smoother experience.
   *
   * @param game game instance to check if the game is a simulation or the original game.
   */
  protected void threadDelay(Game game) {
    if (!(game instanceof GameSimulation)) {
      try {
        Thread.sleep(game.isDiscardPhase() ? 250 : new Random().nextInt(1500, 2000));
      } catch (InterruptedException e) {
        throw new RuntimeException(e);
      }
    }
  }

  public String toString() {
    return this.playerName;
  }

}
