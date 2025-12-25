package app.game.ComputerPlayer;

import app.game.Card;
import app.game.Game;
import app.game.Player;
import app.game.PlayerType;

public class MCTSPlayer extends Player {

    public MCTSPlayer() {super(PlayerType.AI);}

    @Override
    public Card playTurn(Game game) {
        if(game.isDiscardPhase()) return getHand().get(0);
        ISMCTS ismcts = new ISMCTS();
        Card playedCard;
        try{
            playedCard = ismcts.evaluate(game, this);
        }
        catch(Exception e){
            e.printStackTrace();
            throw new IllegalStateException("Failed to find the best move.", e);}
        return playedCard;
    }
}
