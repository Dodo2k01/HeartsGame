package app.DataCollection;

import app.game.Card;
import app.game.RuleBasedLogic;
import app.game.players.MCTSPlayer;
import app.game.players.Player;
import app.game.state.Game;
import app.game.state.GameSimulation;
import app.mcts.Determinize;
import app.mcts.ISMCTS;
import app.mcts.strategies.reward.MoonRewardStrategy;
import app.mcts.strategies.reward.RewardStrategy;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Random;

public class ProbabilityRunner {

  private static final Random RANDOM = new Random();
  private final GameSimulation gameSimulation;
  private final int myIdx;
  private final int numTests;

  public ProbabilityRunner(
      GameSimulation gameSimulation,
      int myIdx,
      int numTests) {
    this.gameSimulation = gameSimulation;
    this.myIdx = myIdx;
    this.numTests = numTests;
  }

  public static class Result {
    double moonSuccessRate;
    double avgPenalties;
    private Result(double moonSuccessRate, double avgPenalties) {
      this.moonSuccessRate = moonSuccessRate;
      this.avgPenalties = avgPenalties;
    }
    public double getMoonSuccessRate() {
      return moonSuccessRate;
    }
    public double getAvgPenalties() {
      return avgPenalties;
    }
  }

  public static class MoonShootingPlayer extends MCTSPlayer {
    private static final RewardStrategy REWARD_STRATEGY = new MoonRewardStrategy();
    public MoonShootingPlayer() {
      super(new ISMCTS(1000, 1.4, 8));
      this.getEvaluation().setMyRewardStrategy(REWARD_STRATEGY);
    }
    @Override
    public Card playTurn(Game game) {
      if(game.isDiscardPhase()){
        return RuleBasedLogic.chooseMoonDiscardRuleBased(this);
      }
      return super.playTurn(game);
    }
  }

  public Result isMoonWorthy() throws CloneNotSupportedException {
    Determinize d = new Determinize(gameSimulation, gameSimulation.getPlayers()[myIdx], "PROB");
    double successes = 0.0;
    double penaltiesTotal = 0.0;
    int iters = numTests;
    boolean isMiddleRound = !gameSimulation.isDiscardPhase() && Arrays.stream(gameSimulation.getPlayers()).anyMatch(p -> p.getHand().size() < 13);
    for (int i = 0; i < numTests; i++) {
      GameSimulation state = d.determinize(() -> new MCTSPlayer(new ISMCTS(500, 1.4, 8)));
      state.playRound(false, gameSimulation.isDiscardPhase(), isMiddleRound);
      for (int j = 0; j < state.getPlayers().length; j++) {
        if (j == myIdx) {
          Player p = state.getPlayers()[j];
          int penalties = state.getRuleSet().sumPenalties(p);
          penaltiesTotal += penalties;
          if (penalties == 26) successes = successes + 1.0;
        }
      }
      if (successes == 0.0 && i >= 10) {iters = i; break;}
    }
    double moonSuccessRate = successes / iters;
    double avgPenalties = penaltiesTotal / iters;
    return new Result(moonSuccessRate, avgPenalties);
  }

  public void simulateMoreSimilarHands(int iter) throws CloneNotSupportedException {
    for (int i = 0; i < iter; i++) {
      Player p1 = this.gameSimulation.getPlayers()[this.myIdx];
      Player p2 = p1;
      while (p1.equals(p2)) p2 = this.gameSimulation.getPlayers()[RANDOM.nextInt(this.gameSimulation.getPlayers().length)];
      exchangeTwoCards(p1, p2);
      GameSimulation copy = new GameSimulation(this.gameSimulation);
      var observer = new GameObserverMoon();
      observer.setStopRecursion(true);
      observer.observe(copy);
      copy.playRound(false, gameSimulation.isDiscardPhase(), (!this.gameSimulation.isDiscardPhase()&&Arrays.stream(this.gameSimulation.getPlayers()).anyMatch(p->p.getHand().size()<13)));
    }
  }

  private static void exchangeTwoCards(Player p1, Player p2){
    ArrayList<Card> hand1 = new ArrayList(p1.getHand());
    ArrayList<Card> hand2 = new ArrayList(p2.getHand());
    for (int i = 0; i < 2; i++) {
      Card c1 = hand1.remove(RANDOM.nextInt(hand1.size()));
      Card c2 = hand2.remove(RANDOM.nextInt(hand2.size()));
      hand2.add(c1);
      hand1.add(c2);
    }
    p1.setHand(hand1);
    p2.setHand(hand2);
  }
}
