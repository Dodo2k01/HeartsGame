package app.DataCollection;

import app.game.Card;
import app.game.GameEvent;
import app.game.players.Player;
import app.game.players.RandomPlayer;
import app.game.state.Game;
import app.game.state.GameSimulation;
import java.util.*;

public class GameObserverMoon implements ObserverML {
  private final List<MoonHandRecord> buffer = new ArrayList<>();
  private String currentPendingRoundID;
  private GameSimulation savedGame;
  private Map<Player, MoonHandRecord> currentPendingRecords = new HashMap<>();
  private Map<Player, ArrayList<Card>> initialHands = new HashMap<>();
  private boolean stopRecursion = false;
  
  public void setStopRecursion(boolean stopRecursion) {
      this.stopRecursion = stopRecursion;
  }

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
                  initialHands.computeIfAbsent(p, k -> new ArrayList<>(p.getHand()));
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
                if(!stopRecursion) {
                    for (var e : currentPendingRecords.entrySet()) {
                        if (e.getValue().getSuccessfulMoonAttempt() < 0.3) currentPendingRecords.remove(e.getKey());
                        else{
                            getMoonHandRecords(e);
                        }
                    }
                }
                
                buffer.addAll(currentPendingRecords.values());
                System.out.println(buffer.size() + " records written to disk.");
                TrainingDataWriter.writeBatch(buffer);
                buffer.clear();
                currentPendingRecords.clear();
              }
            },
            err -> err.printStackTrace());
  }

    private void getMoonHandRecords(Map.Entry<Player, MoonHandRecord> e) throws CloneNotSupportedException {
      System.out.println("Fun begins");
        int i = -1;
        for (int j = 0; j<this.savedGame.getPlayers().length; j++) {
            Player p = savedGame.getPlayers()[j];
            if (p.equals(e.getKey())) {
                i = j;
            }
        }
        ProbabilityRunner check = new ProbabilityRunner(this.savedGame, i, 0.5, 25, true);
        if (e.getValue().getSuccessfulMoonAttempt() < 0.4) {
            check.simulateMoreSimilarHands(5);
        }
        else {
            check.simulateMoreSimilarHands(20);
        }
    }
}
