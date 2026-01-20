package app.MoonDecider;

import java.io.Serializable;
import smile.regression.RegressionTree;

public record MoonModel(
    RegressionTree model, // The actual Smile brain
    String[] featureCols, // The exact order of columns needed for prediction
    double[] binThresholds)
    implements Serializable {
  private static final long serialVersionUID = 1L;
}
