package app.GUI;

import app.Utils;
import app.game.Card;
import app.utils.TweenObject;
import app.utils.TweenService;
import java.util.HashMap;
import java.util.Map;
import javafx.fxml.FXML;
import javafx.geometry.Point2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Pair;

public class CardView {
  @FXML private ImageView cardView;

  private static Map<Card, Image> cache = new HashMap<>();

  private boolean hovered = false;
  private boolean selectable = false;
  private boolean disabled = false;
  private Card card;

  public void initialize() {
    double jumpDist = 50;
    cardView.setOnMouseEntered(
        ev -> {
          if (this.selectable) {
            TweenObject tween = TweenService.getTween(cardView);
            double angle = Math.toRadians(tween.rotate);
            TweenService.moveTo(
                this.cardView,
                tween.position,
                new Point2D(Math.sin(angle) * jumpDist, Math.cos(angle) * -jumpDist),
                100,
                0);
            this.hovered = true;
          }
        });
    cardView.setOnMouseExited(
        ev -> {
          if (this.hovered) {
            var tween = TweenService.getTween(cardView);
            TweenService.moveTo(this.cardView, tween.position, 100, 0);
          }
        });
  }

  public static CardView get(Card card) {
    Pair<ImageView, CardView> pair = Utils.loadFXML("Card");
    pair.getValue().setCard(card);
    return pair.getValue();
  }

  public Card getCard() {
    return this.card;
  }

  public void setCard(Card card) {
    this.card = card;

    Image img =
        cache.computeIfAbsent(
            card,
            c -> {
              String path =
                  card == null
                      ? "/images/cards/back.png"
                      : String.format(
                          "/images/cards/%s_%s.png",
                          c.getSuit().name().toLowerCase(),
                          switch (c.getRank()) {
                            case ACE -> "ace";
                            case JACK -> "jack";
                            case QUEEN -> "queen";
                            case KING -> "king";
                            default -> Integer.toString(c.getRank().getValue());
                          });
              return new Image(CardView.class.getResourceAsStream(path));
            });
    cardView.setImage(img);

    this.setDisabled(this.disabled);
  }

  public void setSelectable(boolean selectable) {
    this.selectable = selectable;
  }

  public void setDisabled(boolean disabled) {
    if (this.card == null) return;
    // Shade it black
    this.disabled = disabled;
    if (disabled) {
      this.cardView.setEffect(new javafx.scene.effect.ColorAdjust(0, 0, -0.5, 0));
    } else {
      this.cardView.setEffect(null);
    }
  }

  public ImageView getImage() {
    return this.cardView;
  }
}
