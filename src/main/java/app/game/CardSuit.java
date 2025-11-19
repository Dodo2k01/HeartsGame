package app.game;

public enum CardSuit {
  HEARTS("Hearts", "♥"),
  DIAMONDS("Diamonds", "♦"),
  CLUBS("Clubs", "♣"),
  SPADES("Spades", "♠");

  private String name;
  private String symbol;

  private CardSuit(String name, String symbol) {
    this.name = name;
    this.symbol = symbol;
  }

  public String getName() {
    return this.name;
  }

  public String getSymbol() {
    return this.symbol;
  }

  @Override
  public String toString() {
    return this.name;
  }

}
