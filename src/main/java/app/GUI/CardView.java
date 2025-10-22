package app.GUI;

import app.Utils;
import app.game.Card;
import java.util.HashMap;
import java.util.Map;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.Transition;
import javafx.animation.TranslateTransition;
import javafx.fxml.FXML;
import javafx.geometry.Point2D;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.util.Duration;
import javafx.util.Pair;

public class CardView {
  @FXML private ImageView cardView;

  private static Map<Card, Image> cache = new HashMap<>();

  private boolean hovered = false;
  private boolean selectable = false;
  private Card card;
  private Transition transition;
  private Point2D targetPosition = new Point2D(0, 0);

  public void initialize() {
    double jumpDist = 50;
    cardView.setOnMouseEntered(
        ev -> {
          if (this.selectable) {
            double s = Math.sin(Math.toRadians(this.cardView.getRotate()));
            double c = Math.cos(Math.toRadians(this.cardView.getRotate()));
            _moveTo(
                targetPosition.getX() + s * jumpDist,
                targetPosition.getY() + c * -jumpDist,
                this.cardView.getRotate(),
                Duration.millis(100),
                Duration.millis(0));
            this.hovered = true;
          }
        });
    cardView.setOnMouseExited(
        ev -> {
          if (this.hovered) {
            _moveTo(
                targetPosition.getX(),
                targetPosition.getY(),
                this.cardView.getRotate(),
                Duration.millis(100),
                Duration.millis(0));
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
  }

  public void setSelectable(boolean selectable) {
    this.selectable = selectable;
  }

  public void moveTo(double x, double y, double rot, Duration duration, Duration delay) {
    _moveTo(x, y, rot, duration, delay);
    this.targetPosition = new Point2D(x, y);
  }

  private void _moveTo(double x, double y, double rot, Duration duration, Duration delay) {
    if (this.transition != null) {
      this.transition.stop();
    }

    TranslateTransition tt = new TranslateTransition(duration, this.cardView);
    tt.setToX(x - this.cardView.getBoundsInLocal().getWidth() / 2);
    tt.setToY(y - this.cardView.getBoundsInLocal().getHeight() / 2);
    tt.setDelay(delay);

    RotateTransition rt = new RotateTransition(duration, this.cardView);
    rt.setToAngle(rot);
    rt.setDelay(delay);

    ParallelTransition pt = new ParallelTransition(tt, rt);
    pt.play();
    this.transition = pt;
    this.hovered = false;
  }

  public ImageView getImage() {
    return this.cardView;
  }
}
