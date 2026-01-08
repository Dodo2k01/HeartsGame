package app.game;

import app.game.GameState.Game;

import java.util.List;

/**
 * Marker interface for game events emitted by {@link Game}.
 *
 * <p>Nested record types model concrete events.
 */
public interface GameEvent {

  /** Emitted when a new game loop starts. */
  record GameStarted() implements GameEvent {}

  /** Emitted after cards are dealt to players. */
  record DeckDistributed(int cardsPerPlayer) implements GameEvent {}

  /** Emitted at the start of each round. */
  record RoundStarted(int roundNumber) implements GameEvent {}

  /** Emitted at the start of each trick. */
  record TrickStarted(int roundNumber, int trickNumber, int firstPlayerIndex)
      implements GameEvent {}

  record PlayerToMove() implements GameEvent {}

  /** Emitted whenever a player plays a card. */
  record CardPlayed(Player player, Card card, int roundNumber, int trickNumber)
      implements GameEvent {}

  /** Emitted when a trick ends and penalties (if any) are assigned. */
  record TrickEnded(
      int winnerIndex, int penaltyPoints, List<Card> pileSnapshot, int roundNumber, int trickNumber)
      implements GameEvent {}

  /** Emitted at the end of each round. */
  record RoundEnded(int roundNumber) implements GameEvent {}

  /** Emitted when the game ends. */
  record GameEnded(int roundNumber, int[] scores) implements GameEvent {}

  /** Emitted when a player's turn starts. */
  record PlayerTurnStarted(Player player, int offset) implements GameEvent {}

  /** Emitted at the start of the discard phase. */
  record DiscardStarted(int roundNumber) implements GameEvent {}

  /** Emitted at the end of the discard phase. */
  record DiscardEnded(int roundNumber) implements GameEvent {}

  /** Emitted when a player starts discarding their cards. */
  record DiscardingStarted(Player player) implements GameEvent {}

  /** Emitted when a player finishes discarding their cards. */
  record DiscardingEnded(Player player) implements GameEvent {}

  /** Emitted when a player discards a card. */
  record CardDiscarded(Player player, Card card) implements GameEvent {}
}
