package app.MoonDecider;

import java.util.*;
import java.util.stream.Collectors;
import smile.classification.RandomForest;
import smile.data.DataFrame;
import smile.data.Tuple;
import smile.data.type.StructType;
import smile.validation.metric.*;

public class Utils {

  static int[] stratify(DataFrame df, String target) {
    double[] y = df.column(target).toDoubleArray();
    int[] stratify = new int[y.length];
    for (int i = 0; i < y.length; i++) {
      double val = y[i];
      if (val < 0.001) stratify[i] = 0;
      else if (val <= 0.16) stratify[i] = 1;
      else if (val <= 0.32) stratify[i] = 2;
      else if (val <= 0.48) stratify[i] = 3;
      else stratify[i] = 4;
    }
    return stratify;
  }

  static DataFrame overSample(DataFrame train, String targetCol) {

    // 1. Convert the current training data to a List of Tuples
    List<Tuple> allRows = train.stream().collect(Collectors.toList());

    // 2. Isolate "High value" hands (Score >= 0.6) - aggressive oversampling
    List<Tuple> highValue =
        allRows.stream().filter(t -> t.getDouble(targetCol) >= 0.6).collect(Collectors.toList());

    // 3. Oversample high value heavily (these are the rarest and most important)
    if (!highValue.isEmpty()) {
      for (int k = 0; k < 35; k++) {
        allRows.addAll(highValue);
      }
    }

    // 4. Isolate "Good" hands (0.4 - 0.6)
    List<Tuple> goodHands =
        allRows.stream()
            .filter(
                t -> {
                  double val = t.getDouble(targetCol);
                  return val >= 0.4 && val < 0.6;
                })
            .collect(Collectors.toList());

    if (!goodHands.isEmpty()) {
      for (int k = 0; k < 25; k++) {
        allRows.addAll(goodHands);
      }
    }

    // 5. Isolate "Decent" hands (0.25 - 0.4) - moderate oversampling
    List<Tuple> decentHands =
        allRows.stream()
            .filter(
                t -> {
                  double val = t.getDouble(targetCol);
                  return val >= 0.25 && val < 0.4;
                })
            .collect(Collectors.toList());

    if (!decentHands.isEmpty()) {
      for (int k = 0; k < 12; k++) {
        allRows.addAll(decentHands);
      }
    }

    // 6. Isolate "Borderline" hands (0.18 - 0.25) - light oversampling
    List<Tuple> borderline =
        allRows.stream()
            .filter(
                t -> {
                  double val = t.getDouble(targetCol);
                  return val >= 0.18 && val < 0.25;
                })
            .collect(Collectors.toList());

    if (!borderline.isEmpty()) {
      for (int k = 0; k < 5; k++) {
        allRows.addAll(borderline);
      }
    }

    // 7. Rebuild the DataFrame with the new boosted data
    return DataFrame.of(train.schema(), allRows);
  }

  static DataFrame slice(DataFrame df, int[] indices) {
    StructType schema = df.schema();
    List<Tuple> rows = new ArrayList<>(indices.length);
    for (int i = 0; i < indices.length; i++) {
      rows.add(df.get(indices[i]));
    }
    return DataFrame.of(schema, rows);
  }

  static String printImportance(RandomForest model, String[] columnNames) {
    double[] importance = model.importance();
    if (importance.length > columnNames.length) {
      columnNames = Arrays.copyOf(columnNames, importance.length);
    }

    StringBuilder sb = new StringBuilder();
    sb.append("--- Feature Importance ---\n");
    for (int i = 0; i < importance.length; i++) {
      sb.append(String.format("%-20s: %.4f%n", columnNames[i], importance[i]));
    }

    System.out.print(sb);
    return sb.toString();
  }

  static String printEvaluations(RandomForest model, DataFrame test, String originalTarget) {
    // 1. Generate predictions on TEST set

    DataFrame testFeatures = test.drop("class");
    testFeatures = testFeatures.drop(originalTarget);
    int[] predictions = model.predict(testFeatures);
    int[] truth = test.column("class").toIntArray();

    // Get the original continuous scores for analysis
    double[] originalScores = test.column(originalTarget).toDoubleArray();

    Map<Double, Integer> misses = new HashMap<>();
    Map<Double, Integer> totals = new HashMap<>();
    for (int i = 0; i < truth.length; i++) {
      totals.merge(originalScores[i], 1, Integer::sum);
      if (predictions[i] == truth[i]) continue;
      double score = originalScores[i];
      misses.merge(score, 1, Integer::sum);
    }
    totals.entrySet().stream()
        .sorted(Map.Entry.comparingByKey())
        .forEach(
            e -> {
              if (misses.containsKey(e.getKey())) {
                int goodGuesses = e.getValue() - misses.get(e.getKey());
                int totalGuesses = totals.get(e.getKey());
                double score = (double) goodGuesses / totalGuesses;
                System.out.println("Value " + e.getKey() + " precision " + score);
              } else System.out.println("Value " + e.getKey() + " precision 1.0");
            });
    //        totals.entrySet().stream().sorted(Map.Entry.comparingByKey()).forEach(e -> {
    //            System.out.println("Value " + e.getKey() + " present " + e.getValue() + "
    // times!");
    //        });

    // 2. Confusion Matrix
    StringBuilder sb = new StringBuilder();
    ConfusionMatrix matrix = ConfusionMatrix.of(truth, predictions);
    sb.append("\n--- Confusion Matrix ---\n");
    sb.append(matrix).append("\n");

    // 3. Calculate Scores
    double acc = Accuracy.of(truth, predictions);
    double f1 = FScore.F1.score(truth, predictions);
    double prec = Precision.of(truth, predictions);
    double rec = Recall.of(truth, predictions);

    sb.append(String.format("Accuracy:  %.4f%n", acc));
    sb.append(String.format("F1 Score:  %.4f%n", f1));
    sb.append(String.format("Precision: %.4f%n", prec));
    sb.append(String.format("Recall:    %.4f%n", rec));

    System.out.print(sb);
    return sb.toString();
  }
}
