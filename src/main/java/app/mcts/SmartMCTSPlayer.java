package app.mcts;

import app.DataCollection.MoonFeatureEncoder;
import app.DataCollection.ProbabilityRunner;
import app.MoonDecider.PredictNoZero;
import app.game.Card;
import app.game.RuleBasedLogic;
import app.game.players.MCTSPlayer;
import app.game.players.Player;
import app.game.state.Game;
import app.game.state.GameSimulation;
import app.mcts.strategies.move.HeuristicMoveStrategy;
import app.mcts.strategies.reward.MoonRewardStrategy;
import app.mcts.strategies.reward.StandardRewardStrategy;
import java.util.Collections;
import smile.data.DataFrame;

public class SmartMCTSPlayer extends MCTSPlayer {
  private boolean shootingMoon = false;
  private double threshold;

  public SmartMCTSPlayer(ISMCTS evaluation, double moonThreshold) {
    super(evaluation);
    this.threshold = moonThreshold;
  }

  @Override
  public Card playTurn(Game game) {
    //    threadDelay(game);
    if (game.isDiscardPhase()) {
      int discardSize =
          game.getCardTracker()
              .getDiscardedCards()
              .getOrDefault(this.getID(), Collections.emptyList())
              .size();
      if (discardSize == 0) {
        double[] features = MoonFeatureEncoder.encode(getHand());
        double[][] df = new double[1][features.length];
        String[] names = PredictNoZero.getPreRate().featureCols();
        int prediction =
            PredictNoZero.getModel(game.isDiscardPhase()).predict(DataFrame.of(df, names))[0];
        System.out.println("Prediction: " + prediction);
        double prob = 0.0;
        try {
          prob = 0.0;
        } catch (Exception e) {
          e.printStackTrace();
        }
        shootingMoon = 0.1 > threshold;
      }
      if (shootingMoon) {
        return RuleBasedLogic.chooseMoonDiscardRuleBased(this);
      }
      return RuleBasedLogic.chooseStandardDiscardRuleBased(this);
    }
    boolean moonShotStillPossible = isMoonShotPossible(game);
    boolean moonShotLikely = false;
    if (moonShotStillPossible) {
      try {
        moonShotLikely = 0.1 > threshold;
      } catch (Exception e) {
        e.printStackTrace();
      }
    }
    if (moonShotStillPossible && moonShotLikely) {
      if (!(this.getEvaluation().getMyRewardStrategy() instanceof MoonRewardStrategy)) {
        this.getEvaluation().setMyRewardStrategy(new MoonRewardStrategy());
      }
    } else {
      if (this.getEvaluation().getMyRewardStrategy() instanceof MoonRewardStrategy) {
        this.getEvaluation().setMyRewardStrategy(new StandardRewardStrategy());
        this.getEvaluation().setMyRolloutStrategy(new HeuristicMoveStrategy(0.2));
      }
    }
    return super.playTurn(game);
  }

  private double evaluateProbability(Game game) throws CloneNotSupportedException {
    return new ProbabilityRunner(new GameSimulation(game), findMyIdx(game), 2)
        .isMoonWorthy()
        .getMoonSuccessRate();
  }

  private boolean isMoonShotPossible(Game game) {
    for (Player p : game.getPlayers()) {
      if (p.equals(this)) continue;
      if (game.getRuleSet().sumPenalties(p) > 0) return false;
    }
    return true;
  }

  private int findMyIdx(Game game) {
    for (int i = 0; i < game.getPlayers().length; i++) {
      if (game.getPlayers()[i].equals(this)) return i;
    }
    throw new IllegalArgumentException("No such player");
  }
}
