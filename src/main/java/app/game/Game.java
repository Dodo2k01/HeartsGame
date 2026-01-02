package app.game;

import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.subjects.PublishSubject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Game implements Cloneable {
  public enum GameState {
    GAME_START,
    ROUND_START,
    DISCARDING_INIT_PLAYER,
    DISCARDING_PLAY_CARD,
    DISCARD_PASSING,
    TRICK_START,
    TRICK_PLAY_CARD,
    TRICK_END,
    ROUND_END,
    GAME_END
  }

  private int roundNumber = 0;
  private int trickNumber = 0;
  private int firstPlayerOffset = 0;
  private boolean discardPhase = false;
  private boolean heartsBroken = false;
  private boolean stop = false;
  private Player[] players;
  private ArrayList<Card> pile = new ArrayList<>();
  private RuleSet ruleSet = new RuleSet();
  private PublishSubject<GameEvent> eventsSubject = PublishSubject.create();

  // New State Fields
  private GameState state = GameState.GAME_START;
  private ArrayList<ArrayList<Card>> discards;
  private ArrayList<Card> currentDiscards;
  private int currentPlayerIndex = 0;

  public Game(Player[] players) {
    if (players.length < 2) {
      throw new IllegalArgumentException("There must be at least 2 players to play the game.");
    }
    this.players = players;
  }

  /**
   * Returns an Observable stream of {@link GameEvent} representing state changes in the game.
   * Subscribers will receive future events emitted by this game instance.
   */
  public Observable<GameEvent> events() {
    return eventsSubject.hide();
  }

  public Player[] getPlayers() {
    return this.players;
  }

  public ArrayList<Card> getPile() {
    return this.pile;
  }

  public int getRoundNumber() {
    return this.roundNumber;
  }

  public int getTrickNumber() {
    return this.trickNumber;
  }

  public boolean isDiscardPhase() {
    return this.discardPhase;
  }

  public boolean hasHeartsBroken() {
    return this.heartsBroken;
  }

  public void setHeartsBroken(boolean heartsBroken) {
    this.heartsBroken = heartsBroken;
  }

  public int getFirstPlayerOffset() {
    return this.firstPlayerOffset;
  }

  public boolean isGameOver() {
    return this.ruleSet.isGameOver(this);
  }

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

  /** Plays a trick of hearts. */
  public void playTrick() {
    if (state == GameState.GAME_START || state == GameState.ROUND_START) {
      state = GameState.TRICK_START;
    }
    int currentTrick = this.trickNumber;
    while (this.trickNumber == currentTrick
        && !stop
        && state != GameState.ROUND_END
        && state != GameState.GAME_END) {
      step();
    }
  }

  /** Plays a round of hearts. */
  public void playRound() {
    if (state == GameState.GAME_START) {
      state = GameState.ROUND_START;
    }
    int currentRound = this.roundNumber;
    while (this.roundNumber == currentRound && !stop && state != GameState.GAME_END) {
      step();
    }
  }

  /** Plays a game of cards. */
  public void playGame() {
    while (!this.stop && state != GameState.GAME_END) {
      step();
    }
  }

  private void step() {
    switch (state) {
      case GAME_START:
        this.roundNumber = 0;
        eventsSubject.onNext(new GameEvent.GameStarted());
        state = GameState.ROUND_START;
        break;

      case ROUND_START:
        this.trickNumber = 0;
        this.heartsBroken = false;
        distributeDeck();

        if (this.roundNumber % 4 == 3) {
          this.discardPhase = false;
          eventsSubject.onNext(new GameEvent.RoundStarted(this.roundNumber));
          state = GameState.TRICK_START;
        } else {
          this.discardPhase = true;
          eventsSubject.onNext(new GameEvent.DiscardStarted(this.roundNumber));
          this.discards = new ArrayList<>();
          this.currentPlayerIndex = 0;
          state = GameState.DISCARDING_INIT_PLAYER;
        }
        break;

      case DISCARDING_INIT_PLAYER:
        if (currentPlayerIndex >= players.length) {
          state = GameState.DISCARD_PASSING;
          break;
        }
        eventsSubject.onNext(new GameEvent.DiscardingStarted(players[currentPlayerIndex]));
        this.currentDiscards = new ArrayList<>();
        state = GameState.DISCARDING_PLAY_CARD;
        break;

      case DISCARDING_PLAY_CARD:
        if (currentDiscards.size() >= 3) {
          discards.add(currentDiscards);
          eventsSubject.onNext(new GameEvent.DiscardingEnded(players[currentPlayerIndex]));
          currentPlayerIndex++;
          state = GameState.DISCARDING_INIT_PLAYER;
          break;
        }
        Player player = players[currentPlayerIndex];
        Card card = player.playTurn(this);
        if (!player.hasCard(card))
          throw new IllegalStateException(
              "The player tried to discard a card that they do not have.");
        player.removeCard(card);
        currentDiscards.add(card);
        eventsSubject.onNext(new GameEvent.CardDiscarded(player, card));
        break;

      case DISCARD_PASSING:
        int direction = this.roundNumber % 4;
        for (int i = 0; i < this.players.length; i++) {
          int targetIndex = 0;
          switch (direction) {
            case 0:
              targetIndex = (i + 1) % this.players.length;
              break; // Left
            case 1:
              targetIndex = (i - 1 + this.players.length) % this.players.length;
              break; // Right
            case 2:
              targetIndex = (i + 2) % this.players.length;
              break; // Across
            default:
              targetIndex = i;
              break; // Should not happen given ROUND_START logic
          }
          this.players[targetIndex].addCards(discards.get(i));
        }
        eventsSubject.onNext(new GameEvent.DiscardEnded(this.roundNumber));
        this.discardPhase = false;
        eventsSubject.onNext(new GameEvent.RoundStarted(this.roundNumber));
        this.trickNumber = 0;
        state = GameState.TRICK_START;
        break;

      case TRICK_START:
        if (players[0].getHand().isEmpty()) {
          state = GameState.ROUND_END;
          break;
        }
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
        this.currentPlayerIndex = 0;
        state = GameState.TRICK_PLAY_CARD;
        break;

      case TRICK_PLAY_CARD:
        if (currentPlayerIndex >= players.length) {
          state = GameState.TRICK_END;
          break;
        }
        Player p =
            this.players[(this.firstPlayerOffset + currentPlayerIndex) % this.players.length];
        eventsSubject.onNext(
            new GameEvent.PlayerTurnStarted(
                p, (this.firstPlayerOffset + currentPlayerIndex) % this.players.length));
        Card played = p.playTurn(this);

        if (played == null || !this.ruleSet.canPlayCard(this, p, played)) {
          throw new IllegalStateException(
              "The player tried to play a card that they do not have or that they cannot play.");
        }

        p.removeCard(played);
        this.pile.add(played);
        if (played.getSuit() == CardSuit.HEARTS) {
          this.heartsBroken = true;
        }

        eventsSubject.onNext(
            new GameEvent.CardPlayed(p, played, this.roundNumber, this.trickNumber));
        currentPlayerIndex++;
        break;

      case TRICK_END:
        // First card determines the suit of the trick
        CardSuit suit = this.pile.get(0).getSuit();

        // Gets the player who played the highest card of that suit
        int highestValue = 0;
        int winnerIndex = 0;
        for (int i = 0; i < this.pile.size(); i++) {
          Card c = this.pile.get(i);
          if (c.getSuit() != suit) continue;
          byte value = c.getRank() == CardRank.ACE ? 14 : c.getRank().getValue();
          if (value <= highestValue) continue;
          highestValue = value;
          winnerIndex = (firstPlayerOffset + i) % this.players.length;
        }

        // Give penalty to the winner of the trick
        this.players[winnerIndex].addCollectedCards(this.pile);

        // Calculate points purely for the event notification, but DO NOT apply them to the player
        // score yet.
        // Scores are applied at ROUND_END to allow for Shooting the Moon logic.
        int penaltyPoints = this.pile.stream().mapToInt(this.ruleSet::getPenalty).sum();

        // The winner of the trick is the one to begin in the next trick
        this.firstPlayerOffset = winnerIndex;

        eventsSubject.onNext(
            new GameEvent.TrickEnded(
                winnerIndex,
                penaltyPoints,
                List.copyOf(this.pile),
                this.roundNumber,
                this.trickNumber));

        this.trickNumber++;
        state = GameState.TRICK_START;
        break;

      case ROUND_END:
        eventsSubject.onNext(new GameEvent.RoundEnded(this.roundNumber));
        for (Player pl : this.players) {
          pl.givePenalty(this.ruleSet.getPenalty(this, pl));
        }
        for (Player pl : this.players) {
          pl.clearCollectedCards();
        }

        if (this.ruleSet.isGameOver(this)) {
          int[] scores = new int[this.players.length];
          for (int i = 0; i < this.players.length; i++) {
            scores[i] = this.players[i].getScore();
          }
          eventsSubject.onNext(new GameEvent.GameEnded(this.roundNumber, scores));
          state = GameState.GAME_END;
        } else {
          this.roundNumber++;
          state = GameState.ROUND_START;
        }
        break;

      case GAME_END:
        // Do nothing
        break;
    }
  }

  public void stop() {
    this.stop = true;
  }

  @Override
  public Game clone() {
    try {
      Game cloned = (Game) super.clone();
      cloned.players = new Player[this.players.length];
      for (int i = 0; i < this.players.length; i++) {
        cloned.players[i] = this.players[i].clone();
      }
      cloned.pile = new ArrayList<>();
      for (Card c : this.pile) {
        cloned.pile.add(c.clone());
      }
      if (this.discards != null) {
        cloned.discards = new ArrayList<>();
        for (ArrayList<Card> list : this.discards) {
          ArrayList<Card> newList = new ArrayList<>();
          for (Card c : list) newList.add(c.clone());
          cloned.discards.add(newList);
        }
      }
      if (this.currentDiscards != null) {
        cloned.currentDiscards = new ArrayList<>();
        for (Card c : this.currentDiscards) {
          cloned.currentDiscards.add(c.clone());
        }
      }
      // Create new event subject for the clone to avoid side effects
      cloned.eventsSubject = PublishSubject.create();

      return cloned;
    } catch (CloneNotSupportedException e) {
      throw new RuntimeException(e);
    }
  }
}
