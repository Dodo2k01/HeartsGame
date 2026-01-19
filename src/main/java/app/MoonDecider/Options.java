package app.MoonDecider;

import smile.base.cart.Loss;
import smile.data.DataFrame;
import smile.regression.GradientTreeBoost;

import java.util.Arrays;
import java.util.List;

public class Options {
    private static final List<GradientTreeBoost.Options> options = Arrays.asList(
// Go MUCH deeper - you need specific rules for those 86 hands
            new GradientTreeBoost.Options(Loss.lad(), 300, 8, 64, 5, 0.05, 0.5, null, null),  // d=8 (aggressive)
            new GradientTreeBoost.Options(Loss.lad(), 300, 6, 64, 2, 0.05, 0.5, null, null)  // d=6 + nodeSize=2
    );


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
                null
        );
    }

    public static int size() {
        return options.size();
    }
    public static String getConfigName(int idx) {
        GradientTreeBoost.Options opt = options.get(idx);
        return String.format("trees = %d, d=%d,n=%d,s=%.2f,sub=%.1f",
                opt.ntrees(), opt.maxDepth(), opt.nodeSize(), opt.shrinkage(), opt.subsample());
    }
}

