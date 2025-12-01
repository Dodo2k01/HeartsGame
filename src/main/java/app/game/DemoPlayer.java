package app.game;

import app.game.ComputerPlayer.Utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DemoPlayer extends Player {
  public DemoPlayer() {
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
