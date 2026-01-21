package app.DataCollection;

import app.game.Card;
import app.game.CardRank;
import app.game.CardSuit;
import java.util.Arrays;
import java.util.List;

public class MoonFeatureEncoder {

  private static final CardRank[] POWER_RANKS = {
    CardRank.ACE, CardRank.KING, CardRank.QUEEN, CardRank.JACK
  };

  public static double[] encode(List<Card> hand) {
    double[] features = new double[30];
    int idx = 0;
    int[] power = MoonFeatureEncoder.power16(hand);
    for (int v : power) features[idx++] = v;
    int[] suits = MoonFeatureEncoder.suitCounts4(hand);
    for (int v : suits) features[idx++] = v;
    features[idx++] = MoonFeatureEncoder.longSuitCount(hand);
    features[idx++] = MoonFeatureEncoder.numVoidSuits(hand);
    features[idx++] = MoonFeatureEncoder.uselessCards(hand);
    features[idx++] = MoonFeatureEncoder.numHighCards(hand);
    features[idx++] = MoonFeatureEncoder.numAces(hand);
    features[idx++] = MoonFeatureEncoder.numKings(hand);
    int[] seqs = MoonFeatureEncoder.unbeatableSequenceCounts(hand);
    for (int v : seqs) features[idx++] = v;
    return features;
  }

  public static int[] power16(List<Card> hand) {
    if (hand.isEmpty()) throw new IllegalArgumentException("hand is empty");
    int[] power16 = new int[16];
    for (int i = 0; i < CardSuit.values().length; i++) {
      for (int j = 0; j < POWER_RANKS.length; j++) {
        CardSuit s = CardSuit.values()[i];
        CardRank r = POWER_RANKS[j];
        if (hand.contains(Card.get(s, r))) power16[i * POWER_RANKS.length + j] = 1;
      }
    }
    return power16;
  }

  public static int[] suitCounts4(List<Card> hand) {
    if (hand.isEmpty()) throw new IllegalArgumentException("hand is empty");
    int[] suitsCount = new int[CardSuit.values().length];
    for (CardSuit s : CardSuit.values()) {
      int cnt = 0;
      for (Card c : hand) {
        if (c.getSuit() == s) cnt++;
      }
      suitsCount[s.ordinal()] = cnt;
    }
    return suitsCount;
  }

  public static int longSuitCount(List<Card> hand) {
    if (hand.isEmpty()) throw new IllegalArgumentException("hand is empty");
    var suitsCount = suitCounts4(hand);
    int max = suitsCount[0];
    for (int i = 1; i < suitsCount.length; i++) {
      max = Math.max(max, suitsCount[i]);
    }
    return max;
  }

  public static int numVoidSuits(List<Card> hand) {
    if (hand.isEmpty()) throw new IllegalArgumentException("hand is empty");
    var suitsCount = suitCounts4(hand);
    int cnt = 0;
    for (int sCnt : suitsCount) {
      if (sCnt == 0) cnt++;
    }
    return cnt;
  }

  public static int uselessCards(List<Card> hand) {
    if (hand.isEmpty()) throw new IllegalArgumentException("hand is empty");
    int cnt = 0;
    for (Card c : hand) {
      if (c.getSuit() == CardSuit.HEARTS) continue;
      int rank = c.getRank() == CardRank.ACE ? 14 : c.getRank().getValue();
      if (rank < 9) continue;
      cnt++;
    }
    return cnt;
  }

  public static int numHighCards(List<Card> hand) {
    if (hand.isEmpty()) throw new IllegalArgumentException("hand is empty");
    int cnt = 0;
    for (Card c : hand) {
      if (c.getRank() == CardRank.ACE) cnt++;
      if (c.getRank() == CardRank.KING) cnt++;
      if (c.getRank() == CardRank.QUEEN) cnt++;
      if (c.getRank() == CardRank.JACK) cnt++;
    }
    return cnt;
  }

  public static int numAces(List<Card> hand) {
    if (hand.isEmpty()) throw new IllegalArgumentException("hand is empty");
    int cnt = 0;
    for (Card c : hand) {
      if (c.getRank() == CardRank.ACE) cnt++;
    }
    return cnt;
  }

  public static int numKings(List<Card> hand) {
    if (hand.isEmpty()) throw new IllegalArgumentException("hand is empty");
    int cnt = 0;
    for (Card c : hand) {
      if (c.getRank() == CardRank.KING) cnt++;
    }
    return cnt;
  }

  public static int[] unbeatableSequenceCounts(List<Card> hand) {
    int len[] = new int[4];
    Arrays.fill(len, CardRank.values().length);
    var cardRanksSorted = CardRank.getCardRanksFromAceTo2();
    for (int i = 0; i < CardSuit.values().length; i++) {
      for (int j = 0; j < cardRanksSorted.size(); j++) {
        if (!hand.contains(Card.get(CardSuit.values()[i], cardRanksSorted.get(j)))) {
          len[i] = j;
          break;
        }
      }
    }
    return len;
  }
}
