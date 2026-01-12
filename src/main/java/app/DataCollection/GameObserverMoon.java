package app.DataCollection;

import app.game.Card;
import app.game.GameEvent;
import app.game.GameState.Game;
import app.game.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GameObserverMoon implements ObserverML {
private final List<MoonHandRecord> buffer = new ArrayList<>();
private MoonHandRecord currentPendingRecord = null;

@Override
public void observe(Game game){
    game.events().subscribe(event -> {
        if(event instanceof GameEvent.DiscardStarted){
            System.out.println("Discard started");
            currentPendingRecord = new MoonHandRecord();
            currentPendingRecord.setPlayersHandsPreDiscard(codeHandsOneHot(game));
        }
        if(event instanceof GameEvent.DiscardEnded){
            System.out.println("Discard ended");
            currentPendingRecord.setPlayersHandsPostDiscard(codeHandsOneHot(game));
            currentPendingRecord.setDiscardedCards(codeDiscardsOneHot(game));
        }
        if(event instanceof GameEvent.RoundEnded){
            System.out.println("Round ended");
            int[] moonSuccessful = new int[game.getPlayers().length];
            for(int i = 0; i < moonSuccessful.length; i++){
                Player player = game.getPlayers()[i];
                if(game.getRuleSet().sumPenalties(player) == 26) {
                    moonSuccessful[i] = 1;
                    break;
                }
            }

            currentPendingRecord.setSuccessfulMoonAttempt(moonSuccessful);
            System.out.println(currentPendingRecord.toCSV());
            buffer.add(currentPendingRecord);
            System.out.println("DEBUG: Flushing " + buffer.size() + " records to disk.");
            currentPendingRecord = null;
        }
        if(event instanceof GameEvent.GameEnded){
            System.out.println("Game ended");
            System.out.println(buffer.size() + " records written to disk.");
            TrainingDataWriter.writeBatch(buffer);
            buffer.clear();
        }
    });
}

    private int[][] codeHandsOneHot(Game game) {
        int[][] hands = new int[game.getPlayers().length][Card.getFullDeck().size()];
        for (int i = 0; i < game.getPlayers().length; i++) {
            Set<Card> hand = new HashSet<>(game.getPlayers()[i].getHand());
            for (int j = 0; j < Card.getFullDeck().size(); j++) {
                hands[i][j] = hand.contains(Card.getByIndex(j)) ? 1 : 0;
            }
        }
        return hands;
    }
    private int[][] codeDiscardsOneHot(Game game) {
    int[][] discards = new int[game.getPlayers().length][Card.getFullDeck().size()];
    for (int i = 0; i < game.getPlayers().length; i++) {
        Set<Card> discardsPlayer = new HashSet<>(game.getCardTracker().getDiscardedCards().get(game.getPlayers()[i].getID()));
        for (int j = 0; j < Card.getFullDeck().size(); j++) {
            discards[i][j] = discardsPlayer.contains(Card.getByIndex(j)) ? 1 : 0;
        }
    }
    return discards;
    }

}
