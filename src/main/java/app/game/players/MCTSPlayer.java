package app.game.players;

import app.game.*;
import app.game.state.Game;
import app.mcts.ISMCTS;
import app.mcts.strategies.move.RandomMoveStrategy;

public class MCTSPlayer extends Player {
  private final ISMCTS evaluation;

  public MCTSPlayer() {
    super(PlayerType.AI);
    this.evaluation = new ISMCTS(500, 1.4, 8, new RandomMoveStrategy());
  }

  public MCTSPlayer(ISMCTS evaluation) {
    super(PlayerType.AI);
    this.evaluation = evaluation;
  }

  public ISMCTS getEvaluation() {
    return evaluation;
  }

  @Override
  public Card playTurn(Game game) {
    threadDelay(game);
    Card playedCard;
    if (game.isDiscardPhase()) {
      return RuleBasedLogic.chooseStandardDiscardRuleBased(this);
    } else {
      try {
        playedCard = evaluation.evaluate(game, this);
      } catch (Exception e) {
        e.printStackTrace();
        throw new IllegalStateException("Failed to find the best move.", e);
      }
      return playedCard;
    }
  }
}
