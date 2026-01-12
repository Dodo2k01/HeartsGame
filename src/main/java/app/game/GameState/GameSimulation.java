package app.game.GameState;

import app.game.Card;
import app.game.GameEvent;
import app.game.Player;

import java.util.ArrayList;
import java.util.List;

public class GameSimulation extends Game {

    private boolean ismcts = false;


    public GameSimulation(Game game) throws CloneNotSupportedException {
        super(game.getPlayers().clone()); // Call parent constructor with cloned players

        // Copy all Game state
        this.roundNumber = game.getRoundNumber();
        this.trickNumber = game.getTrickNumber();
        this.firstPlayerOffset = game.getFirstPlayerOffset();
        this.discardPhase = game.isDiscardPhase();
        this.heartsBroken = game.getHeartsBroken();
        this.stop = game.isStop();

        // Clone mutable objects
        this.pile = new ArrayList<>(game.getPile());
        this.cardTracker = game.getCardTracker().clone();
        this.ruleSet = game.getRuleSet();

        // Each player clone
        for (int i = 0; i < game.getPlayers().length; i++) {
            this.players[i] = game.getPlayers()[i].clone();
        }
    }

    public GameSimulation(Player[] players) {
        super(players);
    }


//    /**
//     * Does nothing. Simulation should not emit game events.
//     *
//     * @param event game event for the GUI
//     */
//    @Override
//    protected void emitEvent(GameEvent event) {}


    @Override
    public GameSimulation clone() throws CloneNotSupportedException {
        return (GameSimulation) super.clone();
    }

    /**
     * Get if a trick is already finished.
     *
     * @return boolean
     */
    public boolean isTrickFinished() {return this.players.length == this.pile.size();}

    public void setRoundNumber(int roundNumber) {this.roundNumber = roundNumber;}

    public void setTrickNumber(int trickNumber) {this.trickNumber = trickNumber;}

    public void setIsmcts(boolean ismcts) {this.ismcts = ismcts;}

    @Override
    protected void updateCardTracker(Player player, Card card) {
        if (!this.ismcts) {
            super.updateCardTracker(player, card);
        }
    }


    /**
     * Progresses the game by one card. It should only be used until the end of a round.
     * Otherwise, it throws an Illegal State Exception.
     *
     * @param player player to move
     * @param card card to play
     */
    public void playCard(Player player, Card card){
        if (card == null || !this.ruleSet.canPlayCard(this, player, card)) {
            throw new IllegalStateException(
                    "The player tried to play a card that they do not have or that they cannot play.");
        }
        updateAfterTurn(player, card);
        if(isTrickFinished()) {
            determineTrickWinner(this.pile.get(0).getSuit());
            if(this.trickNumber < 13){
                this.trickNumber++;
                this.pile.clear();
            }
        }
    }


}

