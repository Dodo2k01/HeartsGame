package app.MoonDecider;

public record MoonData(
        smile.data.DataFrame df
        , String targetCol
        , String[] featureCols) {}
