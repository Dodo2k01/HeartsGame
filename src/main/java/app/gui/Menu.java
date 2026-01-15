package app.gui;

import app.Utils;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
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
public class Menu {

  // Menu buttons - injected by FXML loader
  @FXML private Button fourPlayerButton;
  @FXML private Button threePlayerButton;
  @FXML private Button twoPlayerButton;
  @FXML private Button onePlayerButton;

  @FXML
  public void startGame(Stage stage, int numHumans, int numAI) {
    Pair<BorderPane, Playfield> loaded = Utils.loadFXML("Playfield");
    stage.setTitle(
        String.format("Hearts Game - %d Human(s) and %d AI Player(s)", numHumans, numAI));
    Scene scene = new Scene(loaded.getKey(), 900, 700);
    scene.getStylesheets().add(getClass().getResource("/css/playfield.css").toExternalForm());
    stage.setScene(scene);
    // stage.setFullScreen(true);
    loaded.getValue().launchGame(numHumans, numAI);
  }

  @FXML
  public void startGame(ActionEvent ev) {
    Button button = (Button) ev.getSource();
    Stage stage = (Stage) button.getScene().getWindow();
    switch (button.getId()) {
      case "fourPlayerButton" -> startGame(stage, 4, 0);
      case "threePlayerButton" -> startGame(stage, 3, 1);
      case "twoPlayerButton" -> startGame(stage, 2, 2);
      case "onePlayerButton" -> startGame(stage, 1, 3);
      case "noPlayerButton" -> startGame(stage, 0, 4);
    }
  }
}
