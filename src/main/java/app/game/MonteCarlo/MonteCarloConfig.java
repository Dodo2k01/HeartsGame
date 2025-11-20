package app.game.MonteCarlo;

import java.io.File;

public class MonteCarloConfig {//reads monte-carlo parameters from a json/properties file; allows tuning AI without touching the source code
    int simulationsPerMove; //how many simulations to run per candidate move; higher = stronger AI
    int maxrolloutDepth; //maximum number of simulated turns before stopping
    boolean userHeuristicInRollout; //whether to use simple heuristic instead of pure random play during simulation
    boolean useOpponentModel; //whether to incorporate void suit knowledge into determinization
    double explorationConstant; //UCT exploration constant
    //METHODS TO BE IMPLEMENTED:
    public static MonteCarloConfig load(String path){return load(path);} //reads config file and creates config object
}
