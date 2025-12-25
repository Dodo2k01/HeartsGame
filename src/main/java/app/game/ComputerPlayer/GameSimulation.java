package app.game.ComputerPlayer;

import app.game.*;
import app.game.Game;

import java.util.ArrayList;

public class GameSimulation extends Game {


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

        // Players need special handling since they were already cloned above
        for (int i = 0; i < game.getPlayers().length; i++) {
            this.players[i] = game.getPlayers()[i].clone();
        }
    }

    public GameSimulation(Player[] players) {
        super(players);
    }


    @Override
    public GameSimulation clone() throws CloneNotSupportedException {
        GameSimulation copy = (GameSimulation) super.clone();
        copy.cardTracker = this.cardTracker.clone();
        copy.players = new Player[this.players.length];
        for (int i = 0; i < this.players.length; i++) {
            copy.players[i] = this.players[i].clone();
        }
        copy.pile = new ArrayList<>(this.pile);
        return copy;
    }


    //TODO implement a middle trick play

    /**
     * Does nothing. We don't want to emit game events to the GUI during a simulation.
     *
     * @param event
     */
    @Override
    protected void emitEvent(GameEvent event) {}

    /**
     * Get if a trick is already finished.
     *
     * @return boolean
     */
    public boolean isTrickFinished() {return this.players.length == this.pile.size();}

    public Player getCurrentPlayerToMove() {return this.players[(firstPlayerOffset + pile.size()) % players.length];}

    /** For GameStateBuilder to advance the game to a desired state.
     *
     * @param numCards number of cards to play in a trick and freeze the game after.
     */
    public void playPartialTrick(int numCards) {
        this.pile.clear();
        // Determine leader if it's the very first trick (2 of Clubs logic)
        if (this.trickNumber == 0) findPlayerWith2ofC();
        for (int i = 0; i < numCards; i++) {
            Player player = this.players[(this.firstPlayerOffset + i) % this.players.length];
            playCard(player);
        }
    }

    //TODO i need to rewrite this or maybe i dont even need this
    protected void finishTrick () {
        if (this.pile.isEmpty()) playTrick();
        CardSuit leadingSuit = this.pile.get(0).getSuit();
        int currentPlayerIdx = (this.firstPlayerOffset + this.pile.size()) % this.players.length;
        while (this.pile.size() < this.players.length) {
            Player player = this.players[currentPlayerIdx];
            Card playedCard = player.playTurn(this);
            player.removeCard(playedCard);
            this.pile.add(playedCard);
            this.cardTracker.updateCard(player, playedCard);
            this.cardTracker.updateVoidSuit(player, this.players, playedCard, leadingSuit);
            if (playedCard.getSuit() == CardSuit.HEARTS) {
                this.heartsBroken = true;
            }
            currentPlayerIdx = (currentPlayerIdx + 1) % this.players.length;
        }
        determineTrickWinner(leadingSuit);
    }

    /**
     * Forces the player to play a card the UCB formula for ISMCTS chooses. Updated the state of the trick.
     *
     * @param player player to move
     * @param card card to play
     */
    protected void playCard(Player player, Card card){
        if (card == null || !this.ruleSet.canPlayCard(this, player, card)) {
            throw new IllegalStateException(
                    "The player tried to play a card that they do not have or that they cannot play.");
        }
        updateTurn(player, card);
        if(isTrickFinished()) {
            determineTrickWinner(this.pile.get(0).getSuit());
            if(this.trickNumber < 13){
                this.trickNumber++;
                this.pile.clear();
            }
        }
    }


}

