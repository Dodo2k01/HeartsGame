package DominikGameTests;

import app.game.*;
import app.game.GameState.GameSimulation;
import app.game.GameState.Game;
import app.game.RandomPlayer;

public class GameStateBuilder {
    private GameSimulation game;

    public GameStateBuilder(int numPlayers) {
        Player[] players = new Player[numPlayers];
        for (int i = 0; i < numPlayers; i++) {
            players[i] = new RandomPlayer();
        }
        try {
            game = new GameSimulation(new Game(players));
        }
        catch (Exception ignored){}
    }

    public GameSimulation getGame() {
        return game;
    }

    public void advanceToState(int numRounds, int numTricks, int numCards){
        while(game.getRoundNumber() < numRounds){
            game.playRound();
            game.applyPenaltiesResetCards();
            if(game.getRuleSet().isGameOver(game)) return;
            game.setRoundNumber(game.getRoundNumber() + 1);
        }
        if (game.getRoundNumber() == numRounds) {
            game.resetForNewRound();
            game.performDiscardPhase();
        }
        while (game.getTrickNumber() < numTricks) {
            game.playTrick();
            game.setTrickNumber(game.getTrickNumber() + 1);
            if (game.getPlayers()[0].getHand().isEmpty()) break;
        }
        if(numCards>0) this.playPartialTrick(numCards, game);
    }

    /** For GameStateBuilder to advance the game to a desired state.
     *
     * @param numCards number of cards to play in a trick and freeze the game after.
     */
    private void playPartialTrick(int numCards, Game game) {
        game.getPile().clear();
        // Determine leader if it's the very first trick (2 of Clubs logic)
        if (game.getTrickNumber() == 0) game.findPlayerWith2ofC();
        for (int i = 0; i < numCards; i++) {
            Player player = game.getPlayers()[(game.getFirstPlayerOffset() + i) % game.getPlayers().length];
            game.playCard(player);
        }
    }

}
