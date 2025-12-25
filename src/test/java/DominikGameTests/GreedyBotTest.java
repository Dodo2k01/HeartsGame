package DominikGameTests;

import app.game.ComputerPlayer.GameSimulation;
import app.game.ComputerPlayer.GreedyBot;
import app.game.ComputerPlayer.MCTSPlayer;
import app.game.ComputerPlayer.RandomPlayer;
import app.game.Player;

import java.util.HashMap;
import java.util.Map;

public class GreedyBotTest {
    public static void main(String[] args) {
        Player[] players = new Player[4];
        for (int j = 0; j < players.length; j++) {
            Player p;
            if (j < 1) {p = new MCTSPlayer();}
            else {p = new GreedyBot();}
            players[j] = p;
        }
        Map<Player, Double> playerScore = new HashMap<>();
        for (int i = 1; i <= 100; i++) {
            GameSimulation game = new GameSimulation(players);
            game.playGame();
            if(game.getRuleSet().isGameOver(game)){
                for (Player p : players) {
                    playerScore.merge(p, (double) p.getScore(), Double::sum);
                    p.resetScore();
                }
            }
        }
        for (var p : playerScore.keySet()) {
            double score = playerScore.get(p);
            System.out.printf("%s score: %.3f\n", p.getPlayerName(), score);
        }
    }
}
