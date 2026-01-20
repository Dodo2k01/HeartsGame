package app.game.players;

import static app.game.RuleBasedLogic.chooseStandardDiscardRuleBased;
import static app.game.RuleBasedLogic.pickCard;

import app.game.*;
import app.game.state.Game;
import java.util.*;

public class RuleBasedPlayer extends Player {

  double epsilon =
      0.0; // how often I choose a card randomly instead of using the rules to introduce some noise
  static Random rnd = new Random();

  public RuleBasedPlayer() {
    super(PlayerType.AI);
  }

  public RuleBasedPlayer(double epsilon) {
    super(PlayerType.AI);
    if (epsilon < 0 || epsilon > 1) {
      throw new IllegalArgumentException("Wrong epsilon value. Chose between 0 and 1.");
    }
    this.epsilon = epsilon;
  }

  @Override
  public Card playTurn(Game game) {
    threadDelay(game);
    if (game.isDiscardPhase()) return chooseStandardDiscardRuleBased(this);
    else {
      return pickCard(game, this, game.getRuleSet().getLegalMoves(game, this));
    }
  }
}
