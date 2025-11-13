package app.game;

public class Card implements Comparable<Card>, Cloneable {
  private CardSuit suit;
  private CardRank rank;

  public Card(CardSuit suit, CardRank rank) {
    this.suit = suit;
    this.rank = rank;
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
    return this.suit.equals(card.suit) && this.rank.equals(card.rank);
  }

  @Override
  public Card clone() {
    try {
      return (Card) super.clone();
    } catch (CloneNotSupportedException e) {
      throw new RuntimeException(e);
    }
  }

  @Override
  public String toString() {
    return String.format("%s of %s", this.rank.getName(), this.suit.getName());
  }

  public static void main(String[] args) {
    Card ace = new Card(CardSuit.SPADES, CardRank.ACE);
    Card jack = new Card(CardSuit.SPADES, CardRank.JACK);
    System.out.println(ace.getRank().getValue());
    System.out.printf("I'm comparing ace to jack %d%n", ace.compareTo(jack));
  }
}

