package app.mcts;

import app.game.Card;
import app.game.CardRank;
import app.game.CardSuit;
import app.game.players.MCTSPlayer;
import app.game.players.Player;
import app.game.state.Game;
import app.mcts.strategies.reward.MoonRewardStrategy;
import app.mcts.strategies.reward.StandardRewardStrategy;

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
    if(game.isDiscardPhase()){
      return getMoonShootDiscards(this.getHand()).get(0);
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

  public List<Card> getMoonShootDiscards(List<Card> hand) {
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
            .limit(1)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
  }

}
