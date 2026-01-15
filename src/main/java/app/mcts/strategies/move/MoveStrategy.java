package app.mcts.strategies.move;

import app.game.Card;
import app.game.players.Player;
import app.game.state.*;
import java.util.List;

public interface MoveStrategy {
  public Card pickCard(Game game, Player playerToMove, List<Card> moves);
}
