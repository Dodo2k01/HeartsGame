package app.game.players;

import app.game.Card;
import app.game.Game;
import app.game.GameTreeSearchable;
import app.game.Player;
import app.game.PlayerType;
import app.ml.MonteCarloTreeSearch;
import app.ml.MonteCarloTreeSearchParameters;

public class MCTSPlayer extends Player {

  private MonteCarloTreeSearch<Game, Card> mcts =
      new MonteCarloTreeSearch<Game, Card>(new MonteCarloTreeSearchParameters.Builder().build());

  public MCTSPlayer() {
    super(PlayerType.AI);
  }

  @Override
  public Card playTurn(Game game) {
    GameTreeSearchable gameTreeSearchable = new GameTreeSearchable(game, this);
    return this.mcts.search(gameTreeSearchable);
  }
}
