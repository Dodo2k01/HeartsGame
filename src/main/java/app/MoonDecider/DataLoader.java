package app.MoonDecider;

import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;

import java.io.*;
import java.net.URISyntaxException;
import java.util.*;
import org.apache.commons.csv.CSVFormat;
import smile.data.DataFrame;
import smile.io.Read;

public final class DataLoader {
  private final String TARGET;
  private final String PHASE;

  private final HashSet<String> DROP_COLS =
      new HashSet<>(Arrays.asList("RecordID", "RoundID", "PlayerIdx"));

  public DataLoader(
      boolean successRate, boolean avgPenalties, boolean preDiscard, boolean postDiscard) {
    if (successRate && avgPenalties) {
      throw new IllegalArgumentException(
          "Cannot use successRate and avgScore as the target at the same time!");
    } else if (!successRate && !avgPenalties) {
      throw new IllegalArgumentException("You have to select the target label!");
    } else if (preDiscard && postDiscard) {
      throw new IllegalArgumentException(
          "Cannot use preDiscard and postDiscard prediction at the same time!");
    } else if (!preDiscard && !postDiscard) {
      throw new IllegalArgumentException(
          "You have to select if it is pre discard and post discard prediction!(Works only with 13 card hands!");
    } else {
      TARGET = successRate ? "moonSuccessRate" : "avgPenalties";
      PHASE = preDiscard ? "_pre" : "_post";
    }
    System.out.println("Loading data from " + TARGET);
    System.out.println("Loading data from " + PHASE);
  }

  public MoonData load(String csvPath) throws IOException, URISyntaxException {
    String cleanPath = cleanCSV(csvPath);
    DataFrame df = Read.csv(cleanPath, CSVFormat.DEFAULT.withFirstRecordAsHeader());
    System.out.println("Loaded data from " + csvPath);
    String suffixToKeep = PHASE.equals("_pre") ? "_pre" : "_post";
    List<String> keep = new ArrayList<>();
    for (String col : df.names()) {
      if (DROP_COLS.contains(col)) {
        continue;
      }
      if (col.contains(suffixToKeep)) {
        keep.add(col);
      } else if (col.equals(TARGET)) {
        keep.add(TARGET);
      }
    }
    DataFrame df2 = df.select(keep.toArray(String[]::new));
    keep.removeIf(s -> s.equals(TARGET));
    var features = keep.toArray(String[]::new);
    return new MoonData(df2, TARGET, features);
  }

  private String cleanCSV(String originalPath) throws IOException {
    String cleanPath = originalPath.replace(".csv", "_clean.csv");

    try (BufferedReader reader = new BufferedReader(new FileReader(originalPath));
        BufferedWriter writer = new BufferedWriter(new FileWriter(cleanPath))) {

      String header = reader.readLine();
      if (header == null) return cleanPath;

      // Count expected columns based on header
      int expectedCols = header.split(",").length;

      writer.write(header);
      writer.newLine();

      String line;
      int dropped = 0;
      while ((line = reader.readLine()) != null) {
        // 1. Check comma count
        // Split the line into tokens
        String[] tokens = line.split(",");

        // 1. Basic length check
        if (tokens.length != expectedCols) {
          dropped++;
          continue;
        }

        // 2. Type validation
        boolean isRowValid = true;
        try {
          // Skip index 0 (RecordID) and 1 (RoundID) -> They are Strings

          // Validate Middle Columns (Ints)
          // From index 2 up to length-2 are Integers
          for (int i = 2; i < tokens.length - 2; i++) {
            Integer.parseInt(tokens[i].trim());
          }

          // Validate Last 2 Columns (Doubles)
          Double.parseDouble(tokens[tokens.length - 2].trim()); // Moon Rate
          Double.parseDouble(tokens[tokens.length - 1].trim()); // Avg Penalties

        } catch (NumberFormatException e) {
          isRowValid = false;
        }

        if (!isRowValid) {
          dropped++;
          continue; // Skip writing this bad line
        }

        // If we survived, write the line
        writer.write(line);
        writer.newLine();
      }
      System.out.println("Cleaned CSV. Dropped " + dropped + " bad rows.");
      return cleanPath;
    }
  }

  public static void main(String[] args) throws IOException, URISyntaxException {
    DataLoader dl = new DataLoader(true, false, false, true);
    MoonData md = dl.load("./data/moon_hand_record_training_corrected.csv");
    System.out.println("Columns: " + String.join(", ", md.df().names()));
    try {
      Map<Double, Long> counts =
          md.df().stream()
              .collect(
                  groupingBy(
                      row -> Double.parseDouble(row.get(md.targetCol()).toString()), counting()));
      counts.entrySet().stream()
          .sorted(Map.Entry.comparingByKey())
          .forEach(e -> System.out.println(e.getKey() + " -> " + e.getValue()));
      System.out.println(
          "TOTAL: "
              + counts.entrySet().stream().mapToInt(e -> Math.toIntExact(e.getValue())).sum());

    } catch (Exception e) {
      e.printStackTrace();
    }
  }
}
