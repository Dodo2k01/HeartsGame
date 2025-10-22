package app.GUI;

import app.Utils;
import app.game.Card;
import java.util.function.Consumer;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Pair;

/**
 * Main controller for the Hearts game GUI. Handles menu button interactions and game mode
 * selection.
 *
 * @author Team 13
 * @version 1.0
 */
public class GuiController {

  // Menu buttons - injected by FXML loader
  @FXML private Button fourPlayerButton;
  @FXML private Button threePlayerButton;
  @FXML private Button twoPlayerButton;
  @FXML private Button onePlayerButton;
  private Playfield currentGame;

  @FXML
  public void startGame(int numHumans, int numAI) {
    // Clean up any existing game before starting a new one
    cleanupCurrentGame();

    Consumer<Card> cardClickHandler = this::cardClicked;
    currentGame = new Playfield(numHumans, numAI, cardClickHandler);
    currentGame.setupTestGameState();
    swapToPlayFieldUI(numHumans, numAI);
  }

  @FXML
  public void startGame(ActionEvent ev) {
    Button button = (Button) ev.getSource();
    switch (button.getId()) {
      case "fourPlayerButton":
        startGame(4, 0);
        break;
      case "threePlayerButton":
        startGame(3, 1);
        break;
      case "twoPlayerButton":
        startGame(2, 2);
        break;
      case "onePlayerButton":
        startGame(1, 3);
        break;
      case "noPlayerButton":
        startGame(0, 4);
        break;
    }
  }

  private void swapToPlayFieldUI(int numHumans, int numAI) {
    String title = "Hearts Game - " + numHumans + " Human(s) and " + numAI + " AI Player(s)";
    BorderPane root = currentGame.createPlayfieldUI(title, e -> restoreMenuFrom(e.getSource()));
    Scene scene = getAnyScene();
    if (scene != null) {
      scene.setRoot(root);
      Stage stage = (Stage) scene.getWindow();
      stage.setFullScreen(true);
    } else {
      Stage stage = getWindow();
      stage.setScene(new Scene(root, 900, 700));
      stage.setFullScreen(true);
    }
  }

  private void restoreMenuFrom(Object eventSource) {
    // Clean up current game before returning to menu
    cleanupCurrentGame();

    Pair<Pane, GuiController> loaded = Utils.loadFXML("Layout");
    Node node = (Node) eventSource;
    Scene scene = node.getScene();
    if (scene != null) {
      scene.setRoot(loaded.getKey());
      Stage stage = (Stage) scene.getWindow();
      stage.setFullScreen(false);
    } else {
      Stage stage = (Stage) node.getScene().getWindow();
      stage.setScene(new Scene(loaded.getKey(), 900, 700));
      stage.setFullScreen(false);
    }
  }

  /** Clean up the current game resources when returning to menu or starting a new game */
  private void cleanupCurrentGame() {
    if (currentGame != null) {
      currentGame.cleanup(); // Clean up Playfield resources
      currentGame = null;
    }
  }

  private Scene getAnyScene() {
    if (fourPlayerButton != null) return fourPlayerButton.getScene();
    if (threePlayerButton != null) return threePlayerButton.getScene();
    if (twoPlayerButton != null) return twoPlayerButton.getScene();
    if (onePlayerButton != null) return onePlayerButton.getScene();
    return null;
  }

  private Stage getWindow() {
    Scene s = getAnyScene();
    return (Stage) (s != null ? s.getWindow() : null);
  }

  private void cardClicked(Card card) {
    System.out.println("[DEBUG] Card clicked: " + card);
    // Note: Card clicks are now handled internally by Playfield through handleCardClick()
    // This method is kept for debugging purposes only
  }
}
