package app.game.TerminalPlayable;

import app.game.Card;
import app.game.ComputerPlayer.Utils;
import app.game.Game.Game;
import app.game.Player;
import app.game.PlayerType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RandomPlayer extends Player {
    public RandomPlayer() {
        super(PlayerType.AI);
    }
    @Override
    public Card playTurn(Game game) {
        List<Card> legalMoves = new ArrayList<>();
        for (Card card : getHand()) {
            if (game.getRuleSet().canPlayCard(game, this, card) || game.isDiscardPhase()) {
//        try {
//          Thread.sleep(game.isDiscardPhase() ? 250 : new Random().nextInt(1500, 2000));
//        } catch (InterruptedException e) {
//          throw new RuntimeException(e);
//        }
//        System.out.printf("Player %s played card %s\n ", getPlayerName(), card.toString());
                legalMoves.add(card);
            }
        }
        return legalMoves.get(new Random().nextInt(legalMoves.size()));
    }
}
