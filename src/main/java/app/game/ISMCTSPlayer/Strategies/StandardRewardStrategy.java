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
          return 1.0;
        }
        return 0.0;
      }
      if (p.equals(playerJustMoved)) {
        myScore = score;
      }
    }
    int linearReward = 1-(myScore/25);
    return 0.05 + 0.9 * Math.pow(linearReward, 2);
  }
}
