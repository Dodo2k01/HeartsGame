package app.game.ISMCTSPlayer;

import app.game.*;
import app.game.GameState.Game;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MCTSPlayer extends Player {

    public MCTSPlayer() {super(PlayerType.AI);}

    @Override
    public Card playTurn(Game game) {
        threadDelay(game);
        Card QofS = new Card(CardSuit.SPADES, CardRank.QUEEN);
        Card AofS = new Card(CardSuit.SPADES, CardRank.ACE);
        Card KofS = new Card(CardSuit.SPADES, CardRank.KING);
        ISMCTS ismcts = new ISMCTS();
        Card playedCard;
        if(game.isDiscardPhase()){
            //Get rid of the possibility of taking QofS, therefore discard QofS or higher Spades if exist
            for (Card c : this.getHand()) {
                if (c.equals(QofS)) return c;
            }
            for (Card c : this.getHand()) {
                if (c.equals(AofS)) return c;
            }
            for (Card c : this.getHand()) {
                if (c.equals(KofS)) return c;
            }

            //If few cards (<=3) of one suit discard suit,
            // so then bot can not follow the suit and discard penalty cards
            Map<CardSuit, Integer> suitCounts = suitCounts(this.getHand());
            int min = Collections.min(suitCounts.values());
            if(min<=3) {
                for (var c : this.getHand()) {
                    if (suitCounts.get(c.getSuit()) == min) {return c;}
                }
            }

            //Discard high hearts
            for (Card c : this.getHand()) {
                if (c.getSuit().equals(CardSuit.HEARTS)) return c;
            }
            //if no hearts just discard high cards
            for (Card c : this.getHand()) {
                return c;
            }
        }
        else{
            try{
                playedCard = ismcts.evaluate(game, this);
            }
            catch(Exception e){
                e.printStackTrace();
                throw new IllegalStateException("Failed to find the best move.", e);}
            return playedCard;
        }
        return null;
    }

    private Map<CardSuit, Integer> suitCounts(List<Card> cards) {
        Map<CardSuit, Integer> suitCounts = new HashMap<>();
        for(CardSuit s : CardSuit.values()) {
            int count = 0;
            for(Card c : cards) {
                if(c.getSuit().equals(s)) {count++;}
            }
            if (count == 0) continue;
            suitCounts.put(s, count);
        }
        return suitCounts;
    }
}
