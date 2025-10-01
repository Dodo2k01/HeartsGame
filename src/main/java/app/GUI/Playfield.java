package app.GUI;

import app.game.Card;
import app.game.CardRank;
import app.game.CardSuit;
import java.util.Locale;
import java.util.function.Consumer;
import javafx.beans.value.ChangeListener;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class Playfield {

  private int numHumans;
  private int numAI;
  private Consumer<Card> cardClickHandler;
  // Decks that the players/ai have in hand
  private String deckPlayer1;
  private String deckPlayer2;
  private String deckPlayer3;
  private String deckPlayer4;
  // Cards that the players/ai have taken
  private String takenPlayer1;
  private String takenPlayer2;
  private String takenPlayer3;
  private String takenPlayer4;
  // Current scores of each player
  private int scorePlayer1;
  private int scorePlayer2;
  private int scorePlayer3;
  private int scorePlayer4;
  // TODO: Player name of each player (optional feature to be implemented later)
  // private String playerName1;
  // private String playerName2;
  // private String playerName3;
  // private String playerName4;

  private String cardsOnTable;
  private int
      currentRound; // Current round number, to determine game end, (starting player and) which
  // direction to give the 3 cards
  private int currentTurn; // Current turn within the round, to determine which player's turn it is
  private boolean heartsBroken; // Whether hearts have been broken in the current game
  private String leadingSuit; // The suit that was led in the current trick
  private static final double CARD_H_PLAYER = 120;
  private static final double CARD_H_OPP = 90;

  public Playfield(int numHumans, int numAI, Consumer<Card> cardClickHandler) {
    // Initialize game state for the specified number of human and AI players
    this.numHumans = numHumans;
    this.numAI = numAI;
    this.cardClickHandler = cardClickHandler;
  }

  public void loadGameState(
      int numHumans,
      int numAI,
      String deckPlayer1,
      String deckPlayer2,
      String deckPlayer3,
      String deckPlayer4,
      String takenPlayer1,
      String takenPlayer2,
      String takenPlayer3,
      String takenPlayer4,
      int scorePlayer1,
      int scorePlayer2,
      int scorePlayer3,
      int scorePlayer4,
      String cardsOnTable,
      int currentRound,
      int currentTurn,
      boolean heartsBroken,
      String leadingSuit) { // Load game state from a saved file or initialize a new game
    this.numHumans = numHumans;
    this.numAI = numAI;
    this.deckPlayer1 = deckPlayer1;
    this.deckPlayer2 = deckPlayer2;
    this.deckPlayer3 = deckPlayer3;
    this.deckPlayer4 = deckPlayer4;
    this.takenPlayer1 = takenPlayer1;
    this.takenPlayer2 = takenPlayer2;
    this.takenPlayer3 = takenPlayer3;
    this.takenPlayer4 = takenPlayer4;
    this.scorePlayer1 = scorePlayer1;
    this.scorePlayer2 = scorePlayer2;
    this.scorePlayer3 = scorePlayer3;
    this.scorePlayer4 = scorePlayer4;
    this.cardsOnTable = cardsOnTable;
    this.currentRound = currentRound;
    this.currentTurn = currentTurn;
    this.heartsBroken = heartsBroken;
    this.leadingSuit = leadingSuit;
  }

  public void setupTestGameState(int numHumans, int numAI) {
    loadGameState(
        numHumans,
        numAI,
        "Ace of Spades,King of Hearts,Queen of Diamonds, Ten of Diamonds, Ten of Diamonds, Ten of Diamonds, Ten of Diamonds", // deckPlayer1
        "Jack of Clubs,Ten of Spades,Nine of Hearts, Ten of Diamonds, Ten of Diamonds, Ten of Diamonds, Ten of Diamonds, Ten of Diamonds, Ten of Diamonds, Ten of Diamonds, Ten of Diamonds", // deckPlayer2
        "Eight of Diamonds,Seven of Clubs,Six of Spades, Ten of Diamonds, Ten of Diamonds, Ten of Diamonds, Ten of Diamonds, Ten of Diamonds, Ten of Diamonds, Ten of Diamonds, Ten of Diamonds, Ten of Diamonds, Ten of Diamonds", // deckPlayer3
        "Five of Hearts,Four of Diamonds,Three of Clubs, Ten of Diamonds, Ten of Diamonds, Ten of Diamonds, Ten of Diamonds", // deckPlayer4
        "Two of Spades,Ace of Hearts", // takenPlayer1
        "King of Diamonds,Queen of Clubs", // takenPlayer2
        "Jack of Spades,Ten of Hearts", // takenPlayer3
        "Nine of Diamonds,Eight of Clubs", // takenPlayer4
        5,
        10,
        15,
        20, // scores
        "Seven of Hearts,Six of Diamonds", // cardsOnTable
        3, // currentRound
        2, // currentTurn
        true, // heartsBroken
        "Hearts"); // leadingSuit
  }

  public BorderPane createPlayfieldUI(String title, Consumer<ActionEvent> backHandler) {
    BorderPane root = new BorderPane();
    root.getStylesheets().add(Playfield.class.getResource("/css/playfield.css").toExternalForm());
    root.getStyleClass().add("playfield-root");
    root.setPadding(new Insets(20));
    root.setTop(createHeader(title));
    root.setCenter(createPlayerGrid());
    root.setBottom(createFooter(backHandler));
    return root;
  }

  private Label createHeader(String title) {
    Label header = new Label(title);
    header.getStyleClass().add("playfield-header");
    BorderPane.setMargin(header, new Insets(0, 0, 16, 0));
    return header;
  }

  private AnchorPane createPlayerGrid() {
    AnchorPane table = new AnchorPane();
    int total = numHumans + numAI;
    for (int i = 0; i < total; i++) {
      Region seat = createPlayerSeat(i);
      table.getChildren().add(seat);
      double margin = 40.0;
      switch (i) {
        case 0: // middle bottom
          AnchorPane.setBottomAnchor(seat, margin - 60);
          table
              .widthProperty()
              .addListener(
                  (ChangeListener<Number>)
                      (obs, oldVal, newVal) -> {
                        seat.setLayoutX((newVal.doubleValue() - seat.getWidth()) / 2);
                      });
          break;
        case 1: // middle top
          AnchorPane.setTopAnchor(seat, margin - 60);
          table
              .widthProperty()
              .addListener(
                  (ChangeListener<Number>)
                      (obs, oldVal, newVal) -> {
                        seat.setLayoutX((newVal.doubleValue() - seat.getWidth()) / 2);
                      });
          break;
        case 2: // middle left
          AnchorPane.setLeftAnchor(seat, margin);
          table
              .heightProperty()
              .addListener(
                  (ChangeListener<Number>)
                      (obs, oldVal, newVal) -> {
                        seat.setLayoutY((newVal.doubleValue() - seat.getHeight()) / 2);
                      });
          break;
        case 3: // middle right
          AnchorPane.setRightAnchor(seat, margin);
          table
              .heightProperty()
              .addListener(
                  (ChangeListener<Number>)
                      (obs, oldVal, newVal) -> {
                        seat.setLayoutY((newVal.doubleValue() - seat.getHeight()) / 2);
                      });
          break;
        default:
          // fallback, center or something
          break;
      }
    }
    return table;
  }

  private String getDeck(int playerIndex) {
    switch (playerIndex) {
      case 0:
        return deckPlayer1;
      case 1:
        return deckPlayer2;
      case 2:
        return deckPlayer3;
      case 3:
        return deckPlayer4;
      default:
        return "";
    }
  }

  private Region createPlayerSeat(int playerIndex) {
    boolean isAI = playerIndex >= numHumans;
    Label name = new Label("Player " + (playerIndex + 1) + (isAI ? " (AI)" : ""));
    name.getStyleClass().add("player-name");

    VBox nameBox = new VBox();
    nameBox.setAlignment(Pos.CENTER);
    nameBox.getStyleClass().add("player-panel");
    nameBox.getChildren().add(name);

    VBox cardsBox = new VBox();
    cardsBox.setAlignment(Pos.CENTER);
    cardsBox.getStyleClass().add("player-panel");
    addCardsToBox(cardsBox, playerIndex);

    if (playerIndex == 0 || playerIndex == 1) { // Bottom/top players: vertical layout
      VBox seat = new VBox();
      seat.setAlignment(Pos.CENTER);
      seat.setPadding(new Insets(12));
      seat.setSpacing(20); // Bigger gap between name and cards boxes

      if (playerIndex == 0) { // Bottom player: cards above name
        seat.getChildren().add(cardsBox);
        seat.getChildren().add(nameBox);
      } else { // Top player: name above cards
        seat.getChildren().add(nameBox);
        seat.getChildren().add(cardsBox);
      }

      return seat;
    } else { // Left/right players: horizontal layout
      HBox seat = new HBox();
      seat.setAlignment(Pos.CENTER);
      seat.setPadding(new Insets(12));
      seat.setSpacing(20); // Gap between name and cards boxes

      if (playerIndex == 2) { // Left player: name left, cards right
        seat.getChildren().add(nameBox);
        seat.getChildren().add(cardsBox);
      } else { // Right player: cards left, name right
        seat.getChildren().add(cardsBox);
        seat.getChildren().add(nameBox);
      }

      return seat;
    }
  }

  private void addCardsToBox(VBox box, int playerIndex) {
    String deck = getDeck(playerIndex);
    String[] cards = (deck == null || deck.isEmpty()) ? new String[0] : deck.split(",");
    boolean isHorizontal =
        (playerIndex == 0 || playerIndex == 1); // Bottom and top players: horizontal card layout

    if (playerIndex == 0) {
      // Human player: show faces horizontally
      HBox cardBox = new HBox(5);
      cardBox.setAlignment(Pos.CENTER);
      for (String card : cards) {
        String s = card.trim();
        Card c = parseCardString(s);
        if (c != null) {
          Label img = new Label(null, CardImages.face(c, CARD_H_PLAYER));
          img.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
          img.getStyleClass().add("card-image");
          img.setOnMouseClicked(e -> cardClickHandler.accept(c));
          cardBox.getChildren().add(img);
        } else {
          Label fallback = new Label(s);
          fallback.getStyleClass().add("card-fallback");
          cardBox.getChildren().add(fallback);
        }
      }
      box.getChildren().add(cardBox);
    } else {
      // Opponents
      if (cards.length >= 7) {
        // Show count and stacked cards
        Label countLabel = new Label(String.valueOf(cards.length));
        countLabel.getStyleClass().add("card-count");
        countLabel.setAlignment(Pos.CENTER);
        box.getChildren().add(countLabel);

        StackPane stack = new StackPane();
        int numStacked = cards.length;
        if (playerIndex == 1) {
          // Top player: horizontal stack, centered
          double centerIndex = (numStacked - 1) / 2.0;
          for (int i = 0; i < numStacked; i++) {
            Label back = new Label(null, CardImages.back(CARD_H_OPP));
            back.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
            back.getStyleClass().add("card-image");
            back.setTranslateX((i - centerIndex) * 20);
            stack.getChildren().add(back);
          }
        } else {
          // Left/right players: vertical stack, rotated 90 degrees
          for (int i = 0; i < numStacked; i++) {
            Label back = new Label(null, CardImages.back(CARD_H_OPP));
            back.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
            back.getStyleClass().add("card-image");
            back.setRotate(90);
            // back.setTranslateX(i * 2);
            back.setTranslateY(i * 15);
            stack.getChildren().add(back);
          }
        }
        box.getChildren().add(stack);
      } else {
        // Normal display
        if (isHorizontal) {
          HBox cardBox = new HBox(5);
          cardBox.setAlignment(Pos.CENTER);
          for (String ignored : cards) {
            Label back = new Label(null, CardImages.back(CARD_H_OPP));
            back.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
            back.getStyleClass().add("card-image");
            cardBox.getChildren().add(back);
          }
          box.getChildren().add(cardBox);
        } else {
          VBox cardBox = new VBox(-25);
          cardBox.setAlignment(Pos.CENTER);
          for (String ignored : cards) {
            Label back = new Label(null, CardImages.back(CARD_H_OPP));
            back.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
            back.getStyleClass().add("card-image");
            if (playerIndex == 2 || playerIndex == 3) {
              back.setRotate(90);
            }
            cardBox.getChildren().add(back);
          }
          box.getChildren().add(cardBox);
        }
      }
    }
  }

  private HBox createFooter(Consumer<ActionEvent> backHandler) {
    HBox footer = new HBox();
    footer.setAlignment(Pos.CENTER_RIGHT);
    footer.setSpacing(10);
    Button back = new Button("Back to Menu");
    back.setOnAction(e -> backHandler.accept(e));
    footer.getChildren().add(back);
    BorderPane.setMargin(footer, new Insets(16, 0, 0, 0));
    return footer;
  }

  private Card parseCardString(String s) {
    if (s == null) return null;
    String[] parts = s.trim().toLowerCase(Locale.ROOT).split("\\s+of+\\s+");
    if (parts.length != 2) return null;
    String rankWord = parts[0].trim();
    String suitWord = parts[1].trim();
    String rankEnum;
    switch (rankWord) {
      case "2":
      case "two":
        rankEnum = "TWO";
        break;
      case "3":
      case "three":
        rankEnum = "THREE";
        break;
      case "4":
      case "four":
        rankEnum = "FOUR";
        break;
      case "5":
      case "five":
        rankEnum = "FIVE";
        break;
      case "6":
      case "six":
        rankEnum = "SIX";
        break;
      case "7":
      case "seven":
        rankEnum = "SEVEN";
        break;
      case "8":
      case "eight":
        rankEnum = "EIGHT";
        break;
      case "9":
      case "nine":
        rankEnum = "NINE";
        break;
      case "10":
      case "ten":
        rankEnum = "TEN";
        break;
      case "jack":
        rankEnum = "JACK";
        break;
      case "queen":
        rankEnum = "QUEEN";
        break;
      case "king":
        rankEnum = "KING";
        break;
      case "ace":
        rankEnum = "ACE";
        break;
      default:
        return null;
    }
    String suitEnum;
    switch (suitWord) {
      case "clubs":
        suitEnum = "CLUBS";
        break;
      case "spades":
        suitEnum = "SPADES";
        break;
      case "hearts":
        suitEnum = "HEARTS";
        break;
      case "diamonds":
        suitEnum = "DIAMONDS";
        break;
      default:
        return null;
    }
    try {
      CardRank rank = CardRank.valueOf(rankEnum);
      CardSuit suit = CardSuit.valueOf(suitEnum);
      return new Card(suit, rank);
    } catch (IllegalArgumentException e) {
      return null;
    }
  }
}
