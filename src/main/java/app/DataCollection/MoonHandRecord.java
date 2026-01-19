package app.DataCollection;

import app.game.CardRank;
import app.game.CardSuit;
import app.game.players.Player;
import java.util.*;

public class MoonHandRecord extends RecordML {
  private static final String FILE_NAME = "data/moon_hand_record_training_corrected.csv";

  private final String roundID;
  private final int playerIdx;

  // PRE DISCARD VALUES
  private int[] playersHandsDiscard_pre;
  private int[] suitCounts_pre;
  private int longestSuitCount_pre;
  private int numVoidSuits_pre;
  private int uselessCardsNum_pre; // Cards that suit is not hearts and rank < 9
  private int numHighCards_pre; // Cards rank: A,K,Q,J
  private int numberAces_pre;
  private int numberKings_pre;
  private int[]
      unbeatableSequenceCount_pre; // a sequence in a suit such that it is unbroken from the
  // A->K->Q->...->2

  // POST DISCARD VALUES
  private int[] playersHandsDiscard_post;
  private int[] suitCounts_post;
  private int longestSuitCount_post;
  private int numVoidSuits_post;
  private int uselessCardsNum_post; // Cards that suit is not hearts and rank < 9
  private int numHighCards_post;
  private int numberAces_post;
  private int numberKings_post;
  private int[] unbeatableSequenceCount_post;

  // OUTCOMES
  private double successfulMoonAttempt;
  private double avgPenalties;

  public MoonHandRecord(String roundID, int playerIdx) {
    super(UUID.randomUUID().toString());
    this.roundID = roundID;
    this.playerIdx = playerIdx;
  }

  @Override
  protected String getFileName() {
    return FILE_NAME;
  }

  public void setOutcome(double moonSuccessRate, double avgPenalties) {
    this.successfulMoonAttempt = moonSuccessRate;
    this.avgPenalties = avgPenalties;
  }
  public double getSuccessfulMoonAttempt() {
    return successfulMoonAttempt;
  }
  public double getAvgPenalties() {
    return avgPenalties;
  }

  protected void setPre(Player p) {
    var hand = p.getHand();
    this.playersHandsDiscard_pre = MoonFeatureEncoder.power16(hand);
    this.suitCounts_pre = MoonFeatureEncoder.suitCounts4(hand);
    this.longestSuitCount_pre = MoonFeatureEncoder.longSuitCount(hand);
    this.numVoidSuits_pre = MoonFeatureEncoder.numVoidSuits(hand);
    this.uselessCardsNum_pre = MoonFeatureEncoder.uselessCards(hand);
    this.numHighCards_pre = MoonFeatureEncoder.numHighCards(hand);
    this.numberAces_pre = MoonFeatureEncoder.numAces(hand);
    this.numberKings_pre = MoonFeatureEncoder.numKings(hand);
    this.unbeatableSequenceCount_pre = MoonFeatureEncoder.unbeatableSequenceCounts(hand);
  }

  protected void setPost(Player p) {
    var hand = p.getHand();
    this.playersHandsDiscard_post = MoonFeatureEncoder.power16(hand);
    this.suitCounts_post = MoonFeatureEncoder.suitCounts4(hand);
    this.longestSuitCount_post = MoonFeatureEncoder.longSuitCount(hand);
    this.numVoidSuits_post = MoonFeatureEncoder.numVoidSuits(hand);
    this.uselessCardsNum_post = MoonFeatureEncoder.uselessCards(hand);
    this.numHighCards_post = MoonFeatureEncoder.numHighCards(hand);
    this.numberAces_post = MoonFeatureEncoder.numAces(hand);
    this.numberKings_post = MoonFeatureEncoder.numKings(hand);
    this.unbeatableSequenceCount_post = MoonFeatureEncoder.unbeatableSequenceCounts(hand);
  }

