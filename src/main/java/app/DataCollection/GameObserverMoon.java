package app.DataCollection;

import app.game.GameEvent;
import app.game.players.Player;
import app.game.players.RandomPlayer;
import app.game.state.Game;
import app.game.state.GameSimulation;
import app.mcts.SmartMCTSPlayer;
import java.util.*;

public class GameObserverMoon implements ObserverML {
  private final List<MoonHandRecord> buffer = new ArrayList<>();
  private String currentPendingRoundID;
  private GameSimulation savedGame;
  private Map<Player, MoonHandRecord> currentPendingRecords = new HashMap<>();

  @Override
  public void observe(Game game) {
    game.events()
        .subscribe(
            event -> {
              if (event instanceof GameEvent.DiscardStarted) {
                currentPendingRoundID = UUID.randomUUID().toString();
                savedGame = new GameSimulation(game);
                for (int i = 0; i < game.getPlayers().length; i++) {
                  Player p = game.getPlayers()[i];
                  if (!(p instanceof RandomPlayer)) continue;
                  var record = new MoonHandRecord(currentPendingRoundID, i);
                  currentPendingRecords.computeIfAbsent(p, k -> record);
                  record.setPre(p);
                }
              }
              if (event instanceof GameEvent.DiscardEnded) {
                for (Player p : game.getPlayers()) {
                  if (!(p instanceof RandomPlayer)) continue;
                  if (!currentPendingRecords.containsKey(p)) continue;
                  MoonHandRecord record = currentPendingRecords.get(p);
                  record.setPost(p);
                }
              }
              if (event instanceof GameEvent.RoundEnded) {
                for (int i = 0; i < game.getPlayers().length; i++) {
                  Player p = game.getPlayers()[i];
                  if (!currentPendingRecords.containsKey(p)) {
                    continue;
                  }
                  ProbabilityRunner check = new ProbabilityRunner(this.savedGame, i, 0.5, 25, true);
                  check.isMoonWorthy();
                  double moonSuccessRate = check.getMoonSuccessRate();
                  double avgPenalties = check.getAvgPenalties();
                  this.currentPendingRecords.get(p).setOutcome(moonSuccessRate, avgPenalties);
                }
                buffer.addAll(currentPendingRecords.values());
                currentPendingRecords.clear();
              }
              if (event instanceof GameEvent.GameEnded) {
                System.out.println(buffer.size() + " records written to disk.");
                TrainingDataWriter.writeBatch(buffer);
                buffer.clear();
              }
            },
            err -> err.printStackTrace());
  }
}
