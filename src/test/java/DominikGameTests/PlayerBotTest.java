package DominikGameTests;

import app.game.ComputerPlayer.PlayerFactory;
import app.game.ComputerPlayer.RandomPlayer;
import app.game.GameSimulation;
import app.game.ComputerPlayer.GreedyBot;
import app.game.ComputerPlayer.MCTSPlayer;
import app.game.Player;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

public class PlayerBotTest {
    private PlayerFactory playerFactory;

    public PlayerBotTest(PlayerFactory playerFactory) {
        this.playerFactory = playerFactory;
    }

    public void test(int numberGames, PlayerFactory playerFactory) {
        //Comparing vs random player
        Player[] players = new Player[4];
        for (int j = 0; j < players.length; j++) {
            if (j<1) players[j] = this.playerFactory.createPlayer();
            else players[j] = playerFactory.createPlayer();
        }

        Map<Player, Integer> playersScoresRandom = new HashMap<>();
        Map<Player, Integer> gamesWonRandom = new HashMap<>();

        for (int i = 0; i < numberGames; i++) {
            System.out.println("Game #" + i + " started");
            LocalDateTime startTime = LocalDateTime.now();
            GameSimulation gs = new GameSimulation(players);
            gs.playGame();
            if(gs.getRuleSet().isGameOver(gs)){
                Player winner = Arrays.stream(players).min(Comparator.comparingInt(Player::getScore)).get();
                for (Player player : players) {
                    playersScoresRandom.merge(player, player.getScore(), Integer::sum);
                    if(player.equals(winner)){
                        gamesWonRandom.merge(player, 1, Integer::sum);
                    }
                    else gamesWonRandom.merge(player, 0, Integer::sum);
                    player.resetScore();
                }
            }
            LocalDateTime endTime = LocalDateTime.now();
            long diff = ChronoUnit.SECONDS.between(startTime, endTime);
            System.out.println("Game #" + i + " ended. This took (seconds): " + diff);
        }

        for (int i = 0; i < players.length; i++) {
            Player player = players[i];
            System.out.println(player.getPlayerName() + " " + player.getClass().getSimpleName() + " score: " + playersScoresRandom.get(player));
            System.out.println("Wins proportion: " + (double) gamesWonRandom.get(player)/numberGames);
        }
    }



    public static void main(String[] args) {
        PlayerBotTest testRandom = new PlayerBotTest(MCTSPlayer::new);
        testRandom.test(10, GreedyBot::new);
    }
}
