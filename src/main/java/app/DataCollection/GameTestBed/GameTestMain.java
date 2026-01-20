package app.DataCollection.GameTestBed;

import app.game.players.MCTSPlayer;
import app.mcts.ISMCTS;
import app.mcts.strategies.move.HeuristicMoveStrategy;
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
                () -> new MCTSPlayer(new ISMCTS(1000, 1.4, 8, new HeuristicMoveStrategy(0.2))),
                () -> new MCTSPlayer(new ISMCTS(1000, 1.4, 8, new HeuristicMoveStrategy(0.2))),
                () -> new MCTSPlayer(new ISMCTS(1000, 1.4, 8)),
                () -> new MCTSPlayer(new ISMCTS(1000, 1.4, 8))));

    // Run 10 games
    SimulationRunner.runSimulations(config1, 10, true, true);

    // // Example 2:
    // SimulationConfig config2 =
    //     new SimulationConfig(
    //         Arrays.asList(
    //             () -> new MCTSPlayer(new ISMCTS(1000, 0.7)),
    //             () -> new MCTSPlayer(new ISMCTS(500, 0.7)),
    //             () -> new MCTSPlayer(new ISMCTS(2000, 0.7)),
    //             () -> new MCTSPlayer(new ISMCTS(250, 0.7))));

    // // Run 5 games
    // SimulationRunner.runSimulations(config2, 2);
  }
}
