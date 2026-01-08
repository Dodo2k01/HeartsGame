package app.DataCollection;

import app.game.Card;
import app.game.CardRank;
import app.game.CardSuit;
import app.game.GameState.Game;
import app.game.Player;

import java.util.*;

public class MoveRecord {
    /*
    In the whole class i use convention [Me, Left, Across, Right].
    It means index 0 is for me, idx 1 on the left and so on.
    Same goes for ArrayLists, indexes in the ArrayList are referencing the players
    and nested int[] array objects are holding information about the specific player.
     */

    //Metadata
    private final int gameId;
    private final int roundNumber;
    private final int trickNumber;
    private final int[] scoresGame;
    private final int[] scoresRelativeGame; // for each score[myIdx] - score[player idx]
    private final int pointsTillEnd;
    private final int[] scoresRound;

    //General game knowledge
    private final boolean QofSCollected;
    private final int heartsBroken;
    private final int pileSize; //0 person beginning, ..., 3 - person plays last
    private final int[] pileCardsOneHot;
    private final int[] shootingTheMoonPossible;
    private final int[] myHandVector;
    private final int[] myLegalMoves;
    //Brain/Memory of the game
    private final int[][] cardsPlayed;
    private final int[][] voidSuits;
    //private final int[] passedCards; //To the player with idx = [(myIdx + 1) % players.length]
    //private final int[] cardsRecieved; // Cards I got from player idx = [(myIdx - 1) % players.length]

    private final int[] cardPlayedOneHot;
    //Calculated after the round ends
    private double finalScoreOutcomeRound;
    private int[] finalOutcomeGame;

    public MoveRecord(Game game, Card playedCard) {
        Player currentPlayer = game.getCurrentPlayerToMove();
        int myIdx = getMyIdx(game);
        int n = game.getPlayers().length;
        //[me, left, across, right]
        int[] indicesRelativeToMe = {myIdx, (myIdx + 1) % n, (myIdx + 2) % n, (myIdx + 3) % n};
        this.gameId = game.getId();
        this.roundNumber = game.getRoundNumber();
        this.trickNumber = game.getTrickNumber();
        int maxScore = Integer.MIN_VALUE;
        int[] scores = new int [n];
        for (int i = 0; i < n; i++) {
            scores[i] = game.getPlayers()[indicesRelativeToMe[i]].getScore();
            if (scores[i] > maxScore) {
                maxScore = scores[i];
            }
        }
        this.scoresGame = scores;
        int[] relativeScores = new int [n];
        for (int i = 0; i < n; i++) {relativeScores[i] = scores[0] - scores[i];}
        this.scoresRelativeGame = relativeScores;
        this.pointsTillEnd = 100 - maxScore;
        int[] collectedCardsPoints = new int [n];
        boolean QofSCollected = false;
        for (int i = 0; i < n; i++) {
            List<Card> collectedCards = game.getPlayers()[indicesRelativeToMe[i]].getCollectedCards();
            int points = 0;
            for (Card c : collectedCards) {
                points += game.getRuleSet().getPenalty(c);
                if(c.equals(Card.get(CardSuit.SPADES, CardRank.QUEEN))) QofSCollected = true;
            }
            collectedCardsPoints[i] = points;
        }
        this.scoresRound = collectedCardsPoints;
        this.QofSCollected = QofSCollected;
        this.heartsBroken = game.getHeartsBroken() ? 1 : 0;
        this.pileSize = game.getPile().size();
        int[] pileCardsOneHot = new int[52];
        for (int i = 0; i<52; i++){
            Card c = Card.getFullDeck().get(i);
            pileCardsOneHot[i] = game.getPile().contains(c) ? 1 : 0;
        }
        this.pileCardsOneHot = pileCardsOneHot;
        int[] shootingTheMoon = new int [n];
        for (int i = 0; i < n; i++) {
            boolean moonPossible = true;
            for (int j = 0; j < n; j++) {
                if (i == j) continue;
                if (collectedCardsPoints[j] > 0) {
                    moonPossible = false;
                    break;
                }
            }
            shootingTheMoon[i] = moonPossible ? 1 : 0;
        }
        this.shootingTheMoonPossible = shootingTheMoon;
        int[][] voidSuits = new int [4][4];
        for (int i = 0; i < n; i++) {
            int idx = indicesRelativeToMe[i];
            int playerId = game.getPlayers()[idx].getID();
            if(i == 0){
                for(int j = 0; j < CardSuit.values().length; j++){
                    boolean voidSuit = true;
                    for (Card c : game.getPlayers()[idx].getHand()) {
                        if(c.getSuit().equals(CardSuit.values()[j])) {
                            voidSuit = false;
                            break;
                        }
                    }
                    voidSuits[i][j] = voidSuit ? 1 : 0;
                }
            }
            else{
                for (int j = 0; j < CardSuit.values().length; j++) {
                        voidSuits[i][j] = game.getCardTracker()
                                .getVoidSuits()
                                .getOrDefault(playerId, EnumSet.noneOf(CardSuit.class))
                                .contains(CardSuit.values()[j]) ? 1 : 0;
                }
            }
        }
        int[] myHand = new int [52];
        int[] legalMoves = new int [52];
        int[][] cardsPlayed = new int [4][52];
        int[] cardPlayedOneHot = new int [52];
        for (int i = 0; i < n; i++){
            int playerId = game.getPlayers()[indicesRelativeToMe[i]].getID();
            for(int j = 0; j < 52; j++){
                Card c = Card.getFullDeck().get(j);
                if(i == 0){
                    myHand[j] = currentPlayer.getHand().contains(c) ? 1 : 0;
                    legalMoves[j] = game.getRuleSet().canPlayCard(game, currentPlayer, c) ? 1 : 0;
                    cardPlayedOneHot[j] = playedCard.equals(c) ? 1 : 0;
                }
                cardsPlayed[i][j] = game.getCardTracker()
                        .getPlayedCards()
                        .getOrDefault(playerId, Collections.emptyList())
                        .contains(c) ? 1 : 0;
            }
        }
        this.myHandVector = myHand;
        this.myLegalMoves = legalMoves;
        this.cardsPlayed = cardsPlayed;
        this.voidSuits = voidSuits;
        this.cardPlayedOneHot = cardPlayedOneHot;
    }
    private int getMyIdx(Game game){
        Player pMoving = game.getCurrentPlayerToMove();
        int myIdx = -1;
        for (int i = 0; i < game.getPlayers().length; i++) {
            if(game.getPlayers()[i].equals(pMoving)){
                myIdx = i;
                break;
            }
        }
        if(myIdx == -1){throw new IllegalStateException("Player not found");}
        else return myIdx;
    }
    public void setFinalScoreOutcomeRound(double finalScoreOutcomeRound) {
        this.finalScoreOutcomeRound = finalScoreOutcomeRound;
    }
    public void setFinalOutcomeGame(int[] finalOutcomeGame) {this.finalOutcomeGame = finalOutcomeGame;}

