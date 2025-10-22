package app.utils;

import javafx.geometry.Point2D;

public class Ellipse {
  private final double a; // semi-major axis
  private final double b; // semi-minor axis
  private final double x; // x-coordinate of the center
  private final double y; // y-coordinate of the center

  /**
   * Constructs an ellipse with given semi-major (a) and semi-minor (b) axes.
   *
   * @param a Semi-major axis (horizontal radius)
   * @param b Semi-minor axis (vertical radius)
   */
  public Ellipse(double a, double b) {
    this.a = a;
    this.b = b;
    this.x = 0;
    this.y = 0;
  }

  /**
   * Constructs an ellipse with given semi-major (a) and semi-minor (b) axes and center coordinates.
   *
   * @param a Semi-major axis (horizontal radius)
   * @param b Semi-minor axis (vertical radius)
   * @param x x-coordinate of the center
   * @param y y-coordinate of the center
   */
  public Ellipse(double a, double b, double x, double y) {
    this.a = a;
    this.b = b;
    this.x = x;
    this.y = y;
  }

  /**
   * Returns the Point2D (x, y) on the ellipse's border at the given angle (radians). Angle is
   * defined with respect to the center of the ellipse.
   *
   * @param angle Angle in radians
   * @return Point2D on the ellipse
   */
  public Point2D pointAt(double angle) {
    double x = this.x + a * Math.cos(angle);
    double y = this.y + b * Math.sin(angle);
    return new Point2D(x, y);
  }

  public Point2D pointAt(double angle, double multiplier) {
    double x = this.x + a * Math.cos(angle) * multiplier;
    double y = this.y + b * Math.sin(angle) * multiplier;
    return new Point2D(x, y);
  }

  /**
   * Given any point (x, y), returns the angle (in radians) corresponding to the ellipse parameter
   * for which that point would lie on the ellipse if extended from the center. This is computed as
   * atan2(y / b, x / a).
   *
   * @param x x-coordinate
   * @param y y-coordinate
   * @return angle in radians
   */
  public double angleFor(double x, double y) {
    return Math.atan2(y - this.y / b, x - this.x / a);
  }

  /** Returns the semi-major axis (horizontal radius) of the ellipse. */
  public double getA() {
    return a;
  }

  /** Returns the semi-minor axis (vertical radius) of the ellipse. */
  public double getB() {
    return b;
  }

  /** Get the x-coordinate of the center of the ellipse. */
  public double getX() {
    return x;
  }

  /** Get the y-coordinate of the center of the ellipse. */
  public double getY() {
    return y;
  }

  /** Get the eccentricity of the ellipse. */
  public double getEccentricity() {
    return Math.sqrt(1 - Math.pow(b / a, 2));
  }
}
