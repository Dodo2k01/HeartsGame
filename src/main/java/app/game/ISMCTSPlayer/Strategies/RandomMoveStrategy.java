package app.game.ISMCTSPlayer.Strategies;

import app.game.Card;
import app.game.GameState.Game;
import app.game.Player;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class RandomMoveStrategy implements MoveStrategy {
    @Override
    public Card pickCard(Game game, Player playerToMove, List<Card> moves){
        if (moves.isEmpty()) throw new IllegalArgumentException("Moves cannot be empty");
        return moves.get(ThreadLocalRandom.current().nextInt(moves.size()));
    }
}
