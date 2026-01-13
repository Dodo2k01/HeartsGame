package app.DataCollection;

import app.game.Card;
import app.game.GameEvent;
import app.game.GameState.Game;
import app.game.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class GameObserver implements ObserverML {
    private final List<MoveRecord> buffer = new ArrayList<>();

    private String currentGameUUID;

    private MoveRecord currentPendingRecord = null;


    // Pass the game you want to record
    @Override
    public void observe(Game game) {
        this.currentGameUUID = UUID.randomUUID().toString();
        game.events().subscribe(event -> {
            if (event instanceof GameEvent.GameStarted) {
                this.currentGameUUID = UUID.randomUUID().toString();
            }
            if (event instanceof GameEvent.PlayerTurnStarted) {
                currentPendingRecord = new MoveRecord(game, this.currentGameUUID);
            }
            if (event instanceof GameEvent.CardPlayed e){
                currentPendingRecord.setCardPlayedOneHot(e.card());
                buffer.add(currentPendingRecord);
                currentPendingRecord = null;
            }
            if (event instanceof GameEvent.RoundEnded r){
                int[] scores = new int[game.getPlayers().length];
                for (int i = 0; i < game.getPlayers().length; i++) {
                    Player p = game.getPlayers()[i];
                    int score = 0;
                    for (Card c : p.getCollectedCards()) score += game.getRuleSet().getPenalty(c);
                    scores[i] = score;
                    if(score == 26) {
                        Arrays.fill(scores, 26);
                        scores[i] = 0;
                        break;
                    }
                }
                for (MoveRecord record : buffer) {
                    if(record.getRoundNumber() == r.roundNumber()){
                        //I need to shift the scores because MoveRecord is always
                        // saved from the perspective of the current player
                        int[] shiftedScores = new int[scores.length];
                        for (int i = 0; i < game.getPlayers().length; i++) {
                            int relativeIdx = (record.getMyAbsIdx() + i) % game.getPlayers().length;
                            shiftedScores[i] = scores[relativeIdx];
                        }
                        record.setFinalScoreOutcomeRound(shiftedScores);
                    }
                }
            }
            if (event instanceof GameEvent.GameEnded){
                int[] finalScores = new int[game.getPlayers().length];
                for (int i = 0; i < game.getPlayers().length; i++) {
                    finalScores[i] = game.getPlayers()[i].getScore();
                }
                for (MoveRecord record : buffer) {
                    int[] shiftedFinalScores = new int[finalScores.length];
                    for (int i = 0; i < game.getPlayers().length; i++) {
                        int relativeIdx = (record.getMyAbsIdx() + i) % game.getPlayers().length;
                        shiftedFinalScores[i] = finalScores[relativeIdx];
                    }
                    record.setFinalOutcomeGame(shiftedFinalScores);
                }
                TrainingDataWriter.writeBatch(buffer);
                buffer.clear();
                currentPendingRecord = null;
            }
        });
    }
}
