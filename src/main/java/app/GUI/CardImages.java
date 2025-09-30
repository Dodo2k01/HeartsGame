package app.GUI;

import app.game.Card;
import app.game.CardRank;
import app.game.CardSuit;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class CardImages {
  private static final Map<String, Image> CACHE = new HashMap<>();

  private CardImages() {}

  /**
   * Given a card rank, returns its string representation for the file name.
   * 
   * @param rank The card rank to convert to a file part.
   * @return The string representation of the card rank for the file name.
   */
  private static String rankToFilePart(CardRank rank) {
    switch (rank) {
      case CardRank.ACE:
      case CardRank.JACK:
      case CardRank.QUEEN:
      case CardRank.KING:
        return rank.getName().toLowerCase();
      default:
        return String.valueOf(rank.getValue());
    }
  }

  /**
   * Given a card suit, returns its string representation for the file name.
   * 
   * @param suit The card suit to convert to a file part.
   * @return The string representation of the card suit for the file name.
   */
  private static String suitToFilePart(CardSuit suit) {
    return suit.name().toLowerCase(Locale.ROOT);
  }

  /**
   * Loads an image from the given path, and caches it.
   * 
   * @param path The path to the image.
   * @param targetHeight The target height of the image.
   * @return The loaded image.
   */
  private static Image load(String path, double targetHeight) {
    return CACHE.computeIfAbsent(
        path,
        p ->
            new Image(
                Objects.requireNonNull(CardImages.class.getResourceAsStream(p)),
                0,
                targetHeight,
                true,
                true));
  }

  /**
   * Creates an ImageView for the given card, at the given target height.
   * 
   * @param c The card to create an ImageView for.
   * @param targetHeight The target height of the image.
   * @return The created ImageView.
   */
  public static ImageView face(Card c, double targetHeight) {
    String file =
        String.format(
            "/images/cards/%s_%s.png", suitToFilePart(c.getSuit()), rankToFilePart(c.getRank()));
    Image img = load(file, targetHeight);
    ImageView iv = new ImageView(img);
    iv.setPreserveRatio(true);
    iv.setFitHeight(targetHeight);
    iv.setSmooth(true);
    return iv;
  }

  /**
   * Creates an ImageView for the back of a card, at the given target height.
   * 
   * @param targetHeight The target height of the image.
   * @return The created ImageView.
   */
  public static ImageView back(double targetHeight) {
    String file = "/images/cards/back.png";
    Image img = load(file, targetHeight);
    ImageView iv = new ImageView(img);
    iv.setPreserveRatio(true);
    iv.setFitHeight(targetHeight);
    iv.setSmooth(true);
    return iv;
  }
}
