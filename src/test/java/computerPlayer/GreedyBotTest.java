package computerPlayer;

import app.game.ComputerPlayer.GameSimulation;
import app.game.ComputerPlayer.GreedyBot;
import app.game.DemoPlayer;
import app.game.Game.Game;
import app.game.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class GreedyBotTest {
    public static void main(String[] args) {
        Player[] players = new Player[4];
        for (int j = 0; j < players.length; j++) {
            Player p;
            if (j < 4) {p = new GreedyBot();}
            else {p = new DemoPlayer();}
            players[j] = p;
        }
        Map<Player, Double> playerScore = new HashMap<>();
        for (int i = 1; i <= 100; i++) {
            GameSimulation game = new GameSimulation(players);
            game.playGame();
            if(game.getRuleSet().isGameOver(game)){
                for (Player p : players) {
                    playerScore.merge(p, (double) p.getScore(), Double :: sum);
                    p.resetScore();
                }
            }
            System.out.printf("Iteration %d\n", i);
        }
        for (var p : playerScore.keySet()) {
            double score = playerScore.get(p);
            System.out.printf("%s score: %.3f\n", p.getPlayerName(), score);
        }
    }
}
