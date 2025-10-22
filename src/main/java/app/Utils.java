package app;

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.media.AudioClip;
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

  /**
   * Plays a sound from the resources folder with a specified pitch range.
   *
   * @param sound the name of the sound file (with or without extension)
   * @param pitchRange the range of pitch variation. If 0, plays at normal pitch.
   */
  public static void playSound(String sound, double pitchRange) {
    // Remove any extension for consistency
    AudioClip audioClip =
        new AudioClip(Utils.class.getResource("/sounds/" + sound + ".wav").toString());
    double pitch = 1.0 + (Math.random() - 0.5) * pitchRange;
    audioClip.setRate(pitch);
    audioClip.play();
  }

  /**
   * Plays a sound from the resources folder at normal pitch (no variation).
   *
   * @param sound the name of the sound file (with or without extension)
   */
  public static void playSound(String sound) {
    playSound(sound, 0.0);
  }
}
