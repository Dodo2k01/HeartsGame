package app.gui;

import app.game.Player;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import javafx.util.Pair;

public class EndGame {
  @FXML private Label winnerLabel;
  @FXML private Label score1;
  @FXML private Label score2;
  @FXML private Label score3;
  @FXML private Label score4;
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
    Label[] scoreLabels = {score1, score2, score3, score4};
    for (int i = 0; i < scoreLabels.length; i++) {
      if (i < players.length) {
        String name =
            "Player " + (i + 1) + (players[i].getType().name().equals("AI") ? " [AI]" : "");
        scoreLabels[i].setText(name + ": " + players[i].getScore());
      } else {
        scoreLabels[i].setText("—");
      }
    }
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
