package app.DataCollection;

import app.game.Card;
import app.game.CardRank;
import app.game.CardSuit;
import app.game.GameState.Game;

import java.util.Arrays;
import java.util.Collections;
import java.util.Set;

public class MoveRecord {
    private final int gameId;
    private final int roundId;
    private final int trickNumber;
    // 0 - hearts is not broken, 1 - hearts is broken
    private final int heartsBroken;
    // 0 - i'm leading the trick
    // 1 - 2nd to play
    // 2 - 3rd to play
    // 3 - 4th to play
    private final int positionInTrick;
    //Is shooting the moon still possible.[Me, Left, Across, Right] 0 - not possible, 1 - possible
    private final byte[] shootingTheMoonPossible;
    // index 0 my points, idx 1 left player, idx 2 across player, idx 3 right player
    private final byte[] currentRoundPoints;
    private final byte[] myHandVector;
    // cardsPlayedVector cheatsheet
    // 0 = not played,
    // 1 = played by me,
    // 2 = played by the opponent to my left,
    // 3 = played by the player across,
    // 4 = played by the player to my right
    private final byte[] cardsPlayedVector;
    // 12 bytes (0 or 1)
    // Sequence: [Left_Clubs, Left_Diamonds, Left_Spades, Left_Hearts,
    //            Across_Clubs, Across_Diamonds, ...,
    //            Right_Clubs, ..., Right_Hearts]
    private final byte[] voidSuitsVector;

    private final byte[] cardPlayedIndex;
    //Calculated after the round ends
    private double finalScoreOutcome;

    public MoveRecord(Game game, int gameId, Card playedCard) {
        this.gameId = gameId;
        this.roundId = game.getRoundNumber();
        this.trickNumber = game.getTrickNumber();
        this.heartsBroken = game.getHeartsBroken() ? 1 : 0;
        this.positionInTrick = game.getPile().size();
        this.currentRoundPoints = new byte[game.getPlayers().length];
        for (int i = 0; i < game.getPlayers().length; i++){
            currentRoundPoints[i] = (byte) game.getPlayers()[i].getCollectedCards().stream().mapToInt(card -> game.getRuleSet().getPenalty(card)).sum();
        }
        this.shootingTheMoonPossible = new byte[game.getPlayers().length];
        for (int idx = 0; idx < currentRoundPoints.length; idx++){
            boolean playerIdxShootingTheMoon = true;
            for (int i = 0; i < currentRoundPoints.length; i++){
                if(i == idx || currentRoundPoints[i] == 0){continue;}
                else playerIdxShootingTheMoon = false;
            }
            this.shootingTheMoonPossible[idx] = playerIdxShootingTheMoon ? (byte) 1 : 0;
        }
        this.myHandVector = new byte[52];
        for (CardSuit suit : CardSuit.values()){
            for (CardRank rank : CardRank.values()){
                int idx = suit.ordinal()*CardRank.values().length+rank.ordinal();
                this.myHandVector[idx] = game.getCurrentPlayerToMove().hasCard(Card.get(suit, rank)) ? (byte) 1 : 0;
            }
        }
        this.cardsPlayedVector = new byte[52];
        for (CardSuit suit : CardSuit.values()){
            for (CardRank rank : CardRank.values()){
                int idx = suit.ordinal() * CardRank.values().length + rank.ordinal();
                int n = game.getPlayers().length;
                int meIdx = (game.getFirstPlayerOffset() + game.getPile().size())%n;
                for (int i = 0; i < 4; i++){
                    boolean playerPlayedCard = game.getCardTracker()
                            .getPlayedCards()
                            .get(game.getPlayers()[(meIdx + i)%n].getID())
                            .contains(Card.get(suit, rank));
                    this.cardsPlayedVector[idx] = playerPlayedCard ? (byte) (i+1) : 0;
                    if (playerPlayedCard){break;}
                }
            }
        }
        // 12 bytes (0 or 1)
        // Sequence: [Left_Hearts, Left_Diamonds, Left_Clubs, Left_Spades,
        //            Across_Hearts, Across_Diamonds, Across_Clubs, Across_Spades,
        //            Right_Hearts, Right_Diamonds, Right_Clubs, Right_Spades]
        this.voidSuitsVector = new byte[CardSuit.values().length*(game.getPlayers().length-1)];
        for (int i = 1; i < game.getPlayers().length; i++){
            int meIdx = (game.getFirstPlayerOffset() + game.getPile().size())%game.getPlayers().length;
            int opponentIdx = (meIdx + i) % game.getPlayers().length;
            Set<CardSuit> voidSuits = game.getCardTracker().getVoidSuits().getOrDefault(game.getPlayers()[opponentIdx].getID(), Collections.emptySet());
            for (CardSuit suit : CardSuit.values()){
                this.voidSuitsVector[(i-1)*(CardSuit.values().length)+suit.ordinal()] = voidSuits.contains(suit) ? (byte) 1 : 0;
            }
        }
        this.cardPlayedIndex = new byte[52];
        for (CardSuit suit : CardSuit.values()){
            for (CardRank rank : CardRank.values()){
                Arrays.fill(this.cardPlayedIndex, (Card.get(suit, rank)).equals(playedCard) ? (byte) 1 : 0);
            }
        }
    }

    public void setFinalScoreOutcome(double finalScoreOutcome) {
        this.finalScoreOutcome = finalScoreOutcome;
    }
}
