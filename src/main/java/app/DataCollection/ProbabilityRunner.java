package app.DataCollection;

import app.game.Card;
import app.game.players.MCTSPlayer;
import app.game.players.Player;
import app.game.state.GameSimulation;
import app.mcts.Determinize;
import app.mcts.ISMCTS;

import java.util.ArrayList;
import java.util.Random;

public class ProbabilityRunner {

  private static final Random RANDOM = new Random();
  private GameSimulation gameSimulation;
  private int myIdx;
  private double threshold;
  private int numTests;
  private boolean performDiscarding;
  private double avgPenalties;
  private double moonSuccessRate;

  public ProbabilityRunner(
      GameSimulation gameSimulation,
      int myIdx,
      double threshold,
      int numTests,
      boolean performDiscarding) {
    this.gameSimulation = gameSimulation;
    this.myIdx = myIdx;
    this.threshold = threshold;
    this.numTests = numTests;
    this.performDiscarding = performDiscarding;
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

  private static class MoonShootingPlayer extends MCTSPlayer {

  }

  public double getAvgPenalties() {
    return avgPenalties;
  }

  public double getMoonSuccessRate() {
    return moonSuccessRate;
  }

  public Result isMoonWorthy() throws CloneNotSupportedException {
    for (Player player : gameSimulation.getPlayers()) {
      if (player.getHand().size() != 13) {
        throw new CloneNotSupportedException(
            "Cannot determinize for the evaluation of moon shooting when a player has less than 13 cards");
      }
    }
    Determinize d = new Determinize(gameSimulation, gameSimulation.getPlayers()[myIdx], "PROB");
    double successes = 0.0;
    double penaltiesTotal = 0.0;
    for (int i = 0; i < numTests; i++) {
      GameSimulation state = d.determinize(() -> new MCTSPlayer(new ISMCTS(500, 1.4, 8)));
      state.playRound(false, performDiscarding);
      for (int j = 0; j < state.getPlayers().length; j++) {
        if (j == myIdx) {
          Player p = state.getPlayers()[j];
          int penalties = state.getRuleSet().sumPenalties(p);
          penaltiesTotal += penalties;
          if (penalties == 26) successes = successes + 1.0;
        }
      }
      if (successes == 0.0 && i >= 10) {break;}
    }
    this.moonSuccessRate = successes / numTests;
    this.avgPenalties = penaltiesTotal / numTests;
    return new Result(this.moonSuccessRate, this.avgPenalties);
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
      copy.playRound(false, performDiscarding);
    }
  }



  private static void exchangeTwoCards(Player p1, Player p2){
    System.out.println("Exchanging 2 cards");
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
