package app.utils;

import java.lang.ref.WeakReference;
import java.util.Objects;

import javafx.animation.Animation;
import javafx.animation.RotateTransition;
import javafx.animation.TranslateTransition;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.util.Duration;

public class TweenObject {
  public WeakReference<Node> node;
  public Point2D anchor = new Point2D(0.5, 0.5);
  public Point2D position = new Point2D(0, 0);
  public Point2D offset = new Point2D(0, 0);
  public double rotate = 0;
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
    Node node = this.node.get();
    if (node == null || node.getScene() == null) {
      return new Point2D(0, 0);
    }
    return new Point2D(
        node.getScene().getWidth() * position.getX()
            - node.getBoundsInLocal().getWidth() * anchor.getX()
            + offset.getX(),
        node.getScene().getHeight() * position.getY()
            - node.getBoundsInLocal().getHeight() * anchor.getY()
            + offset.getY());
  }

  public void handleResize() {
    Node n = this.node.get();
    if (n == null || n.getScene() == null) {
      return;
    }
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
    this.rotate = angle;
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
