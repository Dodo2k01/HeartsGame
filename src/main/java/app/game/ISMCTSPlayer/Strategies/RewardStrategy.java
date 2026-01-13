package app.game.ISMCTSPlayer.Strategies;

import app.game.GameState.Game;
import app.game.Player;

public interface RewardStrategy {

  double calculateReward(Game terminalState, Player playerJustMoved, int[] scores);
}
