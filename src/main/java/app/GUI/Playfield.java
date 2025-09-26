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
    table.setHgap(20);
    table.setVgap(20);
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
