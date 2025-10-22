package app.utils;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;
import javafx.animation.Animation;
import javafx.animation.RotateTransition;
import javafx.animation.TranslateTransition;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.util.Duration;

class TweenObject {
  public WeakReference<Node> node;
  public Point2D anchor = new Point2D(0.5, 0.5);
  public Point2D position = new Point2D(0, 0);
  public Point2D offset = new Point2D(0, 0);
  public TranslateTransition translateTransition;
  public RotateTransition rotateTransition;

  private ChangeListener<Bounds> resizeListener = (obs, oldVal, newVal) -> this.handleResize();

  public TweenObject(Node node) {
    this.node = new WeakReference<>(node);

    node.parentProperty()
        .addListener(
            (obs, oldVal, newVal) -> {
              if (oldVal != null) {
                oldVal.boundsInLocalProperty().removeListener(resizeListener);
              }
              if (newVal != null) {
                newVal.boundsInLocalProperty().addListener(resizeListener);
              }
            });
    if (node.getParent() != null) {
      node.getParent().boundsInLocalProperty().addListener(resizeListener);
    }

    node.boundsInLocalProperty().addListener((obs, oldVal, newVal) -> this.handleResize());
  }

  public Point2D calculatePosition() {
    if (this.node.get() == null) return new Point2D(0, 0);
    Node node = this.node.get();
    return new Point2D(
        node.getScene().getWidth() * position.getX()
            - node.getBoundsInLocal().getWidth() * anchor.getX()
            + offset.getX(),
        node.getScene().getHeight() * position.getY()
            - node.getBoundsInLocal().getHeight() * anchor.getY()
            + offset.getY());
  }

  public void handleResize() {
    Point2D newPosition = this.calculatePosition();
    if (this.translateTransition != null
        && this.translateTransition.getStatus() == Animation.Status.RUNNING) {
      this.translateTransition.setToX(newPosition.getX());
      this.translateTransition.setToY(newPosition.getY());
    } else {
      this.node.get().setTranslateX(newPosition.getX());
      this.node.get().setTranslateY(newPosition.getY());
    }
  }

  public void setPosition(Point2D position) {
    setPosition(position, 1, 0);
  }

  public void setPosition(Point2D position, double duration, double delay) {
    this.position = position;
    Point2D targetPosition = this.calculatePosition();
    TranslateTransition tt = new TranslateTransition(Duration.millis(duration), this.node.get());
    tt.setToX(targetPosition.getX());
    tt.setToY(targetPosition.getY());
    tt.setDelay(Duration.millis(delay));
    this.setTranslateTransition(tt);
  }

  public void setRotate(double angle) {
    setRotate(angle, 1, 0);
  }

  public void setRotate(double angle, double duration, double delay) {
    RotateTransition rt = new RotateTransition(Duration.millis(duration), this.node.get());
    rt.setToAngle(angle);
    rt.setDelay(Duration.millis(delay));
    this.setRotateTransition(rt);
  }

  public void setTranslateTransition(TranslateTransition transition) {
    if (this.translateTransition != null) {
      this.translateTransition.stop();
    }
    this.translateTransition = transition;
    this.translateTransition.play();
  }

  public void setRotateTransition(RotateTransition transition) {
    if (this.rotateTransition != null) {
      this.rotateTransition.stop();
    }
    this.rotateTransition = transition;
    this.rotateTransition.play();
  }
}

public class TweenService {

  // Weak hash map to avoid memory leaks
  static WeakHashMap<Node, TweenObject> tweens = new WeakHashMap<>();

  public static TweenObject getTween(Node node) {
    return tweens.computeIfAbsent(node, n -> new TweenObject(n));
  }

  public static void moveTo(Node node, Point2D position) {
    moveTo(node, position, 1, 0);
  }

  public static void moveTo(Node node, Point2D position, double duration, double delay) {
    moveTo(node, position, new Point2D(0, 0), duration, delay);
  }

  public static void moveTo(Node node, Point2D position, Point2D offset) {
    moveTo(node, position, offset, 1, 0);
  }

  public static void moveTo(
      Node node, Point2D position, Point2D offset, double duration, double delay) {
    moveTo(node, position, offset, new Point2D(0.5, 0.5), duration, delay);
  }

  public static void moveTo(Node node, Point2D position, Point2D offset, Point2D anchor) {
    moveTo(node, position, offset, anchor, 1, 0);
  }

  public static void moveTo(
      Node node, Point2D position, Point2D offset, Point2D anchor, double duration, double delay) {
    TweenObject tween = getTween(node);
    tween.offset = offset;
    tween.anchor = anchor;
    tween.setPosition(position, duration, delay);
  }

  public static void rotateTo(Node node, double angle) {
    rotateTo(node, angle, 1, 0);
  }

  public static void rotateTo(Node node, double angle, double duration, double delay) {
    TweenObject tween = getTween(node);
    tween.setRotate(angle, duration, delay);
  }
}