    public String toCSV() {
        StringBuilder sb = new StringBuilder(2048); // Pre-allocate buffer to avoid resizing

        // --- 1. METADATA ---
        sb.append(gameId).append(",");
        sb.append(roundNumber).append(",");
        sb.append(trickNumber).append(",");

        // --- 2. GAME STATE (STRATEGY) ---
        appendArray(sb, scoresGame);          // 4 ints
        appendArray(sb, scoresRelativeGame);  // 4 ints
        sb.append(pointsTillEnd).append(",");
        appendArray(sb, scoresRound);         // 4 ints

        // --- 3. GAME STATE (TACTICS) ---
        sb.append(QofSCollected ? 1 : 0).append(",");
        sb.append(heartsBroken).append(",");
        sb.append(pileSize).append(",");
        appendArray(sb, pileCardsOneHot);     // 52 ints
        appendArray(sb, shootingTheMoonPossible); // 4 ints

        // --- 4. BOARD & MEMORY ---
        appendArray(sb, myHandVector);        // 52 ints
        appendArray(sb, myLegalMoves);        // 52 ints

        // Flatten Matrix: cardsPlayed [4][52] -> 208 ints
        for (int[] playerHistory : cardsPlayed) {
            appendArray(sb, playerHistory);
        }

        // Flatten Matrix: voidSuits [4][4] -> 16 ints
        for (int[] playerVoids : voidSuits) {
            appendArray(sb, playerVoids);
        }

        // --- 5. ACTION (LABEL) ---
        appendArray(sb, cardPlayedOneHot);    // 52 ints

        // --- 6. TARGETS (LABELS) ---
        sb.append(String.format("%.4f", finalScoreOutcomeRound)); // Limit decimals
        // Note: finalOutcomeGame is an int[] array (e.g., [1, 0, 0, 0] for win?)
        // If it's null (not set yet), handle safely
        if (finalOutcomeGame != null) {
            sb.append(",");
            appendArray(sb, finalOutcomeGame);
        } else {
            sb.append(",0,0,0,0"); // Placeholder if game isn't over
        }

        return sb.toString();
    }
    public static String getCSVHeader() {
        StringBuilder sb = new StringBuilder();

        // Metadata
        sb.append("GameID,RoundNum,TrickNum,");

        // Strategy
        sb.append(getHeaderFor("Score_Abs", 4));
        sb.append(getHeaderFor("Score_Rel", 4));
        sb.append("PointsTillEnd,");
        sb.append(getHeaderFor("Score_Rnd", 4));

        // Tactics
        sb.append("QS_Danger,HeartsBroken,PileSize,");
        sb.append(getHeaderFor("Pile", 52));
        sb.append(getHeaderFor("MoonShot", 4));

        // Board
        sb.append(getHeaderFor("Hand", 52));
        sb.append(getHeaderFor("Legal", 52));

        // Matrices
        for(int i=0; i<4; i++) sb.append(getHeaderFor("Hist_P"+i, 52));
        for(int i=0; i<4; i++) sb.append(getHeaderFor("Void_P"+i, 4));

        // Action & Target
        sb.append(getHeaderFor("Action", 52));
        sb.append("Outcome_Rnd,");
        sb.append(getHeaderFor("Outcome_Game", 4));

        return sb.toString();
    }

    private static String getHeaderFor(String prefix, int size) {
        StringBuilder sb = new StringBuilder();
        for(int i=0; i<size; i++) sb.append(prefix).append("_").append(i).append(",");
        return sb.toString();
    }


    // --- Helper for arrays ---
    private void appendArray(StringBuilder sb, int[] arr) {
        for (int val : arr) {
            sb.append(val).append(",");
        }
    }

}
