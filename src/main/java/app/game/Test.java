package app.game;

import app.game.players.GreedyPlayer;
import app.game.players.MCTSPlayer;

public class Test {
  public static void main(String[] args) {
    Game game =
        new Game(
            new Player[] {
              new GreedyPlayer(), new GreedyPlayer(), new GreedyPlayer(), new MCTSPlayer()
            });
    game.playGame();
  }
}
