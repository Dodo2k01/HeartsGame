package app.game;

import app.game.GameState.Game;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RandomPlayer extends Player {
    public RandomPlayer() {
        super(PlayerType.AI);
    }
    @Override
    public Card playTurn(Game game) {
        threadDelay(game);
        List<Card> legalMoves = new ArrayList<>();
        for (Card card : getHand()) {
            if (game.getRuleSet().canPlayCard(game, this, card) || game.isDiscardPhase()) {
                legalMoves.add(card);
            }
        }
        return legalMoves.get(new Random().nextInt(legalMoves.size()));
    }
}
