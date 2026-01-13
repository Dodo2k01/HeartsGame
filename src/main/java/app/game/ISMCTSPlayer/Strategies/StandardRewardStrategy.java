package app.game.ISMCTSPlayer.Strategies;

import app.game.GameState.Game;
import app.game.Player;

public class StandardRewardStrategy implements RewardStrategy {
  @Override
  public double calculateReward(Game terminalState, Player playerJustMoved, int[] scores) {
    int myScore = -1;
    for (Player p : terminalState.getPlayers()) {
      int score = terminalState.getRuleSet().sumPenalties(p);
      if (score == 26) {
        if (p.equals(playerJustMoved)) {
          return 1;
        }
        return 0;
      }
      if (p.equals(playerJustMoved)) {
        myScore = score;
      }
    }
    return 0.05 + 0.9 * (1 - myScore / 25);
  }
}
