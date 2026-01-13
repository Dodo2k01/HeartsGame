package app.DataCollection;

import app.game.GameState.GameSimulation;
import app.game.ISMCTSPlayer.ISMCTS;
import app.game.ISMCTSPlayer.MCTSPlayer;
import app.game.ISMCTSPlayer.SmartMCTSPlayer;
import app.game.ISMCTSPlayer.Strategies.HeuristicMoveStrategy;
import app.game.Player;
import app.game.PlayerFactory;
import app.game.RuleBased.RuleBasedPlayer;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class Tuning {
  public static void main(String[] args) {
    List<PlayerFactory> factories = getPlayerFactories();
    Map<Player, Integer> playersScores = new HashMap<>();
    Map<Player, Integer> gamesWon = new HashMap<>();
    Player[] players = new Player[factories.size()];
    for (int j = 0; j < players.length; j++) {
      players[j] = factories.get(j).createPlayer();
    }
    for (int i = 0; i < 10; i++) {
      GameSimulation game = new GameSimulation(players);
      ObserverML moonObserver = new GameObserverMoon();
      ObserverML gameObserver = new GameObserver();
      moonObserver.observe(game);
      gameObserver.observe(game);
      LocalDateTime startTime = LocalDateTime.now();
      System.out.println("Game #" + i + " started");
      game.playGame();
      LocalDateTime endTime = LocalDateTime.now();
      long diff = ChronoUnit.SECONDS.between(startTime, endTime);
      System.out.println("Game #" + i + " ended. This took (seconds): " + diff);
      Player winner = Arrays.stream(players).min(Comparator.comparingInt(Player::getScore)).get();
      for (Player player : players) {
        playersScores.merge(player, player.getScore(), Integer::sum);
        if (player.equals(winner)) {
          gamesWon.merge(player, 1, Integer::sum);
        } else gamesWon.merge(player, 0, Integer::sum);
        player.resetScore();
      }
      for (int j = 0; j < players.length; j++) {
        Player player = players[j];
        System.out.println(
            player.getPlayerName()
                + " "
                + player.getClass().getSimpleName()
                + " score: "
                + playersScores.get(player));
        System.out.println("Wins proportion: " + (double) gamesWon.get(player) / (i + 1));
      }
      System.out.println();
    }
  }

  private static List<PlayerFactory> getPlayerFactories() {
    List<PlayerFactory> factories = Arrays.asList(
            () -> new MCTSPlayer(new ISMCTS(100, 1.4, 8)),
            () -> new MCTSPlayer(new ISMCTS(100, 0.7, 8)),
            () -> new RuleBasedPlayer(0.0),
            () -> new RuleBasedPlayer(0.0));
    return factories;
  }
}
