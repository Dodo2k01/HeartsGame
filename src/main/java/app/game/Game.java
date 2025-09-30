package app.game;

import java.util.ArrayList;
import java.util.Collections;

public class Game {
  private int roundNumber = 0;
  private int trickNumber = 0;
  private int firstPlayerOffset = 0;
  private boolean heartsBroken = false;
  private Player[] players;
  private ArrayList<Card> pile = new ArrayList<>();
  private RuleSet ruleSet = new RuleSet();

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

  /**
   * Gets the current round number.
   *
   * @return The current round number.
   */
  public int getRoundNumber() {
    return this.roundNumber;
  }

  /**
   * Gets the current trick number.
   *
   * @return The current trick number.
   */
  public int getTrickNumber() {
    return this.trickNumber;
  }

  /**
   * Gets whether the hearts have been broken.
   *
   * @return Whether the hearts have been broken.
   */
  public boolean hasHeartsBroken() {
    return this.heartsBroken;
  }

  /** Distributes a deck of cards to the players. */
  public void distributeDeck() {
    ArrayList<Card> deck = new ArrayList<>();
    for (CardSuit suit : CardSuit.values()) {
      for (CardRank rank : CardRank.values()) {
        deck.add(new Card(suit, rank));
      }
    }

    Collections.shuffle(deck);

    // Removes unimportant cards if we cannot distribute them evenly
    while (deck.size() % this.players.length != 0) {
      for (Card card : deck) {
        if (this.ruleSet.getPenalty(card) != 0) continue;
        deck.remove(card);
        break;
      }
    }

    int cardsPerPlayer = deck.size() / this.players.length;
    for (int i = 0; i < this.players.length; i++) {
      for (int j = 0; j < cardsPerPlayer; j++) {
        this.players[i].addCard(deck.remove(0));
      }
    }
  }

  /** Plays a trick of hearts. */
  public void playTrick() {
    if (this.trickNumber == 0) {
      // For the first trick, the player with a two of clubs
      Card twoOfClubs = new Card(CardSuit.CLUBS, CardRank.TWO);
      for (int i = 0; i < this.players.length; i++) {
        if (this.players[i].hasCard(twoOfClubs)) {
          this.firstPlayerOffset = i;
          break;
        }
      }
    }

    // Play the trick
    for (int i = 0; i < this.players.length; i++) {
      Player player = this.players[(this.firstPlayerOffset + i) % this.players.length];
      Card playedCard = player.playTurn(this);

      if (playedCard == null || !this.ruleSet.canPlayCard(this, player, playedCard)) {
        throw new IllegalStateException("The player tried to play a card that they do not have.");
      }

      player.removeCard(playedCard);
      this.pile.add(playedCard);
    }

    // First card determines the suit of the trick
    CardSuit suit = this.pile.get(0).getSuit();

    // Gets the player who played the highest card of that suit
    int highestValue = 0;
    int winnerIndex = 0;
    for (int i = 0; i < this.pile.size(); i++) {
      Card card = this.pile.get(i);
      if (card.getSuit() != suit) continue;
      if (card.getRank().getValue() <= highestValue) continue;
      highestValue = card.getRank().getValue();
      winnerIndex = (firstPlayerOffset + i) % this.players.length;
    }

    // Give penalty to the winner of the trick
    for (Card card : this.pile) {
      this.players[winnerIndex].givePenalty(this.ruleSet.getPenalty(card));
    }

    // The winner of the trick is the one to begin in the next trick
    this.firstPlayerOffset = winnerIndex;
  }

  /** Plays a round of hearts. */
  public void playRound() {
    this.trickNumber = 0;
    this.heartsBroken = false;
    this.distributeDeck();
    while (true) {
      this.playTrick();
      if (this.players[0].getHand().isEmpty() || !this.ruleSet.isGameOver(this)) {
        break;
      }

      this.trickNumber++;
    }
  }

  /** Plays a game of cards. */
  public void playGame() {
    this.roundNumber = 0;
    while (true) {
      this.playRound();

      // Apply penalties at the end of the round
      for (Player player : this.players) {
        player.givePenalty(this.ruleSet.getPenalty(this, player));
      }

      // Reset collected cards
      for (Player player : this.players) {
        player.clearCollectedCards();
      }

      if (this.ruleSet.isGameOver(this)) {
        break;
      }

      this.roundNumber++;
    }
  }
}
