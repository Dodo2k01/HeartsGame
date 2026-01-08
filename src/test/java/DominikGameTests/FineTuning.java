package DominikGameTests;

import app.game.ISMCTSPlayer.ISMCTS;
import app.game.ISMCTSPlayer.MCTSPlayer;

public class FineTuning {
    public static void main(String[] args) {
        int iterFactor = 400; //it is the number of iterations per card per single thread
        var playertest = new PlayerBotTest(()-> new MCTSPlayer(new ISMCTS(iterFactor, 1.4, 8)));
        playertest.test(200, 2, ()->new MCTSPlayer(new ISMCTS(2000, 1.4, 8)));
    }
}
