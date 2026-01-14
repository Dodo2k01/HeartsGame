package app.DataCollection;

import app.game.Card;
import app.game.GameEvent;
import app.game.GameState.Game;
import app.game.players.Player;
import java.util.*;

public class GameObserverMoon implements ObserverML {
  private final List<MoonHandRecord> buffer = new ArrayList<>();
  private String currentPendingRoundID;
  private Map<Player, MoonHandRecord> currentPendingRecords = new HashMap<>();

  @Override
  public void observe(Game game) {
    game.events()
        .subscribe(
            event -> {
              if (event instanceof GameEvent.DiscardStarted) {
                currentPendingRoundID = UUID.randomUUID().toString();
              }
              if (event instanceof GameEvent.DiscardingStarted r) {
                if (currentPendingRoundID == null) {
                  throw new IllegalStateException(
                      "Cannot be discarding when the discard phase has not started");
                }
                currentPendingRecords.computeIfAbsent(
                    r.player(), k -> new MoonHandRecord(this.currentPendingRoundID));
                currentPendingRecords
                    .get(r.player())
                    .setPlayerHandPreDiscard(codeHandOneHot(r.player()));
              }
              if (event instanceof GameEvent.DiscardingEnded r) {
                if (!currentPendingRecords.containsKey(r.player())) {
                  throw new IllegalStateException("Discarding ended before it began");
                }
                currentPendingRecords
                    .get(r.player())
                    .setDiscardedCards(codeDiscardsOneHot(game, r.player()));
              }
              if (event instanceof GameEvent.RoundEnded) {
                for (Player p : this.currentPendingRecords.keySet()) {
                  currentPendingRecords
                      .get(p)
                      .setSuccessfulMoonAttempt(game.getRuleSet().sumPenalties(p) == 26 ? 1 : 0);
                }
                buffer.addAll(currentPendingRecords.values());
                currentPendingRecords.clear();
              }
              if (event instanceof GameEvent.GameEnded) {
                System.out.println(buffer.size() + " records written to disk.");
                TrainingDataWriter.writeBatch(buffer);
                buffer.clear();
              }
            });
  }

  private int[] codeHandOneHot(Player player) {
    int[] hand = new int[Card.getFullDeck().size()];
    for (int j = 0; j < Card.getFullDeck().size(); j++) {
      hand[j] = player.getHand().contains(Card.getByIndex(j)) ? 1 : 0;
    }
    return hand;
  }

  private int[] codeDiscardsOneHot(Game game, Player player) {
    int[] discards = new int[Card.getFullDeck().size()];
    Set<Card> discardsPlayer =
        new HashSet<>(game.getCardTracker().getDiscardedCards().get(player.getID()));
    for (int j = 0; j < Card.getFullDeck().size(); j++) {
      discards[j] = discardsPlayer.contains(Card.getByIndex(j)) ? 1 : 0;
    }
    return discards;
  }
}
