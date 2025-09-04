package app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.util.Pair;

public class Main extends Application {

  @Override
  public void start(Stage stage) {
    stage.setTitle("Group 13 - Project 2-1");
    Pair<Pane, Void> root = Utils.loadFXML("Layout");
    stage.setScene(new Scene(root.getKey()));
    stage.show(); // Display the window
  }

  public static void main(String[] args) {
    launch(args); // Launch JavaFX app
  }
}
