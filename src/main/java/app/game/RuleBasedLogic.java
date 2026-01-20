package app.game;

import app.game.players.Player;
import app.game.state.Game;
import java.util.*;

public class RuleBasedLogic {

  /**
   * Picks a card to play using heuristic. It pick from a subset of legal moves of a player.
   *
   * @param game game state we are in.
   * @param playerToMove player that needs to pick a card to play.
   * @param moves moves always needs to contain a subset of legal cards that a player can play. Else
   *     throws an exception
   * @return a card chosen by the heuristics.
   */
  public static Card pickCard(Game game, Player playerToMove, List<Card> moves) {
    if (!new HashSet<>(game.getRuleSet().getLegalMoves(game, playerToMove)).containsAll(moves)) {
      throw new IllegalArgumentException(
          "Player " + playerToMove + " passed moves illegal to play!");
    }
    Card QofS = Card.get(CardSuit.SPADES, CardRank.QUEEN);
    Card AofS = Card.get(CardSuit.SPADES, CardRank.ACE);
    Card KofS = Card.get(CardSuit.SPADES, CardRank.KING);
    boolean unseenQofS =
        game.getCardTracker().getRemainingCardsSuit(CardSuit.SPADES, playerToMove).contains(QofS);
    List<Card> legalMoves = new ArrayList<>(moves);
    Utils.sortCards(legalMoves);
    // logic for when I'm not the first player
    if (!game.getPile().isEmpty()) {
      CardSuit leadingSuit = game.getPile().getFirst().getSuit();
      boolean followingSuit = false;
      for (Card c : legalMoves) {
        if (c.getSuit().equals(leadingSuit)) {
          followingSuit = true;
          break;
        }
      }
      if (followingSuit) {
        if (unseenQofS && leadingSuit == CardSuit.SPADES) { // Case 1 - Queen of spades danger
          // If I have Queen and someone played AofS or KofS I discard the QofS
          for (Card h : legalMoves) {
            if (h.equals(QofS)) {
              for (Card p : game.getPile()) {
                if (p.equals(AofS) || p.equals(KofS)) {
                  return h;
                }
              }
            }
          }
          int highestPileValue = 0;
          for (Card c : game.getPile()) {
            int val = c.getRank() == CardRank.ACE ? 14 : c.getRank().getValue();
            if (c.getSuit() == leadingSuit && val > highestPileValue) {
              highestPileValue = val;
            }
          }
          // I discard the highest Spade below the Highest Pile Val
          for (int i = highestPileValue; i > 1; i--) {
            for (Card c : legalMoves) {
              if (c.getRank().getValue() == i) {
                return c;
              }
            }
          }
          // otherwise return lowest spade
          return legalMoves.getLast();
        }
        // CASE 2 HEARTS
        if (leadingSuit == CardSuit.HEARTS) {
          List<Player> playersToMove = game.getPlayersToMove();
          if (playersToMove.isEmpty()) { // this means I'm the last player to move
            var pile = game.getPile();
            int highestRank = 0;
            for (Card c : pile) {
              if (c.getSuit().equals(CardSuit.HEARTS)) {
                int value = c.getRank() == CardRank.ACE ? 14 : c.getRank().getValue();
                if (value > highestRank) {
                  highestRank = value;
                }
              }
            }
            for (Card c : legalMoves) {
              byte rank = c.getRank() == CardRank.ACE ? 14 : c.getRank().getValue();
              if (rank < highestRank) {
                return c;
              }
            }
          }

          int dangerThreshold = computeDangerThreshold(game, leadingSuit, playerToMove);
          for (Card c : legalMoves) {
            int myVal =
                c.getRank() == CardRank.ACE
                    ? 14
                    : c.getRank().getValue(); // Handle Ace=14 logic here
            if (myVal < dangerThreshold) {
              return c; // This is your highest card that is strictly lower than the danger
            }
          }
        }
        // QofS gone and leadingSuit == Spades or Diamonds or Clubs
        int dangerThreshold = computeDangerThreshold(game, leadingSuit, playerToMove);
        for (Card c : legalMoves) {
          int myVal = c.getRank().getValue() == 1 ? 14 : c.getRank().getValue();
          if (myVal < dangerThreshold) {
            return c;
          }
        }
        // else return the lowest card of the leading suit - no better moves available
        return legalMoves.getLast();
      }
      /// Rest of the logic for NOT following the suit
      // get rid of QofS if possible
      for (Card c : legalMoves) {
        if (c.equals(Card.get(CardSuit.SPADES, CardRank.QUEEN))) {
          return c;
        }
      }
      // get rid of hearts if possible
      for (Card c : legalMoves) {
        if (c.getSuit().equals(CardSuit.HEARTS)) {
          return c;
        }
      }
      // void a suit. im computing which suit is the least cards
      Map<CardSuit, Integer> suitCounts = Utils.suitCounts(legalMoves);
      int min = Collections.min(suitCounts.values());
      for (var c : legalMoves) {
        if (suitCounts.get(c.getSuit()) == min) {
          return c;
        }
      }
    }
    /// I'm the first one to move
    // void suit if hearts are not broken
    if (!game.getHeartsBroken()) {
      Map<CardSuit, Integer> cardSuits = Utils.suitCounts(legalMoves);
      int min = Collections.min(cardSuits.values());
      if (cardSuits.containsKey(CardSuit.HEARTS)
          && cardSuits.get(CardSuit.HEARTS) == min
          && cardSuits.size() != 1) {
        cardSuits.remove(CardSuit.HEARTS);
        min = Collections.min(cardSuits.values());
      }

      for (int i = legalMoves.size() - 1; i >= 0; i--) {
        var c = legalMoves.get(i);
        if (c.getSuit() == CardSuit.HEARTS) continue;
        if (unseenQofS) {
          if (c.equals(QofS)) {
            continue;
          }
          if (c.equals(AofS)) {
            continue;
          }
          if (c.equals(KofS)) {
            continue;
          }
        }
        if (cardSuits.get(c.getSuit()) == min) {
          return c;
        }
      }
    }
    // return the lowest card possible
    for (int i = legalMoves.size() - 1; i >= 0; i--) {
      if (legalMoves.get(i).getSuit().equals(CardSuit.HEARTS)) {
        continue;
      }
      return legalMoves.get(i);
    }
    return legalMoves.getLast();
  }

