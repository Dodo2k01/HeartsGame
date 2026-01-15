package app.DataCollection.GameTestBed;

import app.game.ISMCTSPlayer.ISMCTS;
import app.game.ISMCTSPlayer.MCTSPlayer;
import app.game.ISMCTSPlayer.SmartMCTSPlayer;
import app.game.RuleBased.RuleBasedPlayer;
import java.util.Arrays;

/**
 * Example usage of the game simulation system. This demonstrates how to set up and run simulations
 * with different player configurations.
 */
public class GameTestMain {

  public static void main(String[] args) {
    // Example 1: 3 RuleBased players and 1 MCTS player
    SimulationConfig config1 =
        new SimulationConfig(
            Arrays.asList(
                () -> new SmartMCTSPlayer(new ISMCTS(5000, 1.4, 8)),
                () -> new MCTSPlayer(new ISMCTS(5000, 1.4, 8)),
                () -> new RuleBasedPlayer(0.1),
                () -> new MCTSPlayer(new ISMCTS(5000, 1.4))));

    // Run 10 games
    SimulationRunner.runSimulations(config1, 10, true, true);
  }
}
