package app.MoonDecider;

public final class Bins {
    public static int bin(double p) {
        if (p <= 0.0) return 0;
        if (p <= 0.10) return 1;
        if (p <= 0.20) return 2;
        if (p <= 0.30) return 3;
        return 4;
    }
}
