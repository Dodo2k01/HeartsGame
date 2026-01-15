package app.game.ISMCTSPlayer;

import app.game.*;
import app.game.GameState.Game;
import app.game.ISMCTSPlayer.Strategies.MoonRewardStrategy;
import app.game.ISMCTSPlayer.Strategies.StandardRewardStrategy;
import app.game.RuleBased.RuleBasedLogic;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SmartMCTSPlayer extends MCTSPlayer {

  public SmartMCTSPlayer(ISMCTS evaluation) {
    super(evaluation);
  }

  @Override
  public Card playTurn(Game game) {
    boolean moonShotStillPossible = isMoonShotPossible(game);

    boolean moonShotLikely = true;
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
    Card playedCard;
    if (game.isDiscardPhase()) {
      playedCard = getMoonShootDiscards(this.getHand()).get(0);
    }
    else {
      try {
        playedCard = this.getEvaluation().evaluate(game, this);
      } catch (Exception e) {
        e.printStackTrace();
        throw new IllegalStateException("Failed to find the best move.", e);
      }
    }
      return playedCard;
  }

  private boolean isMoonShotPossible(Game game) {
    for (Player p : game.getPlayers()) {
      if (p.equals(this)) continue;
      if (game.getRuleSet().sumPenalties(p) > 0) return false;
    }
    return true;
  }

  public List<Card> getMoonShootDiscards(List<Card> hand) {
    // Find longest non-heart suit
    // Keep the suit to run the table
    Map<CardSuit, Integer> counts = UtilsCards.suitCounts(hand);
    CardSuit runSuit = null;
    int maxLen = -1;
    for (CardSuit s : CardSuit.values()) {
      if (s == CardSuit.HEARTS) continue;
      if (counts.getOrDefault(s, 0) > maxLen) {
        maxLen = counts.getOrDefault(s, 0);
        runSuit = s;
      }
    }
    // Score every card. Higher score = Better to Discard
    // Lower score = Keep
    Map<Card, Integer> discardScores = new HashMap<>();
    for (Card c : hand) {
      int score = 0;

      // Dont pass point cards
      if (c.getSuit() == CardSuit.HEARTS) score -= 100; // Never pass hearts
      if (c.getSuit() == CardSuit.SPADES && c.getRank() == CardRank.QUEEN) score -= 200; // Protect the Queen

      // Keep High Cards (Control) - Ace/King are gold
      if (c.getRank().ordinal() >= CardRank.KING.ordinal()) score -= 50;

      // Keep the Long Suit
      if (c.getSuit() == runSuit) score -= 20;

      // Heavily penalize keeping low cards in short suits
      if (c.getSuit() != CardSuit.HEARTS && c.getSuit() != runSuit) {
        score += (15 - c.getRank().ordinal());
      }

      discardScores.put(c, score);
    }

    // Sort by Score Descending (Trash first)
    return discardScores.entrySet().stream()
            .sorted(Map.Entry.<Card, Integer>comparingByValue().reversed())
            .limit(3)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
  }

}
