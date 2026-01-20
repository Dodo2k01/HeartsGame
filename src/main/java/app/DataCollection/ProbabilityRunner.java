package app.DataCollection;

import app.game.Card;
import app.game.RuleBasedLogic;
import app.game.players.MCTSPlayer;
import app.game.state.*;
import app.game.state.GameSimulation;
import app.mcts.Determinize;
import app.mcts.ISMCTS;
import app.mcts.strategies.reward.MoonRewardStrategy;
import app.mcts.strategies.reward.RewardStrategy;

public class ProbabilityRunner {

  private final GameSimulation gameSimulation;
  private final int myIdx;
  private final int numTests;

  public ProbabilityRunner(GameSimulation gameSimulation, int myIdx, int numTests) {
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
      if (game.isDiscardPhase()) {
        return RuleBasedLogic.chooseMoonDiscardRuleBased(this);
      }
      return super.playTurn(game);
    }
  }

  public Result isMoonWorthy() {
    try {
      Determinize d = new Determinize(gameSimulation, gameSimulation.getPlayers()[myIdx], "PROB");
      int iter = 0;
      double successes = 0.0;
      double penaltiesTotal = 0.0;
      for (int i = 0; i < numTests; i++) {
        GameSimulation dState = d.determinize(() -> new MCTSPlayer(new ISMCTS(500, 1.4, 4)));
        dState.finishRound();
        int penalty = dState.getRuleSet().sumPenalties(dState.getPlayers()[myIdx]);
        if (penalty == 26) successes++;
        penaltiesTotal += penalty;
        if (successes == 0.0 && i >= 10) {
          iter = i;
          break;
        }
      }
      return new Result(successes, penaltiesTotal / iter);
    } catch (Exception e) {
      e.printStackTrace();
    }
    return new Result(0.0, 0.0);
  }
}
