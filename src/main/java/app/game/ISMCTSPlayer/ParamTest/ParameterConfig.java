package app.game.ISMCTSPlayer.ParamTest;

/**
 * single parameter configuration
 * ITER_MAX_PER_CARD controls the dynamic iteration budget: iterations = max(1000, cardsRemaining*ITER_MAX_PER_CARD)
 * EXPLORATION_CONSTANT: UCB exploration constant used during tree traversal
 */

public class ParameterConfig {

    public final int ITER_MAX_PER_CARD;
    public final double EXPLORATION_CONSTANT;

    public ParameterConfig(int iterMaxPerCard, double explorationConstant) {
        ITER_MAX_PER_CARD = iterMaxPerCard;
        EXPLORATION_CONSTANT = explorationConstant;
    }

    public String toString() {return "iterMaxPerCard = " + ITER_MAX_PER_CARD + ", explorationConstant = " + EXPLORATION_CONSTANT;}

}
