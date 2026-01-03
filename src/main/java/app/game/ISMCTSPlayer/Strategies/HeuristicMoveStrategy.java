package app.game.ISMCTSPlayer.Strategies;

import app.game.Card;
import app.game.GameState.Game;
import app.game.Player;
import app.game.RuleBased.RuleBasedLogic;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class HeuristicMoveStrategy implements MoveStrategy {

    private final double epsilon;

    public HeuristicMoveStrategy(double epsilon) {
        this.epsilon = epsilon;
    }

    @Override
    public Card pickCard(Game game, Player playerToMove, List<Card> moves){
        if (moves.isEmpty()) throw new IllegalArgumentException("moves cannot be empty");
        if (game.isDiscardPhase()) return RuleBasedLogic.chooseDiscardRuleBased(playerToMove);
        if (moves.size() == 1) return moves.get(0);
        if (ThreadLocalRandom.current().nextDouble() < epsilon) {
            return moves.get(ThreadLocalRandom.current().nextInt(moves.size()));
        }
        else {
            return RuleBasedLogic.pickCard(game, playerToMove, moves);
        }
    }
}
