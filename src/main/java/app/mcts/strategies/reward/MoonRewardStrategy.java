package app.mcts.strategies.reward;

import app.game.players.Player;
import app.game.state.Game;

public class MoonRewardStrategy implements RewardStrategy {
  @Override
  public double calculateReward(Game terminalState, Player playerJustMoved, int[] scores) {
    for (Player p : terminalState.getPlayers()) {
      if (playerJustMoved.equals(p)) {
        int myPoints = terminalState.getRuleSet().sumPenalties(p);
        return terminalState.getRuleSet().sumPenalties(p) == 26 ? 1.0 : ((myPoints / 26.0) * 0.5);
      }
    }
    throw new RuntimeException("No such player");
  }
}
