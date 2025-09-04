package app;

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.util.Pair;

public class Utils {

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
