package app.game.MonteCarlo;

import app.game.Card;
import app.game.Game;
import app.game.ComputerPlayer.OpponentModel;
import app.game.Player;
import app.game.PlayerType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MonteCarloAIPlayer extends Player {//AI that participates in the game; picks the best card to play by running monte-carlo simulations
    private MonteCarloConfig config; //stores turnable parameters; loaded from config file
    private OpponentModel opponentModel; //tracks void suits and played cards to estimate opponents' likely hands; used during rollouts
    private Random rng; //random number generator for sampling determinized game states and random moves
    //METHODS TO BE IMPLEMENTED:
    public MonteCarloAIPlayer() {super(PlayerType.AI);}
    @Override
    public Card playTurn(Game game) {return null;} //called by game engine; computes legal moves and runs monte-carlo evaluation for each one, then returns the best card
    private List<Card> getLegalMoves(Game game){return new ArrayList<>();} //returns only moves allowed by RuleSet.canPlayCard(...)
    private double evaluateMove(Game game, Card move){return 0;} //calls MonteCarloEngine to simulate many rollouts for that move and returns an estimated score
}
