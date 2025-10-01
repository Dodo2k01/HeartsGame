package app.GUI;

import java.util.function.Consumer;
import javafx.beans.value.ChangeListener;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class Playfield {

  private int numHumans;
  private int numAI;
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

  public Playfield(int numHumans, int numAI) {
    // Initialize game state for the specified number of human and AI players
    this.numHumans = numHumans;
    this.numAI = numAI;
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
        "Ace of Spades,King of Hearts,Queen of Diamonds", // deckPlayer1
        "Jack of Clubs,Ten of Spades,Nine of Hearts", // deckPlayer2
        "Eight of Diamonds,Seven of Clubs,Six of Spades", // deckPlayer3
        "Five of Hearts,Four of Diamonds,Three of Clubs", // deckPlayer4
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
    root.setStyle("-fx-background-color: green; -fx-border-color: white; -fx-border-width: 2;");
    root.setPadding(new Insets(20));
    root.setTop(createHeader(title));
    root.setCenter(createPlayerGrid());
    root.setBottom(createFooter(backHandler));
    return root;
  }

  private Label createHeader(String title) {
    Label header = new Label(title);
    header.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
    header.setTextFill(javafx.scene.paint.Color.WHITE);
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
    name.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

    VBox nameBox = new VBox();
    nameBox.setAlignment(Pos.CENTER);
    nameBox.setStyle(
        "-fx-background-color: rgba(255,255,255,0.6); -fx-background-radius: 12; fx-border-radius: 12; fx-border-color: #bbb");
    nameBox.getChildren().add(name);

    VBox cardsBox = new VBox();
    cardsBox.setAlignment(Pos.CENTER);
    cardsBox.setStyle(
        "-fx-background-color: rgba(255,255,255,0.6); -fx-background-radius: 12; fx-border-radius: 12; fx-border-color: #bbb");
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
    String[] cards = deck.isEmpty() ? new String[0] : deck.split(",");
    boolean isHuman = playerIndex == 0; // Assume player 1 (bottom) is human
    boolean isHorizontal =
        playerIndex == 0 || playerIndex == 1; // Bottom and top players: horizontal card layout

    if (isHorizontal) {
      HBox cardBox = new HBox(5);
      cardBox.setAlignment(Pos.CENTER);
      for (String card : cards) {
        Label cardLabel = new Label(isHuman ? card : "[Card]");
        cardLabel.setStyle("-fx-border-color: black; -fx-border-width: 1; -fx-padding: 5;");
        cardBox.getChildren().add(cardLabel);
      }
      box.getChildren().add(cardBox);
    } else {
      VBox cardBox = new VBox(5);
      cardBox.setAlignment(Pos.CENTER);
      for (String card : cards) {
        Label cardLabel = new Label(isHuman ? card : "[Card]");
        cardLabel.setStyle("-fx-border-color: black; -fx-border-width: 1; -fx-padding: 5;");
        cardBox.getChildren().add(cardLabel);
      }
      box.getChildren().add(cardBox);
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
}
