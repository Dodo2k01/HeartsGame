package app.GUI;

import app.GUI.Playfields.FourPlayerGame;
import app.GUI.Playfields.OnePlayerGame;
import app.GUI.Playfields.ThreePlayerGame;
import app.GUI.Playfields.TwoPlayerGame;
import app.Utils;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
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
  private Object currentGame;

  /** Handles the 4-player game mode selection. */
  @FXML
  public void startFourPlayerGame() {
    currentGame = new FourPlayerGame();
    swapToPlayFieldUI("Hearts - 4 Human Players", 4, 0);
  }

  /**
   * Handles the 3-player + 1 AI game mode selection. This mode has 3 human players and 1 AI
   * opponent.
   */
  @FXML
  public void startThreePlayerGame() {
    currentGame = new ThreePlayerGame();
    swapToPlayFieldUI("Hearts - 3 Human Players", 3, 1);
  }

  /**
   * Handles the 2-player + 2 AI game mode selection. Balanced mode with equal human and AI players.
   */
  @FXML
  public void startTwoPlayerGame() {
    currentGame = new TwoPlayerGame();
    swapToPlayFieldUI("Hearts - 2 Human Players", 2, 2);
  }

  /** Handles the 1-player + 3 AI game mode selection. Single player mode against 3 AI opponents. */
  @FXML
  public void startOnePlayerGame() {
    currentGame = new OnePlayerGame();
    swapToPlayFieldUI("Hearts - 1 Human Players", 1, 3);
  }

  /**
   * Handles mouse hover effects for buttons. Makes buttons slightly larger and changes their colors
   * for visual feedback.
   */
  @FXML
  public void onButtonHover(javafx.scene.input.MouseEvent event) {
    javafx.scene.control.Button source = (javafx.scene.control.Button) event.getSource();
    String buttonId = source.getId();

    // Apply hover effects based on which button is being hovered
    if (buttonId.equals("fourPlayerButton")) {
      source.setStyle(
          "-fx-font-size: 16px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', Arial, sans-serif; -fx-text-fill: white; -fx-background-color: linear-gradient(to bottom, #2ecc71, #27ae60); -fx-background-radius: 25; -fx-border-color: #27ae60; -fx-border-radius: 25; -fx-border-width: 2; -fx-padding: 15 30 15 30; -fx-pref-width: 280; -fx-cursor: hand; -fx-scale-x: 1.05; -fx-scale-y: 1.05; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.5), 8, 0, 0, 3);");
    } else if (buttonId.equals("threePlayerButton")) {
      source.setStyle(
          "-fx-font-size: 16px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', Arial, sans-serif; -fx-text-fill: white; -fx-background-color: linear-gradient(to bottom, #5dade2, #3498db); -fx-background-radius: 25; -fx-border-color: #3498db; -fx-border-radius: 25; -fx-border-width: 2; -fx-padding: 15 30 15 30; -fx-pref-width: 280; -fx-cursor: hand; -fx-scale-x: 1.05; -fx-scale-y: 1.05; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.5), 8, 0, 0, 3);");
    } else if (buttonId.equals("twoPlayerButton")) {
      source.setStyle(
          "-fx-font-size: 16px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', Arial, sans-serif; -fx-text-fill: white; -fx-background-color: linear-gradient(to bottom, #f39c12, #e67e22); -fx-background-radius: 25; -fx-border-color: #e67e22; -fx-border-radius: 25; -fx-border-width: 2; -fx-padding: 15 30 15 30; -fx-pref-width: 280; -fx-cursor: hand; -fx-scale-x: 1.05; -fx-scale-y: 1.05; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.5), 8, 0, 0, 3);");
    } else if (buttonId.equals("onePlayerButton")) {
      source.setStyle(
          "-fx-font-size: 16px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', Arial, sans-serif; -fx-text-fill: white; -fx-background-color: linear-gradient(to bottom, #bb8fce, #9b59b6); -fx-background-radius: 25; -fx-border-color: #9b59b6; -fx-border-radius: 25; -fx-border-width: 2; -fx-padding: 15 30 15 30; -fx-pref-width: 280; -fx-cursor: hand; -fx-scale-x: 1.05; -fx-scale-y: 1.05; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.5), 8, 0, 0, 3);");
    }
  }

  /**
   * Creates a dramatic "pressed" effect when mouse button is held down. Makes buttons appear
   * smaller, darker, and more inset to simulate physical pressure. Uses thicker borders and reduced
   * shadows for the pressed appearance.
   */
  @FXML
  public void onButtonPress(javafx.scene.input.MouseEvent event) {
    javafx.scene.control.Button source = (javafx.scene.control.Button) event.getSource();
    String buttonId = source.getId();

    // Apply pressed effects - darker colors, smaller size, thicker borders
    if (buttonId.equals("fourPlayerButton")) {
      source.setStyle(
          "-fx-font-size: 16px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', Arial, sans-serif; -fx-text-fill: white; -fx-background-color: linear-gradient(to bottom, #1e8449, #229954); -fx-background-radius: 25; -fx-border-color: #1e8449; -fx-border-radius: 25; -fx-border-width: 3; -fx-padding: 12 27 12 27; -fx-pref-width: 280; -fx-cursor: hand; -fx-scale-x: 0.95; -fx-scale-y: 0.95; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.6), 2, 0, 0, 1);");
    } else if (buttonId.equals("threePlayerButton")) {
      source.setStyle(
          "-fx-font-size: 16px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', Arial, sans-serif; -fx-text-fill: white; -fx-background-color: linear-gradient(to bottom, #2980b9, #3498db); -fx-background-radius: 25; -fx-border-color: #2980b9; -fx-border-radius: 25; -fx-border-width: 3; -fx-padding: 12 27 12 27; -fx-pref-width: 280; -fx-cursor: hand; -fx-scale-x: 0.95; -fx-scale-y: 0.95; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.6), 2, 0, 0, 1);");
    } else if (buttonId.equals("twoPlayerButton")) {
      source.setStyle(
          "-fx-font-size: 16px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', Arial, sans-serif; -fx-text-fill: white; -fx-background-color: linear-gradient(to bottom, #d68910, #e67e22); -fx-background-radius: 25; -fx-border-color: #d68910; -fx-border-radius: 25; -fx-border-width: 3; -fx-padding: 12 27 12 27; -fx-pref-width: 280; -fx-cursor: hand; -fx-scale-x: 0.95; -fx-scale-y: 0.95; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.6), 2, 0, 0, 1);");
    } else if (buttonId.equals("onePlayerButton")) {
      source.setStyle(
          "-fx-font-size: 16px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', Arial, sans-serif; -fx-text-fill: white; -fx-background-color: linear-gradient(to bottom, #8e44ad, #9b59b6); -fx-background-radius: 25; -fx-border-color: #8e44ad; -fx-border-radius: 25; -fx-border-width: 3; -fx-padding: 12 27 12 27; -fx-pref-width: 280; -fx-cursor: hand; -fx-scale-x: 0.95; -fx-scale-y: 0.95; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.6), 2, 0, 0, 1);");
    }
  }

  /** Handles mouse release - returns button to hover state. (Quick visual) */
  @FXML
  public void onButtonRelease(javafx.scene.input.MouseEvent event) {
    // Immediately return to hover state for quick visual feedback
    onButtonHover(event);
  }

  /**
   * Resets button to normal state when mouse leaves the button area. So buttons don't stay in hover
   * state when the mouse moves away.
   */
  @FXML
  public void onButtonExit(javafx.scene.input.MouseEvent event) {
    javafx.scene.control.Button source = (javafx.scene.control.Button) event.getSource();
    String buttonId = source.getId();

    // Return to default state - remove hover effects
    if (buttonId.equals("fourPlayerButton")) {
      source.setStyle(
          "-fx-font-size: 16px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', Arial, sans-serif; -fx-text-fill: white; -fx-background-color: linear-gradient(to bottom, #27ae60, #2ecc71); -fx-background-radius: 25; -fx-border-color: #27ae60; -fx-border-radius: 25; -fx-border-width: 2; -fx-padding: 15 30 15 30; -fx-pref-width: 280; -fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.3), 5, 0, 0, 2);");
    } else if (buttonId.equals("threePlayerButton")) {
      source.setStyle(
          "-fx-font-size: 16px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', Arial, sans-serif; -fx-text-fill: white; -fx-background-color: linear-gradient(to bottom, #3498db, #5dade2); -fx-background-radius: 25; -fx-border-color: #3498db; -fx-border-radius: 25; -fx-border-width: 2; -fx-padding: 15 30 15 30; -fx-pref-width: 280; -fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.3), 5, 0, 0, 2);");
    } else if (buttonId.equals("twoPlayerButton")) {
      source.setStyle(
          "-fx-font-size: 16px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', Arial, sans-serif; -fx-text-fill: white; -fx-background-color: linear-gradient(to bottom, #e67e22, #f39c12); -fx-background-radius: 25; -fx-border-color: #e67e22; -fx-border-radius: 25; -fx-border-width: 2; -fx-padding: 15 30 15 30; -fx-pref-width: 280; -fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.3), 5, 0, 0, 2);");
    } else if (buttonId.equals("onePlayerButton")) {
      source.setStyle(
          "-fx-font-size: 16px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI', Arial, sans-serif; -fx-text-fill: white; -fx-background-color: linear-gradient(to bottom, #9b59b6, #bb8fce); -fx-background-radius: 25; -fx-border-color: #9b59b6; -fx-border-radius: 25; -fx-border-width: 2; -fx-padding: 15 30 15 30; -fx-pref-width: 280; -fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.3), 5, 0, 0, 2);");
    }
  }

  private void swapToPlayFieldUI(String title, int numHumans, int numAI) {
    BorderPane root = new BorderPane();
    root.setPadding(new Insets(20));
    Label header = new Label(title);
    header.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
    BorderPane.setMargin(header, new Insets(0, 0, 16, 0));
    root.setTop(header);
    GridPane table = new GridPane();
    table.setHgap(20);
    table.setVgap(20);
    table.setAlignment(Pos.CENTER);
    int total = numHumans + numAI;
    for (int i = 0; i < total; i++) {
      VBox seat = new VBox();
      seat.setAlignment(Pos.CENTER);
      seat.setPadding(new Insets(12));
      seat.setStyle(
          "-fx-background-color: rgba(255,255,255,0.6); -fx-background-radius: 12; fx-border-radius: 12; fx-border-color: #bbb");
      boolean isAI = i >= numHumans;
      Label name = new Label("Player " + (i + 1) + (isAI ? " (AI)" : ""));
      name.setStyle("fx-font-weight: bold;");
      Label hand = new Label("Hand: [placeholder]");
      seat.getChildren().addAll(name, hand);
      table.add(seat, i % 2, i / 2);
    }
    root.setCenter(table);
    HBox footer = new HBox();
    footer.setAlignment(Pos.CENTER_RIGHT);
    footer.setSpacing(10);
    Button back = new Button("Back to Menu");
    back.setOnAction(e -> restoreMenuFrom(e.getSource()));
    footer.getChildren().add(back);
    BorderPane.setMargin(footer, new Insets(16, 0, 0, 0));
    root.setBottom(footer);
    Scene scene = getAnyScene();
    if (scene != null) scene.setRoot(root);
    else {
      Stage stage = getWindow();
      stage.setScene(new Scene(root, 900, 700));
    }
  }

  private void restoreMenuFrom(Object eventSource) {
    Pair<Pane, GuiController> loaded = Utils.loadFXML("Layout");
    Node node = (Node) eventSource;
    Scene scene = node.getScene();
    if (scene != null) scene.setRoot(loaded.getKey());
    else {
      Stage stage = (Stage) node.getScene().getWindow();
      stage.setScene(new Scene(loaded.getKey(), 900, 700));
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
}
