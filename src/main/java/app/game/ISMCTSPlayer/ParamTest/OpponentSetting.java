package app.game.ISMCTSPlayer.ParamTest;

/**
 * opponent configuration for evaluation
 * RANDOM uses RandomMoveStrategy
 * RULE_BASED uses heuristic/rule-based strategy
 * ISMCTS uses another ISMCTS player with fixed baseline parameters
 */

public enum OpponentSetting {
    RANDOM,
    RULE_BASED,
    ISMCTS
}
