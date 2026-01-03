package app.game.TerminalPlayable;

import app.game.*;
import app.game.GameState.Game;

import java.util.List;
import java.util.Scanner;

public class HumanPlayer extends Player {

  private static final Scanner scanner = new Scanner(System.in);

  public HumanPlayer() {
    super(PlayerType.HUMAN);
  }

  private void displayTrick(Game game) {
    System.out.println("\n" + "Current trick: ");
    for (Card card : game.getPile()) {
      System.out.print(card.getShortName() + ", ");
    }
  }

  @Override
  public Card playTurn(Game game) {
    while (true) {
      System.out.println();
      System.out.println(this.getPlayerName() + "'s turn. Choose a card to play: ");
      this.displayAllowedCards(game);
      displayTrick(game);

      System.out.println(); // Add newline after cards

      String input = getCardInput();
      Card card = parseCard(input);

      if (card != null && this.hasCard(card)) {
        return this.getHand().stream().filter(card::equals).findFirst().get();
      } else if (card == null) {
        System.out.println("You don't have that card in your hand. Please choose again.");
      }
      // If card is null, parseCard already printed an error message
    }
  }

  private Card parseCard(String cardInput) {
    if (cardInput.length() != 2) {
      System.out.println(
          "Invalid card input. For example '9 of Spades' should look like: 'S9' and '10 of Diamonds' would be 'DT'");
      return null;
    }

    CardSuit cardSuit =
        switch (cardInput.charAt(0)) {
          case 'S' -> CardSuit.SPADES;
          case 'C' -> CardSuit.CLUBS;
          case 'D' -> CardSuit.DIAMONDS;
          case 'H' -> CardSuit.HEARTS;
          default -> {
            System.out.println("Invalid suit character: " + cardInput.charAt(0));
            yield null;
          }
        };

    if (cardSuit == null) {
      return null;
    }

    CardRank cardRank =
        switch (cardInput.charAt(1)) {
          case 'A' -> CardRank.ACE;
          case '1' -> CardRank.ACE;
          case 'K' -> CardRank.KING;
          case 'Q' -> CardRank.QUEEN;
          case 'J' -> CardRank.JACK;
          case 'T' -> CardRank.TEN;
          case '9' -> CardRank.NINE;
          case '8' -> CardRank.EIGHT;
          case '7' -> CardRank.SEVEN;
          case '6' -> CardRank.SIX;
          case '5' -> CardRank.FIVE;
          case '4' -> CardRank.FOUR;
          case '3' -> CardRank.THREE;
          case '2' -> CardRank.TWO;
          default -> {
            System.out.println("Invalid rank character: " + cardInput.charAt(1));
            yield null;
          }
        };

    if (cardRank == null) {
      return null;
    }

    // Return the parsed card regardless of whether it's in hand
    // The calling method will check if it's valid
    return Card.get(cardSuit, cardRank);
  }

  private void displayAllowedCards(Game game) {
    List<Card> allowedCards =
        this.getHand().stream()
            .filter(card -> game.getRuleSet().canPlayCard(game, this, card))
            .toList();

    for (Card allowedCard : allowedCards) {
      System.out.print(allowedCard.getShortName() + ", ");
    }
  }

  public static String getCardInput() {
    System.out.println("Choose a card to play: ");
    return scanner.nextLine().trim().toUpperCase();
  }
}
