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

  private static String rankToFilePart(CardRank rank) {
    String n = rank.name().toLowerCase(Locale.ROOT);
    switch (n) {
      case "two":
        return "2";
      case "three":
        return "3";
      case "four":
        return "4";
      case "five":
        return "5";
      case "six":
        return "6";
      case "seven":
        return "7";
      case "eight":
        return "8";
      case "nine":
        return "9";
      case "ten":
        return "10";
      default:
        return n;
    }
  }

  private static String suitToFilePart(CardSuit suit) {
    return suit.name().toLowerCase(Locale.ROOT);
  }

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

  public static ImageView face(Card c, double targetHeight) {
    String file =
        "/images/cards/" + suitToFilePart(c.getSuit()) + "_" + rankToFilePart(c.getRank()) + ".png";
    Image img = load(file, targetHeight);
    ImageView iv = new ImageView(img);
    iv.setPreserveRatio(true);
    iv.setFitHeight(targetHeight);
    iv.setSmooth(true);
    return iv;
  }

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
