package app.game;

public enum CardRank {
  ACE("Ace"),
  TWO("Two"),
  THREE("Three"),
  FOUR("Four"),
  FIVE("Five"),
  SIX("Six"),
  SEVEN("Seven"),
  EIGHT("Eight"),
  NINE("Nine"),
  TEN("Ten"),
  JACK("Jack"),
  QUEEN("Queen"),
  KING("King");

  private String name;

  /**
   * Initializes the card rank with a name.
   *
   * @param name The name of the card rank.
   */
  private CardRank(String name) {
    this.name = name;
  }

  /**
   * Gets the name of the card rank.
   *
   * @return The name of the card rank.
   */
  public String getName() {
    return this.name;
  }

  /**
   * Gets the value of the card rank. Note that the value of the card rank is 1-13, where 1 is ace,
   * 11 is jack, 12 is queen, and 13 is king.
   *
   * @return The value of the card rank..
   */
  public byte getValue() {
    return (byte) (this.ordinal() + 1);
  }

  /**
   * Gets the CardRank for a given value.
   *
   * @param value The value of the card rank.
   * @return The CardRank for the given value.
   */
  public static CardRank getCardRank(byte value) {
    if (value < 1 || value > 13) {
      throw new IllegalArgumentException(
          "Value must be in [1, 13]. Note that 11, 12, and 13 are jack, queen, and king respectively.");
    }
    return CardRank.values()[value - 1];
  }
}
