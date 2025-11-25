package app.game.players;

import app.game.Card;
import app.game.Game;
import app.game.Player;
import app.game.PlayerType;
import java.util.Random;

public class GreedyPlayer extends Player {
  public GreedyPlayer() {
    super(PlayerType.AI);
  }

  @Override
  public Card playTurn(Game game) {
    for (Card card : getHand()) {
      if (game.getRuleSet().canPlayCard(game, this, card) || game.isDiscardPhase()) {
        try {
          Thread.sleep(game.isDiscardPhase() ? 250 : new Random().nextInt(1500, 2000));
        } catch (InterruptedException e) {
          throw new RuntimeException(e);
        }
        return card;
      }
    }
    return null;
  }
}