  /**
   * Returns the highest value of a Card that can be played not to take the trick.
   *
   * @param game game
   * @param suit which suit we are interested in
   * @param playerToMove player to move
   * @return val of the highest card we can play and not take the trick
   */
  private static int computeDangerThreshold(Game game, CardSuit suit, Player playerToMove) {
    // Remaining cards in a game that I don't see
    List<Card> remCards = game.getCardTracker().getRemainingCardsSuit(suit, playerToMove);

    int dangerThreshold =
        remCards.isEmpty() ? Integer.MAX_VALUE : remCards.getFirst().getRank().getValue();
    if (dangerThreshold == 1) dangerThreshold = 14; // ACE case
    for (Card c : game.getPile()) {
      if (c.getSuit() != suit) continue;
      int value = c.getRank() == CardRank.ACE ? 14 : c.getRank().getValue();
      if (value > dangerThreshold) {
        dangerThreshold = value;
      }
    }
    return dangerThreshold;
  }

  public static Card chooseStandardDiscardRuleBased(Player playerToMove) {
    if (playerToMove.getHand().isEmpty()) {
      throw new IllegalStateException("Cannot choose discard card based on empty hand!");
    }
    // Get rid of the possibility of taking QofS, therefore discard QofS or higher Spades if exist
    Card QofS = Card.get(CardSuit.SPADES, CardRank.QUEEN);
    Card AofS = Card.get(CardSuit.SPADES, CardRank.ACE);
    Card KofS = Card.get(CardSuit.SPADES, CardRank.KING);
    var hand = new ArrayList<>(playerToMove.getHand());
    if (hand.contains(QofS)) {
      return QofS;
    }
    if (hand.contains(AofS)) {
      return AofS;
    }
    if (hand.contains(KofS)) {
      return KofS;
    }

    // If few cards (<=3) of one suit discard suit,
    // so then bot can not follow the suit and discard penalty cards
    Map<CardSuit, Integer> suitCounts = Utils.suitCounts(playerToMove.getHand());
    int min = Collections.min(suitCounts.values());
    if (min <= 3) {
      for (var c : playerToMove.getHand()) {
        if (suitCounts.get(c.getSuit()) == min) {
          return c;
        }
      }
    }

    // Discard high hearts
    for (Card c : playerToMove.getHand()) {
      int cardVal = c.getRank() == CardRank.ACE ? 14 : c.getRank().getValue();
      if (c.getSuit().equals(CardSuit.HEARTS) && cardVal > 7) return c;
    }
    // if no hearts just discard high cards
    for (Card c : playerToMove.getHand()) {
      return c;
    }
    // If no card to discard return null -> means there was some bug
    return null;
  }

  public static Card chooseMoonDiscardRuleBased(Player playerToMove) {
    if (playerToMove.getHand().isEmpty()) {
      throw new IllegalStateException("Cannot choose discard card based on empty hand!");
    }
    var hand = playerToMove.getHand();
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
}
