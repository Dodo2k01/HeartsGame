package app.game.RuleBased;

import app.game.*;
import app.game.GameState.Game;

import java.util.*;

import static app.game.RuleBased.RuleBasedLogic.chooseDiscardRuleBased;
import static app.game.RuleBased.RuleBasedLogic.pickCard;

public class RuleBasedPlayer extends Player {

    double epsilon = 0.0; //how often I choose a card randomly instead of using the rules to introduce some noise
    static Random rnd = new Random();

    public RuleBasedPlayer() {
        super(PlayerType.AI);
    }

    public RuleBasedPlayer(double epsilon) {
        super(PlayerType.AI);
        if (epsilon < 0 || epsilon > 1) {throw new IllegalArgumentException("Wrong epsilon value. Chose between 0 and 1.");}
        this.epsilon = epsilon;
    }

    @Override
    public Card playTurn(Game game) {
        threadDelay(game);
        if(game.isDiscardPhase()) return chooseDiscardRuleBased(this);
        else {
            return pickCard(game, this, game.getRuleSet().getLegalMoves(game, this));
        }
    }
}
