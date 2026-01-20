package app.game.state;

import app.game.*;
import app.game.players.Player;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.subjects.PublishSubject;
import java.util.*;

public class Game implements Cloneable {
  protected int roundNumber = 0;
  protected int trickNumber = 0;
  protected int firstPlayerOffset = 0;
  protected boolean discardPhase = false;
  protected boolean heartsBroken = false;
  protected boolean stop = false;
  protected final Player[] players;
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

  public boolean isStop() {
    return this.stop;
  }

  /**
   * Returns an Observable stream of {@link GameEvent} representing state changes in the game.
   * Subscribers will receive future events emitted by this game instance.
   */
  public Observable<GameEvent> events() {
    return eventsSubject.hide();
  }

  /** Emits the event to the GUI. */
  protected void emitEvent(GameEvent event) {
    this.eventsSubject.onNext(event);
  }

  /**
   * Get the playedCards and voidSuits of each player
   *
   * @return Card Tracker
   */
  public CardTracker getCardTracker() {
    return this.cardTracker;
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
   * @return the offset of the player that is supposed to lead the trick. To access the first player
   *     to lead call: Player playerLeading = this.players[this.firstPlayerOffset %
   *     this.players.length]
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

  /**
   * Gets the player that should make the move next
   *
   * @return The player whose turn it is now. If all player made their moves returns null.
   */
  public Player getCurrentPlayerToMove() {
    if (this.pile.size() == this.players.length) {
      return null;
    }
    return this.players[(firstPlayerOffset + pile.size()) % players.length];
  }

  /**
   * Gets all the players that will play a card after current player in a trick
   *
   * @return List of Player to move after current player
   */
  public List<Player> getPlayersToMove() {
    List<Player> playersToMove = new ArrayList<>(4);
    while (this.getPlayers().length > (this.getPile().size() + playersToMove.size())) {
      int idx =
          (this.getFirstPlayerOffset() + this.getPile().size() + playersToMove.size())
              % this.getPlayers().length;
      playersToMove.add(this.getPlayers()[idx]);
    }
    return playersToMove;
  }

  /** Distributes a deck of cards to the players. */
  public void distributeDeck() {
    ArrayList<Card> deck = new ArrayList<>();
    for (CardSuit suit : CardSuit.values()) {
      for (CardRank rank : CardRank.values()) {
        deck.add(Card.get(suit, rank));
      }
    }

    Collections.shuffle(deck);

    List<Card> specialCards =
        List.of(
            // new Card(CardSuit.CLUBS, CardRank.TWO),
            Card.get(CardSuit.DIAMONDS, CardRank.TWO),
            Card.get(CardSuit.CLUBS, CardRank.THREE),
            Card.get(CardSuit.DIAMONDS, CardRank.THREE),
            Card.get(CardSuit.CLUBS, CardRank.FOUR),
            Card.get(CardSuit.DIAMONDS, CardRank.FOUR),
            Card.get(CardSuit.CLUBS, CardRank.FIVE));

    // Removes unimportant cards if we cannot distribute them evenly
    while (deck.size() % this.players.length != 0) {
      for (Card card : deck) {
        if (!specialCards.get(deck.size() % specialCards.size()).equals(card)) continue;
        deck.remove(card);
        break;
      }
    }

    int cardsPerPlayer = deck.size() / this.players.length;
    for (Player player : this.players) {
      for (int j = 0; j < cardsPerPlayer; j++) {
        player.addCard(deck.removeFirst());
      }
    }
    emitEvent(new GameEvent.DeckDistributed(cardsPerPlayer));
  }

  /** Plays a trick of hearts. */
  public void playTrick() {
    this.pile.clear();
    if (this.trickNumber == 0 && getPile().isEmpty()) findPlayerWith2ofC();

    emitEvent(
        new GameEvent.TrickStarted(this.roundNumber, this.trickNumber, this.firstPlayerOffset));

    // Play the trick
    for (int i = 0; i < this.players.length; i++) {
      Player player = this.players[(this.firstPlayerOffset + i) % this.players.length];
      emitEvent(
          new GameEvent.PlayerTurnStarted(
              player, (this.firstPlayerOffset + i) % this.players.length));
      playCard(player);
    }
    determineTrickWinner(this.pile.getFirst().getSuit());
  }

  public void playCard(Player player) {
    Card playedCard = player.playTurn(this);
    if (playedCard == null || !this.ruleSet.canPlayCard(this, player, playedCard)) {
      throw new IllegalStateException(
          "The player tried to play a card that they do not have or that they cannot play.");
    }
    updateAfterTurn(player, playedCard);
  }

  protected void updateAfterTurn(Player player, Card playedCard) {
    player.removeCard(playedCard);
    this.pile.add(playedCard);
    updateCardTracker(player, playedCard);
    if (playedCard.getSuit() == CardSuit.HEARTS) {
      this.heartsBroken = true;
    }
    emitEvent(new GameEvent.CardPlayed(player, playedCard, this.roundNumber, this.trickNumber));
  }

  protected void updateCardTracker(Player player, Card playedCard) {
    this.cardTracker.updateCard(player, playedCard);
    this.cardTracker.updateVoidSuit(
        player, this.players, playedCard, this.pile.getFirst().getSuit());
  }

  public void findPlayerWith2ofC() {
    // For the first trick, the player with a two of clubs
    Card twoOfClubs = Card.get(CardSuit.CLUBS, CardRank.TWO);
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

    int penaltyPoints = 0;
    for (Card c : this.pile) penaltyPoints += this.ruleSet.getPenalty(c);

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

  public void playRound() {
    playRound(true, true, false);
  }

  /** Plays a round of hearts. */
  public void playRound(boolean distributeDeck, boolean performDiscarding, boolean middleRound) {
    if (this.pile.size() < this.players.length && !pile.isEmpty()) {
      finishTrick();
    }
    if(!middleRound){
      if (distributeDeck) {
        resetForNewRound();
      } else {
        this.trickNumber = 0;
        this.heartsBroken = false;
        this.cardTracker.resetBeforeRound(this.players);
      }
      if (performDiscarding) {
        performDiscardPhase();
      }
    }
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

  public void finishTrick(){
    while (this.pile.size()<this.players.length){
      Player player = getCurrentPlayerToMove();
      playCard(player);
    }
    determineTrickWinner(this.pile.getFirst().getSuit());
  }

  public void resetForNewRound() {
    this.trickNumber = 0;
    this.heartsBroken = false;
    this.cardTracker.resetBeforeRound(this.players);

    if (Arrays.stream(this.players).allMatch(player -> player.getHand().isEmpty())) {
      this.distributeDeck();
    } else {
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
        if (!player.hasCard(card)) {
          throw new IllegalStateException(
              "The player tried to discard a card that they do not have.");
        }
        this.cardTracker.updateDiscards(player, card);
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

  public void applyPenaltiesResetCards() {
    // Apply penalties at the end of the round
    for (Player player : this.players) {
      player.givePenalty(this.ruleSet.getPenalty(this, player));
    }

    // Reset collected cards
    for (Player player : this.players) {
      player.clearCollectedCards();
    }
  }

  public GameDataHolder saveState() {
    int[] scores = new int[this.players.length];
    long[] playerHandMasks = new long[this.players.length];
    long[] playerCollectedMasks = new long[this.players.length];
    long[] discardedCardsMasks = new long[this.players.length];
    long[] voidSuitMasks = new long[this.players.length];
    long[] playedCardsMasks = new long[this.players.length];
    for (int i = 0; i < this.players.length; i++) {
      playerHandMasks[i] = this.players[i].getHandMask();
      playerCollectedMasks[i] = this.players[i].getCollectedCardsMask();
      scores[i] = this.players[i].getScore();
      voidSuitMasks[i] = this.cardTracker.getVoidSuitsMask(this.players[i]);
      playedCardsMasks[i] = this.cardTracker.getPlayedCardsMask(this.players[i]);
      discardedCardsMasks[i] = this.cardTracker.getDiscardedCardsMasks(this.players[i]);
    }
    List<Card> pileCopy = List.copyOf(this.pile);
    return new GameDataHolder(
        this.roundNumber,
        this.trickNumber,
        this.firstPlayerOffset,
        this.discardPhase,
        this.heartsBroken,
        this.stop,
        pileCopy,
        scores,
        playerHandMasks,
        playerCollectedMasks,
        discardedCardsMasks,
        voidSuitMasks,
        playedCardsMasks);
  }

  public void restoreState(GameDataHolder data) {
    this.trickNumber = data.trickNumber();
    this.firstPlayerOffset = data.firstPlayerOffset();
    this.discardPhase = data.discardPhase();
    this.heartsBroken = data.heartsBroken();
    this.stop = data.stop();
    this.pile.clear();
    this.pile.addAll(data.pile());
    for (int i = 0; i < this.players.length; i++) {
      this.players[i].setHandFromMask(data.playerHandMasks()[i]);
      this.players[i].setCollectedCardsFromMask(data.playerCollectedMasks()[i]);
    }
    this.cardTracker.setCardTrackerFromMask(
        this.players, data.voidSuitsMasks(), data.playedCardsMask(), data.discardedCardsMasks());
  }

  @Override
  public String toString() {
    StringBuilder str = new StringBuilder();
    for (Player player : this.players) {
      str.append(player.toString()).append("\n ");
//      str.append(player.getID()).append("\n ");
//      str.append(player.getScore()).append("\n ");
      str.append(player.getHand()).append("\n");
    }
//    str.append("\n");
//    str.append("Round num: ").append(this.roundNumber).append("\n");
    str.append("Trick num: ").append(this.trickNumber).append("\n");
    str.append("Pile: ").append(this.pile).append("\n");
    str.append(this.cardTracker.toString()).append("\n");
    str.append("First player offset: " + this.firstPlayerOffset).append("\n");
    str.append("Current player to move: ").append(players[(this.firstPlayerOffset + this.pile.size()) % this.players.length]).append("\n");
    str.append("Legal moves for current player: " + ruleSet.getLegalMoves(this, players[(this.firstPlayerOffset + this.pile.size()) % this.players.length])).append("\n");
    return str.toString();
  }

  /** Stops the game. */
  public void stop() {
    this.stop = true;
  }
}
