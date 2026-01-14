package app.game.ISMCTSPlayer;

import app.game.Card;
import app.game.GameState.Game;
import app.game.ISMCTSPlayer.Strategies.MoonRewardStrategy;
import app.game.ISMCTSPlayer.Strategies.StandardRewardStrategy;
import app.game.players.MCTSPlayer;
import app.game.players.Player;

public class SmartMCTSPlayer extends MCTSPlayer {

  public SmartMCTSPlayer(ISMCTS evaluation) {
    super(evaluation);
  }

  @Override
  public Card playTurn(Game game) {
    boolean moonShotStillPossible = isMoonShotPossible(game);

    boolean moonShotLikely = false;
    // TODO estimate the probability of a moon shot and include it in the calculations.
    // for an adaptive strategy depending on the current game score(losing badly -> more inclined to
    // shoot the moon)
    // this is the job for the ML decision tree

    if (moonShotStillPossible && moonShotLikely) {
      if (!(this.getEvaluation().getMyRewardStrategy() instanceof MoonRewardStrategy)) {
        this.getEvaluation().setMyRewardStrategy(new MoonRewardStrategy());
      }
    } else {
      if (this.getEvaluation().getMyRewardStrategy() instanceof MoonRewardStrategy) {
        this.getEvaluation().setMyRewardStrategy(new StandardRewardStrategy());
      }
    }
    return super.playTurn(game);
  }

  private boolean isMoonShotPossible(Game game) {
    for (Player p : game.getPlayers()) {
      if (p.equals(this)) continue;
      if (game.getRuleSet().sumPenalties(p) > 0) return false;
    }
    return true;
  }
}
