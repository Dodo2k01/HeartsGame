package app.DataCollection;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TrainingDataWriter {
    private static final Set<String> initializedFiles = new HashSet<>();
    private static final Object LOCK = new Object();

    public static void writeBatch(List<? extends RecordML> records) {
        if (records.isEmpty()) return;
        String fileName = records.get(0).getFileName();


        synchronized (LOCK) {
            boolean fileExists = new java.io.File(fileName).exists();

            try (PrintWriter pw = new PrintWriter(new FileWriter(fileName, true))) {
                // Write Header only if file didn't exist
                boolean isNewFile = !fileExists || new java.io.File(fileName).length() == 0;

                if (isNewFile && !initializedFiles.contains(fileName)) {
                    pw.println(records.get(0).getCSVHeader());
                    initializedFiles.add(fileName);
                }

                for (RecordML r : records) {
                    pw.println(r.toCSV());
                }
                pw.flush();
            } catch (IOException e) {
                e.printStackTrace();
                throw new RuntimeException("Error writing training data to file " + fileName, e);
            }
        }
    }
}
