package app.game.ISMCTSPlayer.Strategies;

import app.game.GameState.*;
import app.game.Card;
import app.game.Player;
import java.util.List;

public interface MoveStrategy {
    public Card pickCard(Game game, Player playerToMove, List<Card> moves);
}
