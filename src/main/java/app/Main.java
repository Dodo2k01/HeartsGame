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
    Pair<Pane, app.GUI.GuiController> root = Utils.loadFXML("Layout");

    // Create and configure the scene with the loaded layout
    stage.setScene(new Scene(root.getKey()));

    // Set window size constraints for better user experience
    stage.setMinWidth(800); // Minimum width to prevent content cutoff
    stage.setMinHeight(600); // Minimum height for proper layout
    stage.setWidth(900); // Default width
    stage.setHeight(700); // Default height

    // Show the application window
    stage.show();
  }


  // PLEASE RUN THE APPLICATION WITH THE TERMINAL COMMAND: 
  //                mvn javafx:run 
  // THE MAIN METHOD BELOW DOESN'T WORK PROPERLY WITH JAVA FX MODULES
  public static void main(String[] args) {
    launch(args); // Start the JavaFX application
  }
}
