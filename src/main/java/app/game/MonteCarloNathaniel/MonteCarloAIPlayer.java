package app.game.MonteCarloNathaniel;

import app.game.Card;
//import app.game.ComputerPlayer.OpponentModel;
import app.game.GameState.Game;
import app.game.Player;
import app.game.PlayerType;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MonteCarloAIPlayer
        extends Player { // AI that participates in the game; picks the best card to play by running
    // monte-carlo simulations
    private MonteCarloConfig config; // stores turnable parameters; loaded from config file
//    private OpponentModel
//            opponentModel; // tracks void suits and played cards to estimate opponents' likely hands; used
    // during rollouts
    private Random
            rng; // random number generator for sampling determinized game states and random moves

    // METHODS TO BE IMPLEMENTED:
    public MonteCarloAIPlayer() {
        super(PlayerType.AI);
        // basic setup so the AI is usable out of the box
        this.config = MonteCarloConfig.load(null);
        this.rng = new Random();
        // opponentModel can be wired in later if needed
//        this.opponentModel = null;
    }

    @Override
    public Card playTurn(Game game) {
        // get all legal moves in the current state
        List<Card> legalMoves = getLegalMoves(game);

        if (legalMoves.isEmpty()) {
            // we are returning null here so it avoids crashes, even though it shouldn't have any crashes (safety)
            return null;
        }

        // trivial case: only one legal card, just play it
        if (legalMoves.size() == 1) {
            return legalMoves.getFirst();
        }

        MonteCarloEngine engine = new MonteCarloEngine(this.config, game.getRuleSet(), this.rng);

        Card bestMove = legalMoves.getFirst();
        double bestScore = Double.POSITIVE_INFINITY; // lower is better (fewer penalty points)

        for (Card move : legalMoves) {
            double score = evaluateMove(game, move);
            if (score < bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }

        return bestMove;
    } // called by game engine; computes legal moves and runs monte-carlo evaluation for each one

    // then returns the best card

    private List<Card> getLegalMoves(Game game) {
        List<Card> legal = new ArrayList<>();

        // Use the official rules to filter the hand
        for (Card card : this.getHand()) {
            if (game.getRuleSet().canPlayCard(game, this, card)) {
                legal.add(card);
            }
        }

        // Safety : if something goes wrong and we got no legal moves according to the rules
        // just fall back to the whole hand so the AI never crashes
        if (legal.isEmpty()) {
            legal.addAll(this.getHand());
        }

        return legal;
    } // returns only moves allowed by RuleSet.canPlayCard(...)

    private double evaluateMove(Game game, Card move) {
        MonteCarloEngine engine = new MonteCarloEngine(this.config, game.getRuleSet(), this.rng);
        return engine.evaluateMove(game, this, move);
    } // calls MonteCarloEngine to simulate many rollouts for that move and returns an estimated score
}
