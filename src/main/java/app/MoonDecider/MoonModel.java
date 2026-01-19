package app.MoonDecider;

import smile.regression.RegressionTree;

import java.io.Serializable;

public record MoonModel(RegressionTree model,       // The actual Smile brain
                        String[] featureCols,       // The exact order of columns needed for prediction
                        double[] binThresholds) implements Serializable {
    private static final long serialVersionUID = 1L;
}
