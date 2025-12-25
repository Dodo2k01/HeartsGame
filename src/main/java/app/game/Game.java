package app.game;

import app.game.ComputerPlayer.CardTracker;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.subjects.PublishSubject;

import java.io.IOException;
import java.util.*;

public class Game implements Cloneable {
  protected int roundNumber = 0;
  protected int trickNumber = 0;
  protected int firstPlayerOffset = 0;
  protected boolean discardPhase = false;
  protected boolean heartsBroken = false;
  protected boolean stop = false;
  protected Player[] players;
  protected ArrayList<Card> pile = new ArrayList<>();
  protected CardTracker cardTracker = new CardTracker();
  protected RuleSet ruleSet = new RuleSet();
  protected final PublishSubject<GameEvent> eventsSubject = PublishSubject.create();

  public Game(Player[] players) {
    if (players.length < 2) {
      throw new IllegalArgumentException("There must be at least 2 players to play the game.");
    }
    this.players = players;
  }

  //TODO there is a critical but with player access in card tracker. I clone the card tracker
  // with the old players but then query them with the old ones. To solve this it's good to
  // use playerID in the Maps instead
  @Override
  public Game clone() throws CloneNotSupportedException {
    Game copy = (Game) super.clone();
    copy.cardTracker = this.cardTracker.clone();
    for (int i = 0; i < this.players.length; i++) {
      copy.players[i] = this.players[i].clone();
    }
    copy.pile = new ArrayList<>(this.pile);
    return copy;
  }

  public boolean isStop(){return this.stop;}

  /**
   * For simulation set-up purposes. Replaces the human players with Computer players
   * to simulate possible moves
   * @param idx index of a human player
   * @param player Computer player I want to replace the human player with
   */
  public void setPlayer(int idx, Player player) {
    this.players[idx] = player;
  }


  public void setRoundNumber(int roundNumber) {
    this.roundNumber = roundNumber;
  }

  public void setTrickNumber(int trickNumber) {this.trickNumber = trickNumber;}

  public void setFirstPlayerOffset(int firstPlayerOffset) {this.firstPlayerOffset = firstPlayerOffset;}

  public void setDiscardPhase(boolean discardPhase) {this.discardPhase = discardPhase;}

  public void setHeartsBroken(boolean heartsBroken) {this.heartsBroken = heartsBroken;}

  /**
   * Returns an Observable stream of {@link GameEvent} representing state changes in the game.
   * Subscribers will receive future events emitted by this game instance.
   */
  public Observable<GameEvent> events() {
    return eventsSubject.hide();
  }

  /**
   * Emits the event to the GUI.
   */
  protected void emitEvent(GameEvent event) {
    this.eventsSubject.onNext(event);
  }
  /**
   * Get the playedCards and voidSuits of each player
   *
   * @return Card Tracker
   */
  public CardTracker getCardTracker() {return this.cardTracker;}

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
   * Gets whether the discard phase is active.
   *
   * @return Whether the discard phase is active.
   */
  public boolean isDiscardPhase() {
    return this.discardPhase;
  }

  /**
   * Gets what's the first player offset.
   *
   * @return the offset of the player that is supposed to lead the trick.
   * To access the first player to lead call:
   * Player playerLeading = this.players[this.firstPlayerOffset % this.players.length]
   */
  public int getFirstPlayerOffset() {
    return this.firstPlayerOffset;
  }

  /**
   * Gets whether the hearts have been broken.
   *
   * @return Whether the hearts have been broken.
   */
  public boolean getHeartsBroken() {
    return this.heartsBroken;
  }

