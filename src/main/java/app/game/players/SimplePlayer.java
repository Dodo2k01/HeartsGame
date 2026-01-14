package app.game.players;

import app.game.Card;
import app.game.GameState.Game;

public class SimplePlayer extends Player {
  public SimplePlayer() {
    super(PlayerType.AI);
  }

  @Override
  public Card playTurn(Game game) {
    threadDelay(game);
    for (Card card : getHand()) {
      if (game.getRuleSet().canPlayCard(game, this, card) || game.isDiscardPhase()) {
        return card;
      }
    }
    return null;
  }
}
