package DominikGameTests;

import app.game.ISMCTSPlayer.ISMCTS;
import app.game.ISMCTSPlayer.MCTSType;
import app.game.ISMCTSPlayer.Strategies.HeuristicMoveStrategy;
import app.game.PlayerFactory;
import app.game.GameState.GameSimulation;
import app.game.ISMCTSPlayer.MCTSPlayer;
import app.game.Player;
import app.game.RuleBased.RuleBasedPlayer;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

public class PlayerBotTest {
    private PlayerFactory playerFactory;
    private double bestWinRate = 0.0;

    public PlayerBotTest(PlayerFactory playerFactory) {
        this.playerFactory = playerFactory;
    }

    public void test(int numberGames, int initialPlayerFactoryPlayers, PlayerFactory opponents){
        //Comparing vs random player
        Player[] players = new Player[4];
        for (int j = 0; j < players.length; j++) {
            if (j<initialPlayerFactoryPlayers) {
                players[j] = this.playerFactory.createPlayer();
                if (players[j] instanceof MCTSPlayer) {
                    players[j].setPlayerName(players[j].getPlayerName() + " C val: " + ((MCTSPlayer) players[j]).getEvaluation().getExplorationConstant());
                }
            }
            else {
                players[j] = opponents.createPlayer();
                if (players[j] instanceof MCTSPlayer) {
                    players[j].setPlayerName(players[j].getPlayerName() + " C val: " + ((MCTSPlayer) players[j]).getEvaluation().getExplorationConstant());
                }
            }
        }

        Map<Player, Integer> playersScores = new HashMap<>();
        Map<Player, Integer> gamesWon = new HashMap<>();

        for (int i = 0; i < numberGames; i++) {
            System.out.println("Game #" + i + " started");
            LocalDateTime startTime = LocalDateTime.now();
            GameSimulation gs = new GameSimulation(players);
            gs.playGame();

            Player winner = Arrays.stream(players).min(Comparator.comparingInt(Player::getScore)).get();
            for (Player player : players) {
                playersScores.merge(player, player.getScore(), Integer::sum);
                if(player.equals(winner)){
                    gamesWon.merge(player, 1, Integer::sum);
                }
                else gamesWon.merge(player, 0, Integer::sum);
                player.resetScore();
            }
            for (int j = 0; j < players.length; j++) {
                Player player = players[j];
                System.out.println(player.getPlayerName() + " " + player.getClass().getSimpleName() + " score: " + playersScores.get(player));
                System.out.println("Wins proportion: " + (double) gamesWon.get(player)/numberGames);
            }

            LocalDateTime endTime = LocalDateTime.now();
            long diff = ChronoUnit.SECONDS.between(startTime, endTime);
            System.out.println("Game #" + i + " ended. This took (seconds): " + diff);
        }


    }

    public void test(int numberGames, PlayerFactory playerFactoryOpponents) {
        test(numberGames, 1, playerFactoryOpponents);
    }

    public double getBestWinRate() {
        return bestWinRate;
    }

    public static void main(String[] args) {
        PlayerBotTest testRandom = new PlayerBotTest(() -> new MCTSPlayer(new ISMCTS(5000, 0.6))); //Player 1 vs the rest
        testRandom.test(1, () -> new RuleBasedPlayer(0.1));
    }
}
