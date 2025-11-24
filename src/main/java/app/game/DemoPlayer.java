package app.game;

import app.game.Game.Game;

public class DemoPlayer extends Player {
  public DemoPlayer() {
    super(PlayerType.AI);
  }

  @Override
  public Card playTurn(Game game) {
    for (Card card : getHand()) {
      if (game.getRuleSet().canPlayCard(game, this, card) || game.isDiscardPhase()) {
//        try {
//          Thread.sleep(game.isDiscardPhase() ? 250 : new Random().nextInt(1500, 2000));
//        } catch (InterruptedException e) {
//          throw new RuntimeException(e);
//        }
//        System.out.printf("Player %s played card %s\n ", getPlayerName(), card.toString());
        return card;
      }
    }
    return null;
  }
}
