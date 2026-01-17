package app.MoonDecider;

import smile.data.DataFrame;
import smile.io.Read;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

public final class DataLoader {
    private final String TARGET;
    private final String PHASE;

    private final HashSet<String> DROP_COLS = new HashSet<>(Arrays.asList("RecordID", "RoundID", "PlayerIdx"));

    public DataLoader(boolean successRate, boolean avgPenalties, boolean preDiscard, boolean postDiscard) {
        if (successRate && avgPenalties) {
            throw new IllegalArgumentException("Cannot use successRate and avgScore as the target at the same time!");
        }
        else if (!successRate && !avgPenalties) {
            throw new IllegalArgumentException("You have to select the target label!");
        }
        else if (preDiscard && postDiscard) {
            throw new IllegalArgumentException("Cannot use preDiscard and postDiscard prediction at the same time!");
        }
        else if (!preDiscard && !postDiscard) {
            throw new IllegalArgumentException("You have to select if it is pre discard and post discard prediction!(Works only with 13 card hands!");
        }
        else{
            TARGET = successRate ? "moonSuccessRate" : "avgPenalties";
            PHASE = preDiscard ? "_pre" : "_post";
        }
    }

    public MoonData load(String csvPath) throws IOException, URISyntaxException {
        DataFrame df = Read.csv(csvPath);
        String suffixToKeep = PHASE.equals("_pre") ? "_pre" : "_post";
        List<String> keep = new ArrayList<>();
        for (String col : df.names()){
            if (DROP_COLS.contains(col)) {continue;}
            if (col.contains(suffixToKeep)) {
                keep.add(col);
            }
            else if (col.equals(TARGET)) {
                keep.add(TARGET);
            }
        }
        DataFrame df2 = df.select(keep.toArray(String[]::new));
        keep.removeLast();
        return new MoonData(df2, TARGET, keep.toArray(String[]::new));
    }

}
