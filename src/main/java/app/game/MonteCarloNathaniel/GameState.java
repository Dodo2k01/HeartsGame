package app.game.MonteCarloNathaniel;

import app.game.Card;
import app.game.CardSuit;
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
            for(PlayerState ps: this.players) copy.players.add(ps.clone());
            copy.currentTrick = new ArrayList<>(this.currentTrick);
            copy.trickLeaderIndex = this.trickLeaderIndex;
            copy.heartsBroken = this.heartsBroken;
            copy.trickNumber = this.trickNumber;
            copy.currentPlayerIndex = this.currentPlayerIndex;
            copy.collected = new HashMap<>();
            for(Map.Entry<Player, List<Card>> entry: this.collected.entrySet()) copy.collected.put(entry.getKey(), new ArrayList<>(entry.getValue()));
            return copy;
        }
        catch(CloneNotSupportedException e){throw new RuntimeException(e);}
    }

    List<Card> getLegalMoves(PlayerState player){//computes valid actions in simulation following official rules

        List<Card> legal = new ArrayList<>();
        List<Card> hand = player.getHand();
        boolean isLeading = currentTrick.isEmpty();

        if(isLeading){

            if(trickNumber == 0){
                for(Card c: hand){
                    if(c.toString().equals("Two of Clubs")){
                        legal.add(c);
                        return legal;
                    }
                }
            }

            if(!heartsBroken){

                for(Card c: hand){
                    if(!c.getSuit().equals(CardSuit.HEARTS)) legal.add(c);
                }

                if(legal.isEmpty()) legal.addAll(hand);

            }
            else legal.addAll(hand);

        }
        else{

            Card leadCard = currentTrick.get(0);
            CardSuit leadSuit = leadCard.getSuit();

            for(Card c: hand){
                if(c.getSuit().equals(leadSuit)) legal.add(c);
            }

            if(legal.isEmpty()) legal.addAll(hand);

        }

        if(trickNumber == 0 && currentTrick.size() > 0){
            legal.removeIf(c -> c.getSuit().equals(CardSuit.HEARTS) || c.toString().equals("Queen of Spades"));
            if(legal.isEmpty()) legal.addAll(hand);
        }

        return legal;

    }

    boolean playCard(PlayerState player, Card card){ //advances simulation by one move

        player.removeCard(card);
        currentTrick.add(card);
        if(card.getSuit().equals(CardSuit.HEARTS)) heartsBroken = true;

        if(currentTrick.size() < players.size()){
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
            return false;
        }

        Card leadCard = currentTrick.getFirst();
        CardSuit leadSuit = leadCard.getSuit();
        int winnerIndex = trickLeaderIndex;
        Card bestCard = leadCard;

        for(int i = 1; i < players.size(); i++){

            Card c = currentTrick.get(i);
            int playerIndex = (trickLeaderIndex + i) % players.size();

            if(c.getSuit().equals(leadSuit) && c.compareTo(bestCard) > 0){
                bestCard = c;
                winnerIndex = playerIndex;
            }

        }

        List<Card> bucket = collected.get(players.get(winnerIndex));
        bucket.addAll(currentTrick);
        currentTrick.clear();
        trickNumber++;
        trickLeaderIndex = winnerIndex;
        currentPlayerIndex = winnerIndex;
        return true;

    }

    boolean isRoundOver(){//checks whether all cards are played

        for(PlayerState ps: players){
            if(!ps.getHand().isEmpty()) return false;
        }

        return true;

    }

    int computePenalty(PlayerState player){ //computes end-of-round penalty for a player

        int points = 0;

        for(Card c: player.getTakenCards()){
            if(c.getSuit().equals(CardSuit.HEARTS)) points++;
            if(c.toString().equals("Queen of Spades")) points += 13;
        }

        return points;

    }

}
