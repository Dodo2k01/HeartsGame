package app.MoonDecider;



public final class Bins {

  public static int bin(double p) {
    if (p < 0.3) return 0;
    return 1;
  }
}
