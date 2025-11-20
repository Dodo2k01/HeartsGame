package app.game.MonteCarlo;

import app.game.Card;
import app.game.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameState implements Cloneable{//lightweight copy of game used ONLY FOR SIMULATIONS; avoids interactinv with GUI, real players, real events

    List<PlayerState> players; //simulated players with hands and taken cards
    List<Card> currentTrick; //cards currently on the table
    int trickLeaderIndex; //index of the player who started the trick
    boolean heartsBroken; //tracks when hearts become legal to lead
    int trickNumber; //simulation trick counter
    int currentPlayerIndex; //whose turn is next in the simulation
    Map<Player, List<Card>> collected; //cards collected by each simulated player

    public GameState clone(){
        try{
            GameState copy = (GameState) super.clone();
            copy.players = new ArrayList<>(this.players);
            copy.currentTrick = new ArrayList<>(this.currentTrick);
            copy.trickLeaderIndex = this.trickLeaderIndex;
            copy.heartsBroken = this.heartsBroken;
            copy.trickNumber = this.trickNumber;
            copy.currentPlayerIndex = this.currentPlayerIndex;
            copy.collected = new HashMap<>(this.collected);
            return copy;
        }
        catch(CloneNotSupportedException e){throw new RuntimeException(e);}
    }

    //METHODS TO BE IMPLEMENTED:
    List<Card> getLegalMoves(PlayerState player){return new ArrayList<>();} //computes valid actions in simulation following official rules
    boolean playCard(PlayerState player, Card card){return false;} //advances simulation by one move
    boolean isRoundOver(){return false;} //checks whether all cards are played
    int computePenalty(PlayerState player){return 0;} //computes end-of-round penalty for a player

}
