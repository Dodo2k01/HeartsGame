package app;

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.util.Pair;

/** Utility class providing helper methods for the application. */
public class Utils {

  /** Utility class constructor. */
  private Utils() {}

  /**
   * Loads an FXML file and returns both the loaded root node and its controller. This method
   * constructs the full path to the FXML file by prepending "/fxml/" and appending ".fxml" to the
   * provided path.
   *
   * @param <T> the type of the root node loaded from the FXML file
   * @param <U> the type of the controller associated with the FXML file
   * @param fxmlPath the base name of the FXML file (without path or extension)
   * @return a Pair containing the loaded root node and its controller
   * @throws RuntimeException if the FXML file cannot be loaded due to IOException
   */
  public static <T, U> Pair<T, U> loadFXML(String fxmlPath) {
    FXMLLoader loader = new FXMLLoader(Utils.class.getResource("/fxml/" + fxmlPath + ".fxml"));
    try {
      return new Pair<T, U>(loader.load(), loader.getController());
    } catch (IOException e) {
      System.out.println(e);
      throw new RuntimeException(e);
    }
  }
}
