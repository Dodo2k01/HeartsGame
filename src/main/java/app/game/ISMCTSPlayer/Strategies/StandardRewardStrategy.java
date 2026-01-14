package app.game.ISMCTSPlayer.Strategies;

import app.game.GameState.Game;
import app.game.players.Player;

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
    if (myScore == -1) {
      throw new IllegalStateException("No reward found");
    }
    return 0.5 + 0.45 * Math.pow((1 - (myScore / 26.0)), 2.0);
  }
}
