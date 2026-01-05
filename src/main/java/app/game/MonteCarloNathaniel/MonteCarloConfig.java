package app.game.MonteCarloNathaniel;

public
class MonteCarloConfig { // reads monte-carlo parameters from a json/properties file; allows tuning
    // AI without touching the source code
    int simulationsPerMove; // how many simulations to run per candidate move; higher = stronger AI
    int maxrolloutDepth; // maximum number of simulated turns before stopping
    boolean
            userHeuristicInRollout; // whether to use simple heuristic instead of pure random play during
    // simulation
    boolean useOpponentModel; // whether to incorporate void suit knowledge into determinization
    double explorationConstant; // UCT exploration constant

    // METHODS TO BE IMPLEMENTED:
    public static MonteCarloConfig load(String path) {
        // For now we ignore the path and just return a config with some reasonable defaults
        // This keeps the AI working without needing a real config file yet
        MonteCarloConfig cfg = new MonteCarloConfig();
        cfg.simulationsPerMove = 100;
        cfg.maxrolloutDepth = 52;
        cfg.userHeuristicInRollout = false;
        cfg.useOpponentModel = false;
        cfg.explorationConstant = Math.sqrt(2.0);
        return cfg;
    } // reads config file and creates config object
}
