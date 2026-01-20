package app.mcts.strategies.move;

import app.game.Card;
import app.game.RuleBasedLogic;
import app.game.players.Player;
import app.game.state.Game;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class HeuristicMoveStrategy implements MoveStrategy {

  private final double epsilon;

  public HeuristicMoveStrategy(double epsilon) {
    this.epsilon = epsilon;
  }

  @Override
  public Card pickCard(Game game, Player playerToMove, List<Card> moves) {
    if (moves.isEmpty()) throw new IllegalArgumentException("moves cannot be empty");
    if (game.isDiscardPhase()) return RuleBasedLogic.chooseStandardDiscardRuleBased(playerToMove);
    if (moves.size() == 1) return moves.get(0);
    if (ThreadLocalRandom.current().nextDouble() < epsilon) {
      return moves.get(ThreadLocalRandom.current().nextInt(moves.size()));
    } else {
      List<Card> cards = new ArrayList<>();
      while (!moves.isEmpty()){
        Card card = RuleBasedLogic.pickCard(game, playerToMove, moves);
        for (int i = 0; i < moves.size(); i++) {
          cards.add(card);
        }
        moves.remove(card);
      }
      return cards.get(ThreadLocalRandom.current().nextInt(cards.size()));
    }
  }
}
