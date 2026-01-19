package app.MoonDecider;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import smile.data.DataFrame;

import smile.data.Tuple;
import smile.data.formula.Formula;
import smile.data.type.StructType;
import smile.regression.GradientTreeBoost;

import smile.validation.Bag;
import smile.validation.CrossValidation;


public class Training {
    MoonData moonData;
    Formula formula;


    private final String[] BIN_NAMES = {"[0, 0.3)", "[0.3, 1]"};

    public Training(MoonData moonData) {
        this.moonData = moonData;
        this.formula = Formula.lhs(moonData.targetCol());
    }

    public MoonModel runPipeline(int kFolds, double holdoutRatio) {
        if (holdoutRatio <= 0.001) {
            System.out.println("Running CV on FULL DATASET (No Holdout)...");
            runCVLoop(moonData.df(), kFolds);
            // Train final model on everything
            return null;
        }
        else{
            int[] strata = stratify(moonData.df());
            int splitK = (int) (1.0 / holdoutRatio);
            Bag[] splits = CrossValidation.stratify(strata, splitK);
            int[] holdoutIdx = splits[0].oob(); //test
            int[] trainIdx = splits[0].samples(); //train

            DataFrame trainDf = slice(moonData.df(), trainIdx);

            runCVLoop(trainDf, kFolds);
        }
        return null;
    }

    private void runCVLoop(DataFrame trainDf, int kFolds) {
        int[] strata = stratify(trainDf);
        Bag[] folds = CrossValidation.stratify(strata, kFolds);
        int nBins = BIN_NAMES.length;

        // Store results per config
        int[][] configResults = new int[Options.size()][nBins * nBins];

        for (int i = 0; i < folds.length; i++) {
            DataFrame train = slice(trainDf, folds[i].samples());
            DataFrame val = slice(trainDf, folds[i].oob());

            evaluateFold(i, train, val, nBins, configResults);
        }

        // Print summary
        printConfigResults(configResults, nBins);
    }

    private void evaluateFold(int foldIdx, DataFrame train, DataFrame val, int nBins, int[][] configResults) {
        System.out.println("Fold " + (foldIdx + 1) + "...");

        for (int c = 0; c < Options.size(); c++) {
            int[][] foldCM = new int[nBins][nBins];

            GradientTreeBoost model = GradientTreeBoost.fit(
                    formula,
                    train,
                    Options.getOptions(c, val)
            );
            accumulateConfusionMatrix(model, val, foldCM);

            // Accumulate results
            for (int r = 0; r < nBins; r++) {
                for (int col = 0; col < nBins; col++) {
                    configResults[c][r * nBins + col] += foldCM[r][col];
                }
            }
        }
    }

    private void printConfigResults(int[][] configResults, int nBins) {
        System.out.println("\n" + "=".repeat(70));
        System.out.println("FINAL RESULTS - ALL CONFIGURATIONS");
        System.out.println("=".repeat(70) + "\n");

        for (int c = 0; c < Options.size(); c++) {
            int[][] cm = new int[nBins][nBins];

            // Reconstruct confusion matrix from flattened array
            for (int r = 0; r < nBins; r++) {
                for (int col = 0; col < nBins; col++) {
                    cm[r][col] = configResults[c][r * nBins + col];
                }
            }

            System.out.println("Config " + c + ": " + Options.getConfigName(c));
            System.out.println("-".repeat(70));
            printBinStats(cm);
            System.out.println();
        }
    }



    private DataFrame overSample(DataFrame train){
        // 1. Convert the current training data to a List of Tuples
        List<Tuple> allRows = train.stream().collect(Collectors.toList());

// 2. Isolate the "Jackpot" hands (Score > 0.5)
        List<Tuple> winners = allRows.stream()
                .filter(t -> t.getDouble(moonData.targetCol()) > 0.5)
                .collect(Collectors.toList());

// 3. Oversample: Add copies of the winners back into the main list
// Since you only have ~33 winners, let's copy them 20 times to get ~600 rows
        if (!winners.isEmpty()) {
            for (int k = 0; k < 20; k++) {
                allRows.addAll(winners);
            }
        }

// 4. Also boost the "Middle" hands (0.15 - 0.5) slightly
        List<Tuple> contenders = allRows.stream()
                .filter(t -> {
                    double val = t.getDouble(moonData.targetCol());
                    return val > 0.15 && val <= 0.5;
                })
                .collect(Collectors.toList());

        if (!contenders.isEmpty()) {
            for (int k = 0; k < 2; k++) { // Just 2x or 3x for these
                allRows.addAll(contenders);
            }
        }

// 5. Rebuild the DataFrame with the new boosted data
        return DataFrame.of(train.schema(), allRows);
    }

    private int[] stratify(DataFrame df) {
        double[] y = df.column(moonData.targetCol()).toDoubleArray();
        int[] stratify = new int[y.length];
        for (int i = 0; i < y.length; i++) {
            double val = y[i];
            if(val < 0.001) stratify[i] = 0;
            else if (val <= 0.16) stratify[i] = 1;
            else if (val <= 0.32) stratify[i] = 2;
            else if (val <= 0.48) stratify[i] = 3;
            else stratify[i] = 4;
        }
        return stratify;
    }

    private DataFrame slice(DataFrame df, int[] indices) {
        StructType schema = df.schema();
        List<Tuple> rows = new ArrayList<>(indices.length);
        for (int i = 0; i < indices.length; i++) {
            rows.add(df.get(indices[i]));
        }
        return DataFrame.of(schema, rows);
    }

    private void accumulateConfusionMatrix(GradientTreeBoost model, DataFrame df, int[][] cm) {
        int n = df.nrow();
        for (int i = 0; i < n; i++) {
            Tuple t = df.get(i);
            double truth = t.getDouble(moonData.targetCol());
            double pred = model.predict(t);

            int trueBin = Bins.bin(truth);
            int predBin = Bins.bin(pred);

            cm[trueBin][predBin]++;
        }
    }

    private void printBinStats(int[][] cm) {
        System.out.printf("%-12s | %-8s | %-8s | %-8s | %-8s%n",
                "Bin", "Count", "Prec", "Recall", "F1");
        System.out.println("-------------------------------------------------------");

        int nBins = BIN_NAMES.length;
        for (int b = 0; b < nBins; b++) {
            int truePos = cm[b][b];
            int actualCount = Arrays.stream(cm[b]).sum();

            int predCount = 0;
            for (int r = 0; r < nBins; r++) predCount += cm[r][b];

            double precision = (predCount == 0) ? 0.0 : (double) truePos / predCount;
            double recall    = (actualCount == 0) ? 0.0 : (double) truePos / actualCount;
            double f1        = (precision + recall == 0) ? 0.0 : 2 * (precision * recall) / (precision + recall);

            System.out.printf("%-12s | %-8d | %5.1f%%   | %5.1f%%   | %5.1f%%%n",
                    BIN_NAMES[b], actualCount, precision * 100, recall * 100, f1 * 100);
        }
    }

    public static void main(String[] args) throws Exception {
        DataLoader dl = new DataLoader(true, false, false, true);
        MoonData md = dl.load("./data/moon_hand_record_training_corrected.csv");
        Training train = new Training(md);
        train.runPipeline(1, 0);

    }
}

