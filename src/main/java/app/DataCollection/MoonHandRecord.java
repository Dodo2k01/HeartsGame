package app.DataCollection;


import java.io.File;

public class MoonHandRecord extends RecordML{
    private static final String FILE_NAME = "data/moon_hand_record_training.csv";
    private static int roundCounter = 0;
    private final int roundID;
    private int[][] playersHandsPreDiscard;
    private int[][] discardedCards;
    private int[][] playersHandsPostDiscard;
    private int[] successfulMoonAttempt;

    public MoonHandRecord(){
        this.roundID = roundCounter++;
    }

    @Override
    protected String getFileName() {return FILE_NAME;}

    public int getRoundID() {
        return roundID;
    }

    public void setPlayersHandsPreDiscard(int[][] playersHandsPreDiscard) {
        this.playersHandsPreDiscard = playersHandsPreDiscard;
    }
    public void setPlayersHandsPostDiscard(int[][] playersHandsPostDiscard) {
        this.playersHandsPostDiscard = playersHandsPostDiscard;
    }
    public void setDiscardedCards(int[][] discardedCards) {
        this.discardedCards = discardedCards;
    }
    public void setSuccessfulMoonAttempt(int[] successfulMoonAttempt) {
        this.successfulMoonAttempt = successfulMoonAttempt;
    }

    protected String toCSV(){
        StringBuilder str = new StringBuilder();
        str.append(roundID).append(",");
        for (int i = 0; i < playersHandsPreDiscard.length; i++) {
            for (int j = 0; j < playersHandsPreDiscard[i].length; j++) {
                str.append(playersHandsPreDiscard[i][j]).append(",");
            }
        }
        for (int i = 0; i < discardedCards.length; i++) {
            for (int j = 0; j < discardedCards[i].length; j++) {
                str.append(discardedCards[i][j]).append(",");
            }
        }
        for (int i = 0; i < playersHandsPostDiscard.length; i++) {
            for (int j = 0; j < playersHandsPostDiscard[i].length; j++) {
                str.append(playersHandsPostDiscard[i][j]).append(",");
            }
        }
        for (int i = 0; i < successfulMoonAttempt.length; i++) {
            str.append(successfulMoonAttempt[i]).append(",");
        }
        if(str.length() > 0 && str.charAt(str.length()-1)==','){str.deleteCharAt(str.length()-1);}
        return str.toString();
    }

    @Override
    protected String getCSVHeader(){
        StringBuilder str = new StringBuilder();
        str.append("RoundID,");
        for (int i = 0; i < 4; i++) str.append(getHeaderFor("P#"+i+"_pre_disc", 52));
        for (int i = 0; i < 4; i++) str.append(getHeaderFor("P#"+i+"_post_disc", 52));
        for (int i = 0; i < 4; i++) str.append(getHeaderFor("P#"+i+"_discarded", 52));
        for (int i = 0; i < 4; i++) str.append("P#"+i+"_moon_attempt,");
        if(str.length() > 0 && str.charAt(str.length()-1)==','){str.deleteCharAt(str.length()-1);}
        return str.toString();
    }

}
