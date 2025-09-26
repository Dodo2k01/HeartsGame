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

  public Playfield(int numHumans, int numAI) {
    // Initialize game state for the specified number of human and AI players
    this.numHumans = numHumans;
    this.numAI = numAI;
  }

  public BorderPane createPlayfieldUI(String title, Consumer<ActionEvent> backHandler) {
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
    back.setOnAction(e -> backHandler.accept(e));
    footer.getChildren().add(back);
    BorderPane.setMargin(footer, new Insets(16, 0, 0, 0));
    root.setBottom(footer);
    return root;
  }
}
