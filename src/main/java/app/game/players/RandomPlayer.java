package app.game.players;

import app.game.Card;
import app.game.GameState.Game;
import java.util.List;
import java.util.Random;

public class RandomPlayer extends Player {

  public RandomPlayer() {
    super(PlayerType.AI);
  }

  @Override
  public Card playTurn(Game game) {
    threadDelay(game);
    return chooseCardRandomly(game.getRuleSet().getLegalMoves(game, this));
  }

  public static Card chooseCardRandomly(List<Card> moves) {
    return moves.get((new Random()).nextInt(moves.size()));
  }
}