  /**
   * Gets the rule set of the game.
   *
   * @return The rule set of the game.
   */
  public RuleSet getRuleSet() {
    return this.ruleSet;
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

    List<Card> specialCards =
        List.of(
            // new Card(CardSuit.CLUBS, CardRank.TWO),
            new Card(CardSuit.DIAMONDS, CardRank.TWO),
            new Card(CardSuit.CLUBS, CardRank.THREE),
            new Card(CardSuit.DIAMONDS, CardRank.THREE),
            new Card(CardSuit.CLUBS, CardRank.FOUR),
            new Card(CardSuit.DIAMONDS, CardRank.FOUR),
            new Card(CardSuit.CLUBS, CardRank.FIVE));

    // Removes unimportant cards if we cannot distribute them evenly
    while (deck.size() % this.players.length != 0) {
      for (Card card : deck) {
        if (!specialCards.get(deck.size() % specialCards.size()).equals(card)) continue;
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
    emitEvent(new GameEvent.DeckDistributed(cardsPerPlayer));
  }

  /** Plays a trick of hearts. */
  public void playTrick() {
    this.pile.clear();
    if (this.trickNumber == 0) findPlayerWith2ofC();

    emitEvent(new GameEvent.TrickStarted(this.roundNumber, this.trickNumber, this.firstPlayerOffset));

    // Play the trick
    for (int i = 0; i < this.players.length; i++) {
      Player player = this.players[(this.firstPlayerOffset + i) % this.players.length];
      emitEvent(new GameEvent.PlayerTurnStarted(
              player, (this.firstPlayerOffset + i) % this.players.length));
      playCard(player);
    }
    determineTrickWinner(this.pile.getFirst().getSuit());
  }

  protected void playCard(Player player){
    Card playedCard = player.playTurn(this);
    if (playedCard == null || !this.ruleSet.canPlayCard(this, player, playedCard)) {
      throw new IllegalStateException(
              "The player tried to play a card that they do not have or that they cannot play.");
    }
    updateTurn(player, playedCard);
  }

  protected void updateTurn(Player player, Card playedCard){
    player.removeCard(playedCard);
    this.pile.add(playedCard);
    this.cardTracker.updateCard(player, playedCard);
    this.cardTracker.updateVoidSuit(player, this.players, playedCard, this.pile.getFirst().getSuit());
    if (playedCard.getSuit() == CardSuit.HEARTS) {
      this.heartsBroken = true;
    }
    emitEvent(new GameEvent.CardPlayed(player, playedCard, this.roundNumber, this.trickNumber));
  }

  protected void findPlayerWith2ofC() {
    // For the first trick, the player with a two of clubs
    Card twoOfClubs = new Card(CardSuit.CLUBS, CardRank.TWO);
    for (int i = 0; i < this.players.length; i++) {
      if (this.players[i].hasCard(twoOfClubs)) {
        this.firstPlayerOffset = i;
        break;
      }
    }
  }

  protected void determineTrickWinner(CardSuit leadSuit) {
    // Gets the player who played the highest card of that suit
    int highestValue = 0;
    int winnerIndex = 0;
    for (int i = 0; i < this.pile.size(); i++) {
      Card card = this.pile.get(i);
      if (card.getSuit() != leadSuit) continue;
      byte value = card.getRank() == CardRank.ACE ? 14 : card.getRank().getValue();
      if (value <= highestValue) continue;
      highestValue = value;
      winnerIndex = (firstPlayerOffset + i) % this.players.length;
    }

    // Give penalty to the winner of the trick
    this.players[winnerIndex].getCollectedCards().addAll(this.pile);

    int penaltyPoints = this.pile.stream().mapToInt(this.ruleSet::getPenalty).sum();
    if (penaltyPoints != 0) {
      this.players[winnerIndex].givePenalty(penaltyPoints);
    }

    // The winner of the trick is the one to begin in the next trick
    this.firstPlayerOffset = winnerIndex;
    emitEvent(
            new GameEvent.TrickEnded(
                    winnerIndex,
                    penaltyPoints,
                    List.copyOf(this.pile),
                    this.roundNumber,
                    this.trickNumber));
  }

  /** Plays a round of hearts. */
  public void playRound() {
    resetForNewRound();
    performDiscardPhase();
    emitEvent(new GameEvent.RoundStarted(this.roundNumber));
    while (!this.stop) {
      this.playTrick();
      if (this.players[0].getHand().isEmpty()) {
        break;
      }
      this.trickNumber++;
    }
    emitEvent(new GameEvent.RoundEnded(this.roundNumber));
  }

  public void resetForNewRound() {
    this.trickNumber = 0;
    this.heartsBroken = false;
    this.cardTracker.clear();
    for (Player p : this.players) this.cardTracker.update(p);

    if(Arrays.stream(this.players).allMatch(player -> player.getHand().isEmpty())) {
      this.distributeDeck();
    }
    else {
      throw new IllegalStateException("Starting a round with a non empty hand");
    }
  }
  public void performDiscardPhase() {
    this.discardPhase = true;
    emitEvent(new GameEvent.DiscardStarted(this.roundNumber));
    // Get the discards
    ArrayList<ArrayList<Card>> discards = new ArrayList<>();
    for (Player player : this.players) {
      emitEvent(new GameEvent.DiscardingStarted(player));
      ArrayList<Card> playerDiscards = new ArrayList<>();
      for (int x = 0; x < 3; x++) {
        if (this.stop) return;
        Card card = player.playTurn(this);
        if (!player.hasCard(card))
          throw new IllegalStateException(
                  "The player tried to discard a card that they do not have.");
        player.removeCard(card);
        playerDiscards.add(card);
        emitEvent(new GameEvent.CardDiscarded(player, card));
      }
      discards.add(playerDiscards);
      emitEvent(new GameEvent.DiscardingEnded(player));
    }

    // Pass the discards to the next player
    for (int i = 0; i < this.players.length; i++) {
      this.players[(i + 1) % this.players.length].addCards(discards.get(i));
    }

    emitEvent(new GameEvent.DiscardEnded(this.roundNumber));
    this.discardPhase = false;
  }

  /** Plays a game of cards. */
  public void playGame() {
    this.roundNumber = 0;
    emitEvent(new GameEvent.GameStarted());
    while (true) {
      this.playRound();
      applyPenaltiesResetCards();
      if (this.ruleSet.isGameOver(this)) {
        int[] scores = new int[this.players.length];
        for (int i = 0; i < this.players.length; i++) {
          scores[i] = this.players[i].getScore();
        }
        emitEvent(new GameEvent.GameEnded(this.roundNumber, scores));
        break;
      }

      this.roundNumber++;
    }
  }
  public void applyPenaltiesResetCards(){
    // Apply penalties at the end of the round
    for (Player player : this.players) {
      player.givePenalty(this.ruleSet.getPenalty(this, player));
    }

    // Reset collected cards
    for (Player player : this.players) {
      player.clearCollectedCards();
    }
  }

  @Override
  public String toString() {
    StringBuilder str = new StringBuilder();
      for (Player player : this.players) {
          str.append(player.toString()).append(" ");
          str.append(player.getID()).append(" ");
          str.append(player.getScore()).append(" ");
          str.append(player.getHand()).append("\n");
      }
    str.append("\n");
    str.append("Round num: ").append(this.roundNumber).append("\n");
    str.append("Trick num: ").append(this.trickNumber).append("\n");
    str.append("Pile: ").append(this.pile).append("\n");
    str.append(this.cardTracker.toString()).append("\n");
    return str.toString();
  }

  /** Stops the game. */
  public void stop() {
    this.stop = true;
  }
}
