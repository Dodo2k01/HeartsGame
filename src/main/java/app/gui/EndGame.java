package app.gui;

import app.game.players.Player;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.util.Pair;

public class EndGame {
  @FXML private Label winnerLabel;
  @FXML private Label scores;
  @FXML private Button backToMenuButton;

  public void setGameResults(Player[] players) {
    // Find the winner (lowest score)
    Player winner = players[0];
    for (Player p : players) {
      if (p.getScore() < winner.getScore()) {
        winner = p;
      }
    }
    int winnerIndex = java.util.Arrays.asList(players).indexOf(winner);
    String winnerName =
        "Player " + (winnerIndex + 1) + (winner.getType().name().equals("AI") ? " [AI]" : "");
    winnerLabel.setText("Winner: " + winnerName);

    // Set scores
    StringBuilder scoresText = new StringBuilder();
    for (int i = 0; i < players.length; i++) {
      String nameBase = "Player " + (i + 1);
      String aiTag = players[i].getType().name().equals("AI") ? " [AI]" : "";
      String fullName = nameBase + aiTag;
      scoresText.append(fullName).append(": ").append(players[i].getScore());
      if (i < players.length - 1) {
        scoresText.append("\n");
      }
    }
    scores.setText(scoresText.toString());
  }

  @FXML
  public void handleBackToMenu() {
    // Swap back to the Menu scene
    Stage stage = (Stage) backToMenuButton.getScene().getWindow();
    Pair<BorderPane, Menu> loaded = app.Utils.loadFXML("Menu");
    stage.setTitle("Hearts Game - Menu");
    javafx.scene.Scene scene = new javafx.scene.Scene(loaded.getKey(), 900, 700);
    scene.getStylesheets().add(getClass().getResource("/css/menu.css").toExternalForm());
    stage.setScene(scene);
  }
}
