package app.game.players;

import app.game.Card;
import app.game.Game;
import app.game.Player;
import app.game.PlayerType;
import app.gui.CardView;
import java.util.Map;

public class UIPlayer extends Player {
  private Map<Card, CardView> cardViews;

  public UIPlayer(Map<Card, CardView> cardViews) {
    super(PlayerType.HUMAN);
    this.cardViews = cardViews;
  }

  @Override
  public Card playTurn(Game game) {
    final Object lock = new Object();
    final Card[] selectedCard = new Card[1];

    for (Card card : getHand()) {
      if (!game.isDiscardPhase() && !game.getRuleSet().canPlayCard(game, this, card)) continue;
      CardView cardView = cardViews.get(card);
      if (cardView != null) {
        cardView
            .getImage()
            .setOnMouseClicked(
                event -> {
                  synchronized (lock) {
                    if (selectedCard[0] == null) {
                      selectedCard[0] = card;
                      lock.notify();
                    }
                  }
                });
      }
    }

    synchronized (lock) {
      while (selectedCard[0] == null) {
        try {
          lock.wait();
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
          return null;
        }
      }
    }

    for (Card card : getHand()) {
      CardView cardView = cardViews.get(card);
      if (cardView != null) {
        cardView.getImage().setOnMouseClicked(null);
      }
    }

    return selectedCard[0];
  }
}
