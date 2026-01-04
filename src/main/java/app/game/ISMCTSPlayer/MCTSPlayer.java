package app.game.ISMCTSPlayer;

import app.game.*;
import app.game.GameState.Game;
import app.game.ISMCTSPlayer.Strategies.RandomMoveStrategy;
import app.game.RuleBased.RuleBasedLogic;

public class MCTSPlayer extends Player {
    private final ISMCTS evaluation;

    public MCTSPlayer() {
        super(PlayerType.AI);
        this.evaluation = new ISMCTS(5000, 0.7, Runtime.getRuntime().availableProcessors(), new RandomMoveStrategy());
    }

    public MCTSPlayer(ISMCTS evaluation) {
        super(PlayerType.AI);
        this.evaluation = evaluation;
    }

    public ISMCTS getEvaluation() {
        return evaluation;
    }

    @Override
    public Card playTurn(Game game) {
//        threadDelay(game);
        Card playedCard;
        if(game.isDiscardPhase()){
            return RuleBasedLogic.chooseDiscardRuleBased(this);
        }
        else{
            try{
                playedCard = evaluation.evaluate(game, this);
            }
            catch(Exception e){
                e.printStackTrace();
                throw new IllegalStateException("Failed to find the best move.", e);
            }
            return playedCard;
        }
    }
}
