package DominikGameTests;

import app.game.*;
import app.game.ComputerPlayer.Determinize;
import app.game.ComputerPlayer.GameSimulation;
import app.game.ComputerPlayer.RandomPlayer;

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
        if(numCards>0) game.playPartialTrick(numCards);
    }
}
