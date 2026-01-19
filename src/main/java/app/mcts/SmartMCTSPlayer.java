package app.mcts;

import app.DataCollection.ProbabilityRunner;
import app.game.Card;
import app.game.CardRank;
import app.game.CardSuit;
import app.game.players.MCTSPlayer;
import app.game.players.Player;
import app.game.state.Game;
import app.game.state.GameSimulation;
import app.mcts.strategies.reward.MoonRewardStrategy;
import app.mcts.strategies.reward.StandardRewardStrategy;
import java.util.List;
import java.util.Map;

public class SmartMCTSPlayer extends MCTSPlayer {

  public SmartMCTSPlayer(ISMCTS evaluation) {
    super(evaluation);
  }

  @Override
  public Card playTurn(Game game) {
    boolean moonShotStillPossible = isMoonShotPossible(game);

    boolean moonShotLikely = evaluateMoon(game);

    if (game.isDiscardPhase() && moonShotStillPossible && moonShotLikely) {
      if (this.getHand().isEmpty()) {
        throw new IllegalStateException("Hand is empty for the Smart MCTS player");
      }
      return getMoonShootDiscards(this.getHand());
    }
    // TODO estimate the probability of a moon shot and include it in the calculations.
    // for an adaptive strategy depending on the current game score(losing badly -> more inclined to
    // shoot the moon)
    // this is the job for the ML decision tree

    if (moonShotStillPossible && moonShotLikely) {
      if (!(this.getEvaluation().getMyRewardStrategy() instanceof MoonRewardStrategy)) {
        this.getEvaluation().setMyRewardStrategy(new MoonRewardStrategy());
      }
    } else {
      if (this.getEvaluation().getMyRewardStrategy() instanceof MoonRewardStrategy) {
        this.getEvaluation().setMyRewardStrategy(new StandardRewardStrategy());
      }
    }
    return super.playTurn(game);
  }

  private boolean isMoonShotPossible(Game game) {
    for (Player p : game.getPlayers()) {
      if (p.equals(this)) continue;
      if (game.getRuleSet().sumPenalties(p) > 0) return false;
    }
    return true;
  }

  public Card getMoonShootDiscards(List<Card> hand) {
    // Find longest non-heart suit
    // Keep the suit to run the table
    Map<CardSuit, Integer> counts = app.game.Utils.suitCounts(hand);
    CardSuit runSuit = null;
    int maxLen = -1;
    for (CardSuit s : CardSuit.values()) {
      if (s == CardSuit.HEARTS) continue;
      if (counts.getOrDefault(s, 0) > maxLen) {
        maxLen = counts.getOrDefault(s, 0);
        runSuit = s;
      }
    }
    Card best = null;
    int bestScore = Integer.MIN_VALUE;

    for (Card c : hand) {
      int score = 0;

      if (c.getSuit() == CardSuit.HEARTS) score -= 100;
      if (c.getSuit() == CardSuit.SPADES && c.getRank() == CardRank.QUEEN) score -= 200;

      if (c.getRank() == CardRank.ACE || c.getRank() == CardRank.KING) score -= 50;
      if (c.getRank() == CardRank.QUEEN) score -= 15;

      if (c.getSuit() == runSuit) score -= 20;

      if (c.getSuit() != CardSuit.HEARTS && c.getSuit() != runSuit) {
        int val = (c.getRank() == CardRank.ACE) ? 14 : c.getRank().getValue();
        score += (15 - val);
      }

      if (best == null || score > bestScore) {
        best = c;
        bestScore = score;
      }
    }
    return best;
  }

  private int getMyIdx(Game game){
    for (int i = 0; i<game.getPlayers().length; i++){
      if (game.getPlayers()[i].equals(this)) return i;
    }
    return -1;
  }
}
