package app.DataCollection;

import app.game.Card;
import app.game.CardRank;
import app.game.CardSuit;
import app.game.UtilsCards;

import java.util.List;
import java.util.UUID;

public class MoonHandRecord extends RecordML {
  private static final String FILE_NAME = "data/moon_hand_record_training.csv";
  private final String recordID;
  private final String roundID;
//  private final int trickNumber;
  private int[] playersHandsPreDiscard;
//  private int[] discardedCards;
  private int[] suitCounts;
  private int longestSuitCount;
  private int numVoidSuits;
  private int uselessCardsNum; //Cards that suit is not hearts and rank < 9
  private int numberAces;
  private int numberKings;
  private int[] unbeatableSequenceCount; //a sequence in a suit such that it is unbroken from the A->K->Q->...->2
  private int successfulMoonAttempt;

  public MoonHandRecord(String roundID) {
    this.recordID = UUID.randomUUID().toString();
    this.roundID = roundID;
  }

  @Override
  protected String getFileName() {
    return FILE_NAME;
  }

  public void setPlayerHandPreDiscard(int[] playersHandsPreDiscard) {
    this.playersHandsPreDiscard = playersHandsPreDiscard;
  }

  public void setSuitCounts(int[] suitCounts) {
    this.suitCounts = suitCounts;
  }

  public void setLongestSuitCount(int longestSuitCount) {
    this.longestSuitCount = longestSuitCount;
  }

  public void setNumVoidSuits(int numVoidSuits) {
    this.numVoidSuits = numVoidSuits;
  }

  public void setUselessCardsNum(int uselessCardsNum) {
    this.uselessCardsNum = uselessCardsNum;
  }

  public void setNumberAces(int numberAces) {
    this.numberAces = numberAces;
  }

  public void setNumberKings(int numberKings) {
    this.numberKings = numberKings;
  }

  public void setUnbeatableSequenceCount(int[] unbeatableSequenceCount) {
    this.unbeatableSequenceCount = unbeatableSequenceCount;
  }

//  public void setDiscardedCards(int[] discardedCards) {
//    this.discardedCards = discardedCards;
//  }

  public void setSuccessfulMoonAttempt(int successfulMoonAttempt) {
    this.successfulMoonAttempt = successfulMoonAttempt;
  }

//  protected String toCSV() {
//    StringBuilder str = new StringBuilder();
//    str.append(recordID).append(",");
//    str.append(roundID).append(",");
//    for (int i = 0; i < playersHandsPreDiscard.length; i++) {
//      str.append(playersHandsPreDiscard[i]).append(",");
//    }
//    for (int i = 0; i < discardedCards.length; i++) {
//      str.append(discardedCards[i]).append(",");
//    }
//    str.append(successfulMoonAttempt);
//    if (str.length() > 0 && str.charAt(str.length() - 1) == ',') {
//      str.deleteCharAt(str.length() - 1);
//    }
//    return str.toString();
//  }

  @Override
  protected String toCSV() {
    StringBuilder sb = new StringBuilder();
    sb.append(recordID).append(",");
    sb.append(roundID).append(",");
    for (int i = 0; i < playersHandsPreDiscard.length; i++) {
      sb.append(playersHandsPreDiscard[i]).append(",");
    }
    for (int i = 0; i < suitCounts.length; i++) {
      sb.append(suitCounts[i]).append(",");
    }
    sb.append(longestSuitCount).append(",");
    sb.append(numVoidSuits).append(",");
    sb.append(uselessCardsNum).append(",");
    sb.append(numberAces).append(",");
    sb.append(numberKings).append(",");
    for (int i = 0; i < unbeatableSequenceCount.length; i++) {
      sb.append(unbeatableSequenceCount[i]).append(",");
    }
    sb.append(successfulMoonAttempt).append(",");
    if (sb.length() > 0 && sb.charAt(sb.length() - 1) == ',') {
      sb.deleteCharAt(sb.length() - 1);
    }
    return sb.toString();
  }

  private static void appendSuitCountsHeader(StringBuilder sb) {
    for (CardSuit suit : CardSuit.values()) {
      sb.append(suit.name()).append("_cnt,");
    }
  }

  private static void appendSequenceHeader(StringBuilder sb) {
    for (CardSuit suit : CardSuit.values()) {
      sb.append(suit.name()).append("_seq_cnt,");
    }
  }

  private static void appendCardsHeader(StringBuilder sb) {
    List<CardRank> high4Ranks = UtilsCards.getCardRanksFromAceTo2().subList(0, 4);
    for(CardSuit suit : CardSuit.values()) {
      for(CardRank rank : high4Ranks) {
        sb.append(rank.name()).append("_").append(suit.name()).append(",");
      }
    }
  }

  @Override
  protected String getCSVHeader() {
    StringBuilder sb = new StringBuilder();
    sb.append("RecordID,");
    sb.append("RoundID,");
    appendCardsHeader(sb);
    appendSuitCountsHeader(sb);
    sb.append("longestSuitCount,");
    sb.append("numVoidSuits,");
    sb.append("uselessCardsNum,");
    sb.append("numberAces,");
    sb.append("numberKings,");
    appendSequenceHeader(sb);
    sb.append("moonSuccess,");
    if (sb.length() > 0 && sb.charAt(sb.length() - 1) == ',') {
      sb.deleteCharAt(sb.length() - 1);
    }
    return sb.toString();
  }
}

