package app.DataCollection.GameTestBed;

import app.game.PlayerFactory;
import java.util.List;

/** Configuration for game simulations, defining the player setups. */
public class SimulationConfig {
  private final List<PlayerFactory> playerFactories;

  /**
   * Creates a simulation config with the specified player factories. Each factory corresponds to
   * one player slot.
   *
   * @param playerFactories List of PlayerFactory instances, one for each player.
   */
  public SimulationConfig(List<PlayerFactory> playerFactories) {
    if (playerFactories == null || playerFactories.isEmpty()) {
      throw new IllegalArgumentException("Player factories cannot be null or empty.");
    }
    this.playerFactories = List.copyOf(playerFactories); // Immutable copy
  }

  public List<PlayerFactory> getPlayerFactories() {
    return playerFactories;
  }

  public int getNumberOfPlayers() {
    return playerFactories.size();
  }
}
