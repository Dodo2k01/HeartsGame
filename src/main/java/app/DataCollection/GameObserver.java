package app.DataCollection;

import app.game.GameEvent;
import app.game.GameState.Game;
import app.game.Player;

import java.util.ArrayList;
import java.util.List;

public class GameObserver {
    private final List<MoveRecord> buffer = new ArrayList<>();

    // Pass the game you want to record
    public void observe(Game game) {
        game.events().subscribe(event -> {
            if (event instanceof GameEvent.PlayerToMove) {

            }
            if (event instanceof GameEvent.CardPlayed){

            }
        });
    }
}
