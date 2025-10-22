package app.game;

/**
 * Orchestrates the game flow between UI and game logic. Handles turn management and coordinates
 * between Playfield and Game.
 */
public class GameFlow {
  private Game game;
  private GameFlowListener listener;
  private boolean waitingForHumanMove = false;

  public GameFlow(Player[] players) {
    this.game = new Game(players);
  }

  public Game getGame() {
    return game;
  }

  public void setListener(GameFlowListener listener) {
    this.listener = listener;
  }

  public void startNewGame() {
    game = new Game(game.getPlayers()); // Create fresh game with same players
    game.distributeDeck();
    notifyUIUpdate();
  }

  public void handleCardPlayed(Card card, int playerIndex) {
    Player player = game.getPlayers()[playerIndex];

    // Validate the move
    if (!player.hasCard(card)) {
      return; // Invalid move - player doesn't have this card
    }

    // Play the card
    player.removeCard(card);
    game.getPile().add(card);

    // Check if trick is complete
    if (game.getPile().size() == game.getPlayers().length) {
      completeTrick();
    } else {
      // Move to next player
      notifyUIUpdate();
    }
  }

  private void completeTrick() {
    // TODO: Implement trick completion logic
    // - Determine winner
    // - Assign penalties
    // - Check for round end
    // - Start new trick

    game.getPile().clear(); // Simple reset for now
    notifyUIUpdate();
  }

  public boolean isWaitingForHumanMove() {
    return waitingForHumanMove;
  }

  private void notifyUIUpdate() {
    if (listener != null) {
      listener.onGameStateUpdated();
    }
  }

  /** Clean up GameFlow resources */
  public void cleanup() {
    if (game != null) {
      // TODO: Add any specific cleanup logic here if needed
      game = null;
    }
    listener = null;
  }

  /** Simple interface for UI components to listen to game state changes */
  public interface GameFlowListener {
    void onGameStateUpdated();
  }
}
