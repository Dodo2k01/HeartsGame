package DominikGameTests;

import app.game.ISMCTSPlayer.ISMCTS;
import app.game.ISMCTSPlayer.MCTSPlayer;
import app.game.RuleBased.RuleBasedPlayer;

import java.util.ArrayList;
import java.util.List;

public class FineTuning {
    public static void main(String[] args) {
        List<String> resultsC = new ArrayList<>();
        int iter = 5000; //it is the number of iterations per single thread
        var playertest = new PlayerBotTest(()-> new MCTSPlayer(new ISMCTS(iter, 0.7, 8)));
        playertest.test(200, 2, ()->new MCTSPlayer(new ISMCTS(iter, 1.4, 8)));
    }
}