  @Override
  protected String toCSV() {
    Objects.requireNonNull(playersHandsDiscard_pre);
    Objects.requireNonNull(playersHandsDiscard_post);
    StringBuilder sb = new StringBuilder();
    sb.append(getRecordID()).append(",");
    sb.append(roundID).append(",");
    sb.append(playerIdx).append(",");
    for (int i = 0; i < playersHandsDiscard_pre.length; i++) {
      sb.append(playersHandsDiscard_pre[i]).append(",");
    }
    for (int i = 0; i < suitCounts_pre.length; i++) {
      sb.append(suitCounts_pre[i]).append(",");
    }
    sb.append(longestSuitCount_pre).append(",");
    sb.append(numVoidSuits_pre).append(",");
    sb.append(uselessCardsNum_pre).append(",");
    sb.append(numHighCards_pre).append(",");
    sb.append(numberAces_pre).append(",");
    sb.append(numberKings_pre).append(",");
    for (int i = 0; i < unbeatableSequenceCount_pre.length; i++) {
      sb.append(unbeatableSequenceCount_pre[i]).append(",");
    }
    for (int i = 0; i < playersHandsDiscard_post.length; i++) {
      sb.append(playersHandsDiscard_post[i]).append(",");
    }
    for (int i = 0; i < suitCounts_post.length; i++) {
      sb.append(suitCounts_post[i]).append(",");
    }
    sb.append(longestSuitCount_post).append(",");
    sb.append(numVoidSuits_post).append(",");
    sb.append(uselessCardsNum_post).append(",");
    sb.append(numHighCards_post).append(",");
    sb.append(numberAces_post).append(",");
    sb.append(numberKings_post).append(",");
    for (int i = 0; i < unbeatableSequenceCount_post.length; i++) {
      sb.append(unbeatableSequenceCount_post[i]).append(",");
    }
    String outcome1 = String.format(Locale.US, "%.2f", successfulMoonAttempt);
    sb.append(outcome1).append(",");
    String outcome2 = String.format(Locale.US, "%.2f", avgPenalties);
    sb.append(outcome2).append(",");
    if (sb.length() > 0 && sb.charAt(sb.length() - 1) == ',') {
      sb.deleteCharAt(sb.length() - 1);
    }
    return sb.toString();
  }

  private static void appendCardsHeader(StringBuilder sb, String suffix) {
    List<CardRank> high4Ranks = CardRank.getCardRanksFromAceTo2().subList(0, 4);
    for (CardSuit suit : CardSuit.values()) {
      for (CardRank rank : high4Ranks) {
        sb.append(rank.name())
            .append("_")
            .append(suit.name())
            .append("_")
            .append(suffix)
            .append(",");
      }
    }
  }

  private static void appendSuitCountsHeader(StringBuilder sb, String suffix) {
    for (CardSuit suit : CardSuit.values()) {
      sb.append(suit.name()).append("_").append(suffix).append("_cnt,");
    }
  }

  private static void appendSequenceHeader(StringBuilder sb, String suffix) {
    for (CardSuit suit : CardSuit.values()) {
      sb.append(suit.name()).append("_").append(suffix).append("_seq_cnt,");
    }
  }

  @Override
  protected String getCSVHeader() {
    StringBuilder sb = new StringBuilder();
    sb.append("RecordID,");
    sb.append("RoundID,");
    sb.append("PlayerIdx,");
    // Pre
    appendCardsHeader(sb, "pre");
    appendSuitCountsHeader(sb, "pre");
    sb.append("longestSuitCount_pre,");
    sb.append("numVoidSuits_pre,");
    sb.append("uselessCardsNum_pre,");
    sb.append("numHighCards_pre,");
    sb.append("numberAces_pre,");
    sb.append("numberKings_pre,");
    appendSequenceHeader(sb, "pre");
    // Post
    appendCardsHeader(sb, "post");
    appendSuitCountsHeader(sb, "post");
    sb.append("longestSuitCount_post,");
    sb.append("numVoidSuits_post,");
    sb.append("uselessCardsNum_post,");
    sb.append("numHighCards_post,");
    sb.append("numberAces_post,");
    sb.append("numberKings_post,");
    appendSequenceHeader(sb, "post");
    sb.append("moonSuccessRate,");
    sb.append("avgPenalties,");
    if (sb.length() > 0 && sb.charAt(sb.length() - 1) == ',') {
      sb.deleteCharAt(sb.length() - 1);
    }
    return sb.toString();
  }
}
