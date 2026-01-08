package app.DataCollection;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

public class TrainingDataWriter {
    private static final String FILE_NAME = "hearts_training_data.csv";
    private static final Object LOCK = new Object();
    private static boolean headerChecked = false;

    public static void writeBatch(List<MoveRecord> records) {
        if (records.isEmpty()) return;

        synchronized (LOCK) {
            boolean fileExists = new java.io.File(FILE_NAME).exists();

            try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME, true))) {
                // Write Header only if file didn't exist
                if (!fileExists && !headerChecked) {
                    pw.println(MoveRecord.getCSVHeader());
                    headerChecked = true;
                }

                for (MoveRecord r : records) {
                    pw.println(r.toCSV());
                }
            } catch (IOException e) {
                e.printStackTrace();
                throw new RuntimeException(e);
            }
        }
    }
}
