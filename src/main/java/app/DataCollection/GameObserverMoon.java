package app.DataCollection;

import app.game.*;
import app.game.GameState.Game;
import app.game.GameState.GameDataHolder;
import app.game.GameState.GameSimulation;
import app.game.ISMCTSPlayer.SmartMCTSPlayer;

import java.util.*;
import java.util.stream.Collectors;

public class GameObserverMoon implements ObserverML {
  private final List<MoonHandRecord> buffer = new ArrayList<>();
  private String currentPendingRoundID;
  private GameDataHolder gameDataHolder;
  private Map<Player, MoonHandRecord> currentPendingRecords = new HashMap<>();

  @Override
  public void observe(Game game) {
    game.events()
        .subscribe(
            event -> {
              if (event instanceof GameEvent.DiscardStarted) {
                currentPendingRoundID = UUID.randomUUID().toString();
                gameDataHolder = game.saveState();
              }
              if (event instanceof GameEvent.DiscardingStarted r) {
                if (currentPendingRoundID == null) {
                  throw new IllegalStateException(
                      "Cannot be discarding when the discard phase has not started");
                }
                if(!(r.player() instanceof SmartMCTSPlayer)) return;
                currentPendingRecords.computeIfAbsent(
                    r.player(), k -> new MoonHandRecord(this.currentPendingRoundID));
                MoonHandRecord moonHandRecord = currentPendingRecords.get(r.player());
                moonHandRecord.setPlayerHandPreDiscard(codeHandOneHot(r.player()));
                int[] suitCounts = codeSuitCounts(r.player());
                moonHandRecord.setSuitCounts(suitCounts);
                moonHandRecord.setLongestSuitCount(Arrays.stream(suitCounts).max().getAsInt());
                moonHandRecord.setNumberAces(aceCounts(r.player()));
                moonHandRecord.setNumberKings(kingCounts(r.player()));
                moonHandRecord.setUnbeatableSequenceCount(unbeatableSequenceCounts(r.player()));
                moonHandRecord.setNumVoidSuits(numVoidSuits(suitCounts));
                moonHandRecord.setUselessCardsNum(countUselessCards(r.player()));
              }
//              if (event instanceof GameEvent.DiscardingEnded r) {
//                if (!currentPendingRecords.containsKey(r.player())) {
//                  throw new IllegalStateException("Discarding ended before it began");
//                }
//                if(!(r.player() instanceof SmartMCTSPlayer)) return;
//
////                currentPendingRecords
////                    .get(r.player())
////                    .setDiscardedCards(codeDiscardsOneHot(game, r.player()));
//              }
              if (event instanceof GameEvent.RoundEnded) {
                for (Player p : this.currentPendingRecords.keySet()) {
                    int label = game.getRuleSet().sumPenalties(p) == 26 ? 1 : 0;
                    if (label == 0){
                        currentPendingRecords
                                .get(p)
                                .setSuccessfulMoonAttempt(0);
                    }
                    else {
                        GameSimulation sim = new GameSimulation(game);
                        double prob = evaluateProbability(sim, p);
                        if (prob > 0.4) {
                            currentPendingRecords.get(p).setSuccessfulMoonAttempt(1);
                        }
                        else {
                            currentPendingRecords.get(p).setSuccessfulMoonAttempt(0);
                        }
                    }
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

    private int countUselessCards(Player player) {
      int cnt = 0;
      for (Card c : player.getHand()){
          int cardVal = c.getRank() == CardRank.ACE ? 14 : c.getRank().getValue();
          if (c.getSuit() != CardSuit.HEARTS && cardVal < 9) cnt++;
      }
      return cnt;
    }

    private int numVoidSuits(int[] suitCounts) {
        int cnt = 0;
        for (int suitCount : suitCounts) {
            if(suitCount == 0) cnt++;
        }
        return cnt;
    }

    private int[] codeHandOneHot(Player player) {
    int[] hand = new int[16];
    int[] ranks = {1,13,12,11};
    for (int i = 0; i < CardSuit.values().length; i++) { //hearts, diamonds, clubs, spades
        for(int j = 0; j < ranks.length; j++) {
            if(player.getHand().contains(Card.get(CardSuit.values()[i], CardRank.getCardRank((byte)ranks[j])))) {
                hand[i * ranks.length +j] = 1;
            }
            else{
                hand[i * ranks.length + j] = 0;
            }
        }
    }
    return hand;
  }

  private int[] codeSuitCounts(Player player) {
      Map<CardSuit, Integer> suitCounts = UtilsCards.suitCounts(player.getHand());
      int[] suits = new int[CardSuit.values().length];
      for(CardSuit suit : CardSuit.values()) {
          suits[suit.ordinal()] = suitCounts.getOrDefault(suit, 0);
      }
      return suits;
  }

  private int aceCounts(Player player) {
      return (int) player.getHand().stream().filter(c -> c.getRank() == CardRank.ACE).count();
  }

  private int kingCounts(Player player) {
      return (int) player.getHand().stream().filter(c -> c.getRank() == CardRank.KING).count();
  }

  private int[] unbeatableSequenceCounts(Player player) {
      int len[] = new int[4];
      Arrays.fill(len, CardRank.values().length);
      var cardRanksSorted = UtilsCards.getCardRanksFromAceTo2();
      for (int i = 0; i < CardSuit.values().length; i++) {
          for (int j = 0; j < cardRanksSorted.size(); j++) {
              if(!player.getHand().contains(Card.get(CardSuit.values()[i], cardRanksSorted.get(j)))) {
                  len[i] = j;
                  break;
              }
          }
      }
      return len;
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

  private double evaluateProbability(Game sim, Player player) {
      try{
          int thisIdx = -1;
          for (int i = 0; i < sim.getPlayers().length; i++) if (sim.getPlayers()[i].equals(player)) thisIdx = i;
          if (thisIdx == -1) throw new IllegalStateException("Player not found");
          player.setHandFromMask(gameDataHolder.playerHandMasks()[thisIdx]);
          Determinize d = new Determinize(sim, player);
          int successfulMoon = 0;
          double proportion = 0.0;
          for (int i = 1; i <= 10; i++){
              GameSimulation state = d.determinize();
              state.playRound(true);
              if (state.getRuleSet().sumPenalties(state.getPlayers()[thisIdx]) == 26) {
                  successfulMoon++;
              }
              proportion = ((double) successfulMoon)/ ((double)i);
              if(proportion > 0.5 && i >= 3) return proportion;
          }
          return proportion;
      }
      catch(Exception e){
          e.printStackTrace();
      }
      return 0.0;
  }

}
