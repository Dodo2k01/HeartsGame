package app.MoonDecider;

public final class Bins {

  // Aggressive threshold for higher precision (fewer false positives)
  private static final double THRESHOLD = 0.4;

  public static int bin(double p) {
    if (p <= THRESHOLD) return 0;
    return 1;
  }

  // Alternative multi-bin method if you want finer granularity
  public static int binMulti(double p) {
    if (p <= 0.10) return 0; // Clearly not moon
    if (p <= 0.25) return 1; // Unlikely moon
    if (p <= 0.50) return 2; // Possible moon
    return 3; // Likely moon
  }
}
