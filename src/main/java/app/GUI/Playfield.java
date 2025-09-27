package app.GUI;

import java.util.function.Consumer;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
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
      int numHumans, int numAI,
      String deckPlayer1, String deckPlayer2, String deckPlayer3, String deckPlayer4,
      String takenPlayer1, String takenPlayer2, String takenPlayer3, String takenPlayer4,
      int scorePlayer1, int scorePlayer2, int scorePlayer3, int scorePlayer4,
      String cardsOnTable,
      int currentRound,
      int currentTurn,
      boolean heartsBroken,
      String leadingSuit) {    // Load game state from a saved file or initialize a new game
      this.numHumans = numHumans; this.numAI = numAI;
      this.deckPlayer1 = deckPlayer1;  this.deckPlayer2 = deckPlayer2; this.deckPlayer3 = deckPlayer3; this.deckPlayer4 = deckPlayer4;
      this.takenPlayer1 = takenPlayer1; this.takenPlayer2 = takenPlayer2; this.takenPlayer3 = takenPlayer3; this.takenPlayer4 = takenPlayer4;
      this.scorePlayer1 = scorePlayer1; this.scorePlayer2 = scorePlayer2; this.scorePlayer3 = scorePlayer3; this.scorePlayer4 = scorePlayer4;
      this.cardsOnTable = cardsOnTable;
      this.currentRound = currentRound;
      this.currentTurn = currentTurn;
      this.heartsBroken = heartsBroken;
      this.leadingSuit = leadingSuit;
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

  private GridPane createPlayerGrid() {
    GridPane table = new GridPane();
    table.setHgap(400);
    table.setVgap(200);
    table.setAlignment(Pos.CENTER);
    int total = numHumans + numAI;
    for (int i = 0; i < total; i++) {
      table.add(createPlayerSeat(i), i % 2, i / 2);
    }
    return table;
  }

  private VBox createPlayerSeat(int playerIndex) {
    VBox seat = new VBox();
    seat.setAlignment(Pos.CENTER);
    seat.setPadding(new Insets(12));
    seat.setStyle(
        "-fx-background-color: rgba(255,255,255,0.6); -fx-background-radius: 12; fx-border-radius: 12; fx-border-color: #bbb");
    boolean isAI = playerIndex >= numHumans;
    Label name = new Label("Player " + (playerIndex + 1) + (isAI ? " (AI)" : ""));
    name.setStyle("fx-font-weight: bold;");
    Label hand = new Label("Hand: [placeholder]");
    seat.getChildren().addAll(name, hand);
    return seat;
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
