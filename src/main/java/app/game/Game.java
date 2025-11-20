package app.game;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.subjects.PublishSubject;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Game implements Cloneable {
  private int roundNumber = 0;
  private int trickNumber = 0;
  private int firstPlayerOffset = 0;
  private boolean discardPhase = false;
  private boolean heartsBroken = false;
  private boolean stop = false;
  private Player[] players;
  private ArrayList<Card> pile = new ArrayList<>();

  private Map<Player, List<Card>> playedCards = new HashMap<>();
  private Map<Player, Set<CardSuit>> voidSuits = new HashMap<>();

  private RuleSet ruleSet = new RuleSet();
  private final PublishSubject<GameEvent> eventsSubject = PublishSubject.create();

  public Game(Player[] players) {
    if (players.length < 2) {
      throw new IllegalArgumentException("There must be at least 2 players to play the game.");
    }
    this.players = players;
  }

  @Override
  public Game clone() throws CloneNotSupportedException {
    Game copy = (Game) super.clone();
    copy.playedCards = this.playedCards.entrySet()
                      .stream()
                      .collect(Collectors.toMap(
                              e -> {
                                  try { return e.getKey().clone();}
                                  catch (CloneNotSupportedException ex) {throw new RuntimeException(ex);}
                              }, // player
                              e -> new ArrayList<>(e.getValue()) // deep copy of cards list
                      ));
    copy.voidSuits = this.voidSuits.entrySet()
                      .stream()
                      .collect(Collectors.toMap(
                              e -> {
                                try { return e.getKey().clone();}
                                catch (CloneNotSupportedException ex) {throw new RuntimeException(ex);}
                              }, //player
                              e -> new HashSet<>(e.getValue()) //deep copy of hashmap
                      ));
    copy.pile = new ArrayList<>(this.pile);
    return copy;
  }

  /**
   * Returns an Observable stream of {@link GameEvent} representing state changes in the game.
   * Subscribers will receive future events emitted by this game instance.
   */
  public Observable<GameEvent> events() {
    return eventsSubject.hide();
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
  public boolean hasHeartsBroken() {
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
   * Gets void suits of players.
   *
   * @return Map of void suits of each player
   */
  public Map<Player, Set<CardSuit>> getVoidSuits() {return this.voidSuits;}

  /**
   * Gets played cards of players.
   *
   * @return Map of played cards of each player.
   */
  public Map<Player, List<Card>> getPlayedCards() {return this.playedCards;}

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

    eventsSubject.onNext(new GameEvent.DeckDistributed(cardsPerPlayer));
  }

  public void playTrick(){
    playTrick(false);
  }

  /** Plays a trick of hearts. */
  public void playTrick(boolean middleTrick) {
    this.pile.clear();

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

    eventsSubject.onNext(
        new GameEvent.TrickStarted(this.roundNumber, this.trickNumber, this.firstPlayerOffset));

    // Play the trick
    for (int i = 0; i < this.players.length; i++) {
      int currentPlayerIdx = (this.firstPlayerOffset + i) % this.players.length;
      Player player = this.players[currentPlayerIdx];
      eventsSubject.onNext(
          new GameEvent.PlayerTurnStarted(
              player, (this.firstPlayerOffset + i) % this.players.length));
      Card playedCard = player.playTurn(this);

      if (playedCard == null || !this.ruleSet.canPlayCard(this, player, playedCard)) {
        throw new IllegalStateException(
            "The player tried to play a card that they do not have or that they cannot play.");
      }

      player.removeCard(playedCard);
      this.pile.add(playedCard);
      //Here i add all the played cards of a player to a playedCards Map
      playedCards.computeIfAbsent(player, p -> new ArrayList<>()).add(playedCard);
      if (playedCard.getSuit() == CardSuit.HEARTS) {
        this.heartsBroken = true;
      }

      eventsSubject.onNext(
          new GameEvent.CardPlayed(player, playedCard, this.roundNumber, this.trickNumber));
    }

    // First card determines the suit of the trick
    CardSuit suit = this.pile.get(0).getSuit();

    //Determine if any player has a void suit
    //I store all the suits that players are void in the voidSuits Map
    for (int i = 1; i < this.pile.size() ; i++) {
      CardSuit currentSuit = this.pile.get(i).getSuit();
      if(currentSuit != suit) {
        Player voidSuitPlayer = this.players[(this.firstPlayerOffset + i) % this.players.length];
        voidSuits.computeIfAbsent(voidSuitPlayer, s -> new HashSet<>()).add(suit);
      }
    }
    //Check if the methods work
    for (Player p : this.players) {
      System.out.println(p.getPlayerName() + " has played these cards: ");
      if (this.playedCards.containsKey(p) && !this.playedCards.get(p).isEmpty()) {
        for (int i = 0; i < this.playedCards.get(p).size(); i++) {System.out.println(this.playedCards.get(p).get(i) + ", ");}
      }
      System.out.println(p.getPlayerName() + " is void in these suits : ");
      if(this.voidSuits.containsKey(p) && !voidSuits.get(p).isEmpty()) {System.out.print(this.voidSuits.get(p));}
    }

    // Gets the player who played the highest card of that suit
    int highestValue = 0;
    int winnerIndex = 0;
    for (int i = 0; i < this.pile.size(); i++) {
      Card card = this.pile.get(i);
      if (card.getSuit() != suit) continue;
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

    eventsSubject.onNext(
        new GameEvent.TrickEnded(
            winnerIndex,
            penaltyPoints,
            List.copyOf(this.pile),
            this.roundNumber,
            this.trickNumber));
  }

  /** Plays a round of hearts. */
  public void playRound() {
    this.trickNumber = 0;
    this.heartsBroken = false;
    //I clear the played cards and voids suits after each round
    this.voidSuits.clear();
    this.playedCards.clear();
    this.distributeDeck();

    this.discardPhase = true;
    eventsSubject.onNext(new GameEvent.DiscardStarted(this.roundNumber));
    // Get the discards
    ArrayList<ArrayList<Card>> discards = new ArrayList<>();
    for (Player player : this.players) {
      eventsSubject.onNext(new GameEvent.DiscardingStarted(player));
      ArrayList<Card> playerDiscards = new ArrayList<>();
      for (int x = 0; x < 3; x++) {
        if (this.stop) return;
        Card card = player.playTurn(this);
        if (!player.hasCard(card))
          throw new IllegalStateException(
              "The player tried to discard a card that they do not have.");
        player.removeCard(card);
        playerDiscards.add(card);
        eventsSubject.onNext(new GameEvent.CardDiscarded(player, card));
      }
      discards.add(playerDiscards);
      eventsSubject.onNext(new GameEvent.DiscardingEnded(player));
    }

    // Pass the discards to the next player
    for (int i = 0; i < this.players.length; i++) {
      this.players[(i + 1) % this.players.length].addCards(discards.get(i));
    }

    eventsSubject.onNext(new GameEvent.DiscardEnded(this.roundNumber));
    this.discardPhase = false;

    eventsSubject.onNext(new GameEvent.RoundStarted(this.roundNumber));
    while (!this.stop) {
      this.playTrick();
      if (this.players[0].getHand().isEmpty()) {
        break;
      }

      this.trickNumber++;
    }
    eventsSubject.onNext(new GameEvent.RoundEnded(this.roundNumber));
  }

  /** Plays a game of cards. */
  public void playGame() {
    this.roundNumber = 0;
    eventsSubject.onNext(new GameEvent.GameStarted());
    while (!this.stop) {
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
        int[] scores = new int[this.players.length];
        for (int i = 0; i < this.players.length; i++) {
          scores[i] = this.players[i].getScore();
        }
        eventsSubject.onNext(new GameEvent.GameEnded(this.roundNumber, scores));
        break;
      }

      this.roundNumber++;
    }
  }

  /** Stops the game. */
  public void stop() {
    this.stop = true;
  }
}
