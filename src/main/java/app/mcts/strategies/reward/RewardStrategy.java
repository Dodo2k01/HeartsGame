package app.mcts.strategies.reward;

import app.game.players.Player;
import app.game.state.Game;

public interface RewardStrategy {

  double calculateReward(Game terminalState, Player playerJustMoved, int[] scores);
}
