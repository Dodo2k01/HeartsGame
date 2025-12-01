package app.game.MonteCarlo;

import app.game.Card;
import app.game.Game;
import app.game.Player;
import app.game.RuleSet;
import java.util.Random;

public class MonteCarloEngine {//core monte-carlo logic: evaluates each candidate move by simulating random/fake games until end of round
    private MonteCarloConfig config; //needed to know how many rollouts to run, etc
    private RuleSet ruleSet; //uses existing game rules to validate simulated moves
    private Random rng; //controls randomness in rollouts
    //METHODS TO BE IMPLEMENTED:
    public double evaluateMove(Game game, Player self, Card move){return 0;} //runs simulations for a single move and returns expected penalty score
//    private GameState cloneGame(Game Game){return null;} //creates GameState copy independent of UI or Game object
//    private void applyMove(GameState state, Player p, Card c){} //applies the chosen move to the simulation state
//    private void randomCompletion(GameState state){} //simulates rest of the round using random or heuristic policies
}
