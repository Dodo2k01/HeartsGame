package app.DataCollection.GameTestBed;

import app.DataCollection.GameObserverMoon;
import app.DataCollection.ObserverML;
import app.game.PlayerFactory;
import app.game.players.Player;
import app.game.state.GameSimulation;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

/** Runner for game simulations with configurable player setups. */
public class SimulationRunner {

  private static Random rng = new Random(42);

  /**
   * Runs a series of game simulations with the given configuration.
   *
   * @param config The simulation configuration defining player setups.
   * @param numGames The number of games to run.
   * @param printGames Whether to print details after each game.
   * @param printFinal Whether to print the final summary after all games.
   */
  public static void runSimulations(
      SimulationConfig config, int numGames, boolean printGames, boolean printFinal) {
    if (numGames <= 0) {
      throw new IllegalArgumentException("Number of games must be positive.");
    }

    List<PlayerFactory> factories = config.getPlayerFactories();
    int numPlayers = factories.size();

    // Create players once
    Player[] players = new Player[numPlayers];
    for (int i = 0; i < numPlayers; i++) {
      players[i] = factories.get(i).createPlayer();
    }

    // Maps to track totals across all games
    Map<Player, Integer> totalScores = new HashMap<>();
    Map<Player, Integer> wins = new HashMap<>();
    long totalGameTimeSeconds = 0;

    for (int gameIndex = 0; gameIndex < numGames; gameIndex++) {
      System.out.println("Starting Game #" + (gameIndex + 1));

      List<Integer> order = new ArrayList<>();
      for (int i = 0; i < numPlayers; i++) order.add(i);
      Collections.shuffle(order, rng);

      Player[] seated = new Player[numPlayers];
      for (int i = 0; i < numPlayers; i++) {
        seated[i] = players[order.get(i)];
      }

      LocalDateTime startTime = LocalDateTime.now();

      // Create game simulation
      GameSimulation gs = new GameSimulation(seated);

      // Attach observer for data collection
      ObserverML observer = new GameObserverMoon();
      observer.observe(gs);

      // Play the game
      gs.playGame();

      // Capture scores before resetting for printing
      Map<Player, Integer> gameScores = new HashMap<>();
      for (Player player : players) {
        gameScores.put(player, player.getScore());
      }

      // Determine winner (lowest score)
      Player winner =
          Arrays.stream(players)
              .min(Comparator.comparingInt(Player::getScore))
              .orElseThrow(() -> new IllegalStateException("No players found"));

      // Update totals
      for (Player player : players) {
        totalScores.merge(player, player.getScore(), Integer::sum);
        if (player.equals(winner)) {
          wins.merge(player, 1, Integer::sum);
        } else {
          wins.putIfAbsent(player, 0); // Ensure all players have an entry
        }
        player.resetScore();
      }

      LocalDateTime endTime = LocalDateTime.now();
      long gameTimeSeconds = ChronoUnit.SECONDS.between(startTime, endTime);
      totalGameTimeSeconds += gameTimeSeconds;

      // Print progress after each game
      if (printGames) {
        printGameResults(gameIndex + 1, players, gameScores, wins, gameTimeSeconds);
      }
    }
    // Print final summary
    if (printFinal) {
      printFinalSummary(numGames, config, totalScores, wins, totalGameTimeSeconds);
    }
  }

  private static void printGameResults(
      int gameNumber,
      Player[] players,
      Map<Player, Integer> gameScores,
      Map<Player, Integer> wins,
      long gameTimeSeconds) {
    System.out.println("Game #" + gameNumber + " completed in " + gameTimeSeconds + " seconds.");
    for (Player player : players) {
      String name = player.getPlayerName() + " (" + player.getClass().getSimpleName() + ")";
      double winRate = (double) wins.get(player) / gameNumber;
      System.out.printf(
          "%s: Score %d, Wins %d, Win Rate %.3f%n",
          name, gameScores.get(player), wins.get(player), winRate);
    }
    System.out.println();
  }

  private static void printFinalSummary(
      int numGames,
      SimulationConfig config,
      Map<Player, Integer> totalScores,
      Map<Player, Integer> wins,
      long totalGameTimeSeconds) {
    System.out.println("=== Simulation Summary ===");
    System.out.println("Total Games: " + numGames);
    System.out.println("Total Simulation Time: " + totalGameTimeSeconds + " seconds");
    System.out.printf(
        "Average Game Time: %.2f seconds%n", (double) totalGameTimeSeconds / numGames);

    System.out.println("Final Results:");
    List<Map.Entry<Player, Integer>> sortedEntries = new ArrayList<>(totalScores.entrySet());
    sortedEntries.sort(Comparator.comparing(entry -> entry.getKey().getPlayerName()));
    for (Map.Entry<Player, Integer> entry : sortedEntries) {
      Player player = entry.getKey();
      int totalScore = entry.getValue();
      int playerWins = wins.get(player);
      double winRate = (double) playerWins / numGames;
      double avgScore = (double) totalScore / numGames;
      System.out.printf(
          "%s (%s): Wins %d (%.1f%%), Avg Score %.2f%n",
          player.getPlayerName(),
          player.getClass().getSimpleName(),
          playerWins,
          winRate * 100,
          avgScore);
    }
  }
}
