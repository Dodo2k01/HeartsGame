package app.utils;

import java.util.WeakHashMap;
import javafx.geometry.Point2D;
import javafx.scene.Node;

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
