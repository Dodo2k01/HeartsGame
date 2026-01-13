package app.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Card implements Comparable<Card>, Cloneable {
  private CardSuit suit;
  private CardRank rank;

  private static final Card[] CACHE = new Card[52];
  public static final long[] SUIT_MASKS = new long[4];

  static {
    int i = 0;
    for (CardSuit suit : CardSuit.values()) {
      for (CardRank rank : CardRank.values()) {
        CACHE[i++] = new Card(suit, rank);
      }
    }
    for (int j = 0; j < 4; j++) {
      SUIT_MASKS[j] = ((1L << 13) - 1L) << (j * 13);
    }
  }

  private Card(CardSuit suit, CardRank rank) {
    this.suit = suit;
    this.rank = rank;
  }

  public static Card get(CardSuit suit, CardRank rank) {
    return CACHE[(suit.ordinal() * CardRank.values().length) + rank.ordinal()];
  }

  public static Card getByIndex(int index) {
    if (index < 0 || index >= CACHE.length) {
      throw new IllegalArgumentException("Index out of bounds for a card");
    }
    return CACHE[index];
  }

  public static List<Card> getFullDeck() {
    return new ArrayList<>(List.of(CACHE));
  }

  public int toIndex() {
    return this.getSuit().ordinal() * CardRank.values().length + this.getRank().ordinal();
  }

  /**
   * Gets the suit of the card.
   *
   * @return The suit of the card.
   */
  public CardSuit getSuit() {
    return this.suit;
  }

  /**
   * Gets the rank of the card.
   *
   * @return
   */
  public CardRank getRank() {
    return this.rank;
  }

  /**
   * Gets a short string representation of the card.
   *
   * @return A short string representation of the card.
   */
  public String getShortName() {
    String name =
        switch (this.rank) {
          case TEN -> "T";
          case JACK -> "J";
          case QUEEN -> "Q";
          case KING -> "K";
          case ACE -> "A";
          default -> Byte.toString(this.rank.getValue());
        };
    return this.suit.getSymbol() + name;
  }

  /**
   * Compares two cards by their value.
   *
   * @param o The card to compare to.
   * @return The difference between the values of the two cards.
   */
  @Override
  public int compareTo(Card o) {
    return this.rank.compareTo(o.rank);
  }

  /**
   * Checks if two cards are the same.
   *
   * @param o The object to compare to.
   * @return True if the cards are the same, false otherwise.
   */
  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Card card = (Card) o;
    return this.suit == card.suit && this.rank == card.rank;
  }

  @Override
  public int hashCode() {
    return Objects.hash(this.suit, this.rank);
  }

  @Override
  public Card clone() {
    return this;
  }

  @Override
  public String toString() {
    return String.format("%s of %s", this.rank.getName(), this.suit.getName());
  }
}
