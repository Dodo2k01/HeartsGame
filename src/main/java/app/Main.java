package app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.util.Pair;

/**
 * Main application class that serves as the entry point for the JavaFX application. This class
 * extends Application and is responsible for initializing and displaying the primary stage of the
 * application.
 */
public class Main extends Application {

  /** Main GUI constructor. */
  public Main() {}

  @Override
  public void start(Stage stage) {
    stage.setTitle("Group 13 - Project 2-1");
    Pair<Pane, app.GUI.GuiController> root = Utils.loadFXML("Layout");
    stage.setScene(new Scene(root.getKey()));
    stage.show(); // Display the window
  }

  /**
   * Java Entry Point.
   *
   * @param args command line arguments passed to the application
   */
  public static void main(String[] args) {
    launch(args); // Launch JavaFX app
  }
}
