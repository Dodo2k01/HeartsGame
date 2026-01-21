package app.MoonDecider;

import java.util.Arrays;
import java.util.List;
import smile.base.cart.Loss;
import smile.data.DataFrame;
import smile.regression.GradientTreeBoost;

public class Options {
  private static final List<GradientTreeBoost.Options> options =
      Arrays.asList(
          // === PRECISION-FOCUSED CONFIGURATIONS ===

          // Config 0: Deep trees + low shrinkage (stable, captures complex patterns)
          new GradientTreeBoost.Options(Loss.lad(), 500, 6, 64, 3, 0.05, 0.7, null, null));

  public static GradientTreeBoost.Options getOptions(int idx, DataFrame validation) {
    var option = options.get(idx);
    return new GradientTreeBoost.Options(
        option.loss(),
        option.ntrees(),
        option.maxDepth(),
        option.maxNodes(),
        option.nodeSize(),
        option.shrinkage(),
        option.subsample(),
        validation,
        null);
  }

  public static int size() {
    return options.size();
  }

  public static String getConfigName(int idx) {
    GradientTreeBoost.Options opt = options.get(idx);
    return String.format(
        "trees = %d, d=%d,n=%d,s=%.2f,sub=%.1f",
        opt.ntrees(), opt.maxDepth(), opt.nodeSize(), opt.shrinkage(), opt.subsample());
  }
}
