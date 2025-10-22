package app.GUI;

import app.game.Card;
import app.game.Game;
import app.game.GameFlow;
import app.game.Player;
import app.game.PlayerType;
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

public class Playfield implements GameFlow.GameFlowListener {

  private int numHumans;
  private int numAI;
  private GameFlow gameFlow;
  private Consumer<Card> cardClickHandler;

  // Concrete player implementations for GUI interaction
  private static class HumanPlayer extends Player {
    public HumanPlayer() {
      super(PlayerType.HUMAN);
    }

    @Override
    public Card playTurn(Game game) {
      // Human players will be handled through GUI clicks
      // This method should not be called directly for human players
      return null;
    }
  }

  private static class AIPlayer extends Player {
    public AIPlayer() {
      super(PlayerType.AI);
    }

    @Override
    public Card playTurn(Game game) {
      // Simple AI: play first legal card
      for (Card card : getHand()) {
        // For now, just return the first card
        // In a full implementation, this would use RuleSet to check legal moves
        return card;
      }
      return null;
    }
  }

  private static final double CARD_H_PLAYER = 120;
  private static final double CARD_H_OPP = 90;

  public Playfield(int numHumans, int numAI, Consumer<Card> cardClickHandler) {
    this.numHumans = numHumans;
    this.numAI = numAI;
    this.cardClickHandler = cardClickHandler;
    this.gameFlow = initializeGameFlow();
    this.gameFlow.setListener(this); // Playfield listens to game state changes
  }

  /** Handle card click from GUI - reports to GameFlow */
  public void handleCardClick(Card card) {
    // For human player (player 0), handle the card click
    if (gameFlow != null) {
      gameFlow.handleCardPlayed(card, 0); // Human player is always index 0
    }
  }

  private GameFlow initializeGameFlow() {
    Player[] players = new Player[numHumans + numAI];

    // Create human players
    for (int i = 0; i < numHumans; i++) {
      players[i] = new HumanPlayer();
    }

    // Create AI players
    for (int i = 0; i < numAI; i++) {
      players[i + numHumans] = new AIPlayer();
    }

    return new GameFlow(players);
  }

  public void syncGameState() {
    // Sync UI state from the game object
    // This method can be called to refresh the UI when game state changes
  }

  @Override
  public void onGameStateUpdated() {
    // Called when GameFlow updates the game state
    // Refresh UI components here if needed
    syncGameState();
  }

  /** Get the GameFlow instance for external access */
  public GameFlow getGameFlow() {
    return gameFlow;
  }

  /** Clean up resources when the game is closed */
  public void cleanup() {
    if (gameFlow != null) {
      gameFlow.cleanup(); // Clean up GameFlow resources
      gameFlow = null;
    }
  }

  public void setupTestGameState() {
    // Distribute cards and set up initial game state for testing
    gameFlow.startNewGame();
  }

  // -=-=- UI CREATION METHODS -=-=-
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
    if (gameFlow == null || playerIndex >= gameFlow.getGame().getPlayers().length) {
      return;
    }

    Player player = gameFlow.getGame().getPlayers()[playerIndex];
    boolean isHorizontal =
        (playerIndex == 0 || playerIndex == 1); // Bottom and top players: horizontal card layout

    if (playerIndex == 0) {
      // Human player: show faces horizontally
      HBox cardBox = new HBox(5);
      cardBox.setAlignment(Pos.CENTER);
      for (Card card : player.getHand()) {
        Label img = new Label(null, CardImages.face(card, CARD_H_PLAYER));
        img.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        img.getStyleClass().add("card-image");
        img.setOnMouseClicked(e -> handleCardClick(card));
        cardBox.getChildren().add(img);
      }
      box.getChildren().add(cardBox);
    } else {
      // Opponents
      if (player.getHand().size() >= 7) {
        // Show count and stacked cards
        Label countLabel = new Label(String.valueOf(player.getHand().size()));
        countLabel.getStyleClass().add("card-count");
        countLabel.setAlignment(Pos.CENTER);
        box.getChildren().add(countLabel);

        StackPane stack = new StackPane();
        int numStacked = player.getHand().size();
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
          for (Card ignored : player.getHand()) {
            Label back = new Label(null, CardImages.back(CARD_H_OPP));
            back.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
            back.getStyleClass().add("card-image");
            cardBox.getChildren().add(back);
          }
          box.getChildren().add(cardBox);
        } else {
          VBox cardBox = new VBox(-25);
          cardBox.setAlignment(Pos.CENTER);
          for (Card ignored : player.getHand()) {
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
}
