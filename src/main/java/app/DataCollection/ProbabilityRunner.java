package app.DataCollection;

import app.game.players.MCTSPlayer;
import app.game.players.Player;
import app.game.state.GameSimulation;
import app.mcts.Determinize;
import app.mcts.ISMCTS;

public class ProbabilityRunner {

    private GameSimulation gameSimulation;
    private int myIdx;
    private double threshold;
    private int numTests;
    private boolean performDiscarding;
    private double avgPenalties;
    private double moonSuccessRate;

    public ProbabilityRunner(GameSimulation gameSimulation,int myIdx, double threshold, int numTests, boolean performDiscarding) {
        this.gameSimulation = gameSimulation;
        this.myIdx = myIdx;
        this.threshold = threshold;
        this.numTests = numTests;
        this.performDiscarding = performDiscarding;
    }

    public double getAvgPenalties() {
        return avgPenalties;
    }
    public double getMoonSuccessRate() {
        return moonSuccessRate;
    }

    public void isMoonWorthy() throws CloneNotSupportedException {
        for (Player player : gameSimulation.getPlayers()) {
            if(player.getHand().size() != 13) {
                throw new CloneNotSupportedException("Cannot determinize for the evaluation of moon shooting when a player has less than 13 cards");
            }
        }
        Determinize d = new Determinize(gameSimulation, gameSimulation.getPlayers()[myIdx], "PROB");
        double successes = 0.0;
        double penaltiesTotal = 0.0;
        for (int i = 0; i < numTests; i++) {
            GameSimulation state = d.determinize(() -> new MCTSPlayer(new ISMCTS(500, 1.4, 8)));
            state.playRound(false, performDiscarding);
            for (int j = 0; j < state.getPlayers().length; j++) {
               if(j == myIdx) {
                   Player p = state.getPlayers()[j];
                   int penalties = state.getRuleSet().sumPenalties(p);
                   penaltiesTotal += penalties;
                   if(penalties == 26) successes = successes + 1.0;
               }
            }
        }
        this.moonSuccessRate = successes/numTests;
        this.avgPenalties = penaltiesTotal/numTests;
    }
}
