package app.game.MonteCarloNathaniel;

import app.game.Card;
import app.game.GameState.Game;
import app.game.Player;
import app.game.RuleSet;
import java.util.Random;

public
class MonteCarloEngine { // core monte-carlo logic: evaluates each candidate move by simulating
    // random/fake games until end of round
    private MonteCarloConfig config; // needed to know how many rollouts to run, etc
    private RuleSet ruleSet; // uses existing game rules to validate simulated moves
    private Random rng; // controls randomness in rollouts

    public MonteCarloEngine(MonteCarloConfig config, RuleSet ruleSet, Random rng) {
        // fall back to sane defaults so the AI never crashes because of null config/ruleSet/rng
        this.config = (config != null) ? config : MonteCarloConfig.load(null);
        this.ruleSet = ruleSet;
        this.rng = (rng != null) ? rng : new Random();
    }
    // METHODS TO BE IMPLEMENTED:
    public double evaluateMove(Game game, Player self, Card move) {
        // this is just to ensure we always have a config
        if (this.config == null) {
            this.config = MonteCarloConfig.load(null);
        }
        if (this.ruleSet == null && game != null) {
            this.ruleSet = game.getRuleSet();
        }

        int simulations = Math.max(1, this.config.simulationsPerMove);
        double total = 0.0;

        // very simple "rollout":
        // for now we just use the static card penalty, but we keep the Monte-Carlo structure,
        // so it’s easy to plug in real rollouts later.
        for (int i = 0; i < simulations; i++) {
            int penalty = 0;
            if (this.ruleSet != null) {
                penalty = this.ruleSet.getPenalty(move);
            }
            total += penalty;
        }

        return total / simulations;
    } // runs simulations for a single move and returns expected penalty score

    private GameState cloneGame(Game Game) {
        // TODO: Deep-copy the visible part of the Game into a GameState object
        // This method is not used in the basic implementation yet
        return null;
    } // creates GameState copy independent of UI or Game object

    private void applyMove(
            GameState state, Player p, Card c) {} // TODO: apply the chosen(single) move to the simulation state

    private void randomCompletion(
            GameState state) {} // TODO: simulate the rest of the round using random or heuristic policies
}
