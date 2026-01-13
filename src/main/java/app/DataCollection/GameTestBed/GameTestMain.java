package app.DataCollection.GameTestBed;

import app.game.ISMCTSPlayer.ISMCTS;
import app.game.ISMCTSPlayer.MCTSPlayer;
import app.game.RandomPlayer;
import app.game.RuleBased.RuleBasedPlayer;
import java.util.Arrays;

/**
 * Example usage of the game simulation system. This demonstrates how to set up and run simulations
 * with different player configurations.
 */
public class GameTestMain {

  public static void main(String[] args) {
    // Example 1: 3 RuleBased players and 1 MCTS player
    // SimulationConfig config1 =
    //     new SimulationConfig(
    //         Arrays.asList(
    //             () -> new RuleBasedPlayer(0.1),
    //             () -> new RuleBasedPlayer(0.1),
    //             () -> new RuleBasedPlayer(0.1),
    //             () -> new MCTSPlayer(new ISMCTS(400, 1.4))));

    // // Run 10 games
    // SimulationRunner.runSimulations(config1, 10);

    // Example 2: 
    SimulationConfig config2 =
        new SimulationConfig(
            Arrays.asList(
                () -> new MCTSPlayer(new ISMCTS(1000, 0.7)),
                () -> new MCTSPlayer(new ISMCTS(500, 0.7)),
                () -> new MCTSPlayer(new ISMCTS(2000, 0.7)),
                () -> new MCTSPlayer(new ISMCTS(250, 0.7))));

    // Run 5 games
    SimulationRunner.runSimulations(config2, 2);
  }
}
