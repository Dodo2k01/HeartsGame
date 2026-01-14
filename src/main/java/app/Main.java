package app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import javafx.util.Pair;

/**
 * Main application entry point for the Hearts Card Game. Sets up the JavaFX application window and
 * loads the main menu.
 *
 * @author Team 13 - Project 2.1
 */
public class Main extends Application {

  public Main() {}

  /**
   * JavaFX application startup method. Configures the main window with proper sizing and loads the
   * menu layout.
   *
   * @param stage the primary stage for the application
   */
  @Override
  public void start(Stage stage) {
    // Set window title
    stage.setTitle("Hearts Card Game - Group 13");

    // Load the main menu layout from FXML
    Pair<Pane, app.gui.Menu> root = Utils.loadFXML("Menu");

    // Create and configure the scene with the loaded layout
    Scene scene = new Scene(root.getKey());
    scene.getStylesheets().add(getClass().getResource("/css/menu.css").toExternalForm());
    stage.setScene(scene);

    // Set window size constraints for better user experience
    stage.setMinWidth(800); // Minimum width to prevent content cutoff
    stage.setMinHeight(600); // Minimum height for proper layout
    stage.setWidth(900); // Default width
    stage.setHeight(700); // Default height

    // Show the application window
    stage.show();
  }

  // PLEASE RUN THE APPLICATION WITH THE FOLLOWING TERMINAL COMMAND IF NOT WORKING:
  //                mvn javafx:run
  public static void main(String[] args) {
    launch(args); // Start the JavaFX application
  }
}
