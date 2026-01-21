package app.MoonDecider;

import static app.MoonDecider.Utils.*;

import java.io.*;
import java.net.URISyntaxException;
import smile.base.cart.SplitRule;
import smile.classification.RandomForest;
import smile.data.DataFrame;
import smile.data.formula.Formula;
import smile.validation.Bag;
import smile.validation.CrossValidation;

public class PredictNoZero implements Serializable {
  private static RandomForest forestPre;
  private static RandomForest forestPost;
  public static final String path = "./data/moon_hand_record_training_corrected.csv";
  private static MoonData PRE_RATE;
  private static MoonData POST_RATE;
  private static final Formula formulaClass = Formula.lhs("class");

  private static final RandomForest.Options[] OPTIONS = {
    new RandomForest.Options(
        2000, 5, SplitRule.GINI, 15, 500, 10, 0.8, new int[] {2, 1}, null, null),
    new RandomForest.Options(
        2000, 5, SplitRule.GINI, 15, 500, 10, 0.8, new int[] {4, 3}, null, null)
  };
  private static final String[] OPTIONS_NAMES = {"Weighted Voter"};

  public static MoonData getPreRate() {
    if (PRE_RATE == null) {
      try {
        PRE_RATE = new DataLoader(true, false, true, false).load(path);
      } catch (IOException | URISyntaxException e) {
        throw new RuntimeException(e);
      }
    }
    return PRE_RATE;
  }

  public static MoonData getPostRate() {
    if (POST_RATE == null) {
      try {
        POST_RATE = new DataLoader(true, false, false, true).load(path);
      } catch (IOException | URISyntaxException e) {
        throw new RuntimeException(e);
      }
    }
    return POST_RATE;
  }

  public static RandomForest getModel(boolean preDiscard) {
    if (preDiscard && forestPre == null) {
      trainFinalModel(true);
    } else if (forestPost == null) {
      trainFinalModel(false);
    }
    return preDiscard ? forestPre : forestPost;
  }

  private static void trainFinalModel(boolean preDiscard) {
    DataFrame df =
        classification(preDiscard)
            .drop(preDiscard ? getPreRate().targetCol() : getPostRate().targetCol());
    RandomForest model;
    if (preDiscard) {
      try (ObjectInputStream ois =
          new ObjectInputStream(
              new FileInputStream("./src/main/java/app/MoonDecider/SavedModels/preModel.ser"))) {
        model = (RandomForest) ois.readObject();
      } catch (IOException | ClassNotFoundException e) {
        e.printStackTrace();
        if (OPTIONS.length != 0) {
          model = RandomForest.fit(formulaClass, df, OPTIONS[0]);
        } else {
          model = RandomForest.fit(formulaClass, df);
        }
        try (ObjectOutputStream oos =
            new ObjectOutputStream(
                new FileOutputStream("./src/main/java/app/MoonDecider/SavedModels/preModel.ser"))) {
          oos.writeObject(model);
        } catch (IOException ex) {
          e.printStackTrace();
        }
      }
    } else {
      try (ObjectInputStream ois =
          new ObjectInputStream(
              new FileInputStream("./src/main/java/app/MoonDecider/SavedModels/postModel.ser"))) {
        model = (RandomForest) ois.readObject();
      } catch (IOException | ClassNotFoundException e) {
        e.printStackTrace();
        if (OPTIONS.length > 1) {
          model = RandomForest.fit(formulaClass, df, OPTIONS[1]);
        } else {
          model = RandomForest.fit(formulaClass, df);
        }
        try (ObjectOutputStream oos =
            new ObjectOutputStream(
                new FileOutputStream(
                    "./src/main/java/app/MoonDecider/SavedModels/postModel.ser"))) {
          oos.writeObject(model);
        } catch (IOException ex) {
          ex.printStackTrace();
        }
      }
    }
    if (preDiscard) {
      forestPre = model;
    } else {
      forestPost = model;
    }
  }

  private static DataFrame classification(boolean preDiscard) {
    DataFrame df = preDiscard ? PRE_RATE.df() : POST_RATE.df();
    String originalTarget = preDiscard ? PRE_RATE.targetCol() : POST_RATE.targetCol();
    int[] labels = df.stream().mapToInt(l -> l.getDouble(originalTarget) <= 0.04 ? 0 : 1).toArray();
    int[][] labelCol = new int[labels.length][1];
    for (int i = 0; i < labels.length; i++) {
      labelCol[i][0] = labels[i];
    }
    String newTarget = "class";
    DataFrame newTargetDf = DataFrame.of(labelCol, newTarget);
    return df.merge(newTargetDf);
  }

  public static String predict(boolean preDiscard, RandomForest.Options opt) {
    String originalTarget = preDiscard ? getPreRate().targetCol() : getPostRate().targetCol();
    DataFrame newDf = classification(preDiscard);
    // stratify using old target to get every range included in the train test split
    int[] stratifiedIndices = Utils.stratify(newDf, originalTarget);
    Bag[] folds = CrossValidation.stratify(stratifiedIndices, 5);
    Bag split = folds[4];
    int[] trainIndices = split.samples();
    int[] testIndices = split.oob();
    DataFrame train = slice(newDf, trainIndices);
    train = overSample(train, originalTarget);
    train = train.drop(originalTarget);
    DataFrame test = slice(newDf, testIndices);
    RandomForest model;
    if (opt == null) {
      model = RandomForest.fit(formulaClass, train);
    } else {
      model = RandomForest.fit(formulaClass, train, opt);
    }
    StringBuilder builder = new StringBuilder();
    builder.append(printImportance(model, getPreRate().featureCols()));
    builder.append(printEvaluations(model, test, originalTarget));
    return builder.toString();
  }

  public static void main(String[] args) throws IOException {
    predict(true, OPTIONS[0]);
  }
}
