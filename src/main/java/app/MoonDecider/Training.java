package app.MoonDecider;

import static app.MoonDecider.Utils.*;

import java.util.Arrays;
import smile.data.DataFrame;
import smile.data.Tuple;
import smile.data.formula.Formula;
import smile.regression.GradientTreeBoost;
import smile.validation.Bag;
import smile.validation.CrossValidation;

public class Training {
  MoonData moonData;
  Formula formula;

  private final String[] BIN_NAMES = {"[0, 0.35]", "(0.35, 1]"};

  public Training(MoonData moonData) {
    this.moonData = moonData;
    this.formula = Formula.lhs(moonData.targetCol());
  }

  public MoonModel runPipeline(int kFolds) {
    System.out.println("Running CV on FULL DATASET with cross validation (No Holdout)...");
    runCVLoop(moonData.df(), kFolds);
    // Train final model on everything
    return null;
  }

  private void runCVLoop(DataFrame trainDf, int kFolds) {
    int[] strata = stratify(trainDf, moonData.targetCol());
    Bag[] folds = CrossValidation.stratify(strata, kFolds);
    int nBins = BIN_NAMES.length;

    // Store results per config
    int[][] configResults = new int[Options.size()][nBins * nBins];

    for (int i = 0; i < folds.length; i++) {
      DataFrame train = slice(trainDf, folds[i].samples());
      DataFrame properTrain = overSample(train, moonData.targetCol());
      DataFrame val = slice(trainDf, folds[i].oob());

      evaluateFold(i, properTrain, val, nBins, configResults);
    }

    // Print summary
    printConfigResults(configResults, nBins);
  }

  private void evaluateFold(
      int foldIdx, DataFrame train, DataFrame val, int nBins, int[][] configResults) {
    System.out.println("Fold " + (foldIdx + 1) + "...");

    for (int c = 0; c < Options.size(); c++) {
      int[][] foldCM = new int[nBins][nBins];

      GradientTreeBoost model = GradientTreeBoost.fit(formula, train, Options.getOptions(c, val));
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
    System.out.printf(
        "%-12s | %-8s | %-8s | %-8s | %-8s%n", "Bin", "Count", "Prec", "Recall", "F1");
    System.out.println("-------------------------------------------------------");

    int nBins = BIN_NAMES.length;
    for (int b = 0; b < nBins; b++) {
      int truePos = cm[b][b];
      int actualCount = Arrays.stream(cm[b]).sum();

      int predCount = 0;
      for (int r = 0; r < nBins; r++) predCount += cm[r][b];

      double precision = (predCount == 0) ? 0.0 : (double) truePos / predCount;
      double recall = (actualCount == 0) ? 0.0 : (double) truePos / actualCount;
      double f1 = (precision + recall == 0) ? 0.0 : 2 * (precision * recall) / (precision + recall);

      System.out.printf(
          "%-12s | %-8d | %5.1f%%   | %5.1f%%   | %5.1f%%%n",
          BIN_NAMES[b], actualCount, precision * 100, recall * 100, f1 * 100);
    }
  }

  public static void main(String[] args) throws Exception {
    java.util.logging.Logger.getLogger("smile.regression.GradientTreeBoost")
        .setLevel(java.util.logging.Level.WARNING);
    DataLoader dl = new DataLoader(true, false, false, true);
    MoonData md = dl.load("./data/moon_hand_record_training_corrected.csv");
    Training train = new Training(md);
    train.runPipeline(5);
  }
}
