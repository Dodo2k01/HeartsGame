package app.DataCollection;


import java.util.UUID;

public class MoonHandRecord extends RecordML{
    private static final String FILE_NAME = "data/moon_hand_record_training.csv";
    private final String recordID;
    private final String roundID;
    private int[] playersHandsPreDiscard;
    private int[] discardedCards;
    private int successfulMoonAttempt;

    public MoonHandRecord(String roundID){
        this.recordID = UUID.randomUUID().toString();
        this.roundID = roundID;
    }

    @Override
    protected String getFileName() {return FILE_NAME;}

    public void setPlayerHandPreDiscard(int[] playersHandsPreDiscard) {
        this.playersHandsPreDiscard = playersHandsPreDiscard;
    }
    public void setDiscardedCards(int[] discardedCards) {
        this.discardedCards = discardedCards;
    }
    public void setSuccessfulMoonAttempt(int successfulMoonAttempt) {
        this.successfulMoonAttempt = successfulMoonAttempt;
    }

    protected String toCSV(){
        StringBuilder str = new StringBuilder();
        str.append(recordID).append(",");
        str.append(roundID).append(",");
        for (int i = 0; i < playersHandsPreDiscard.length; i++) {
            str.append(playersHandsPreDiscard[i]).append(",");
        }
        for (int i = 0; i < discardedCards.length; i++) {
            str.append(discardedCards[i]).append(",");
        }
        str.append(successfulMoonAttempt);
        if(str.length() > 0 && str.charAt(str.length()-1)==','){str.deleteCharAt(str.length()-1);}
        return str.toString();
    }

    @Override
    protected String getCSVHeader(){
        StringBuilder str = new StringBuilder();
        str.append("RecordID,");
        str.append("RoundID,");
        str.append(getHeaderFor("pre_disc", 52));
        str.append(getHeaderFor("cards_discarded", 52));
        str.append("moon_success");
        if(str.length() > 0 && str.charAt(str.length()-1)==','){str.deleteCharAt(str.length()-1);}
        return str.toString();
    }

}
