package app.game.MonteCarlo;

import app.game.Card;

import java.util.ArrayList;
import java.util.List;

public class PlayerState implements Cloneable{//represent mini_player used only in simulations; decouples monte-carlo logic from Player class

    private List<Card> hand; //cards this simulated player is holding
    private List<Card> takenCards; //cards this simulated player has won from tricks
    private int id; //index of this simulater player for referencing

    public PlayerState clone(){
        try{
            PlayerState copy = (PlayerState) super.clone();
            copy.hand = new ArrayList<>(this.hand);
            copy.takenCards = new ArrayList<>(this.takenCards);
            return copy;
        }
        catch (CloneNotSupportedException e) {throw new RuntimeException(e);}
    }

    //METHODS TO BE IMPLEMENTED:
    void removeCard(Card c){} //removes chosen card from hand
    void giveCard(Card c){} //adds card to hand

}
