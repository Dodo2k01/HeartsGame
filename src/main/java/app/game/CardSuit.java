package app.game;

public enum CardSuit {
  HEARTS("Hearts"),
  DIAMONDS("Diamonds"),
  CLUBS("Clubs"),
  SPADES("Spades");

  private String name;

  private CardSuit(String name) {
    this.name = name;
  }

  public String getName() {
    return this.name;
  }
}
