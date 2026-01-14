package app.game;

import app.game.GameState.Game;
import app.game.players.Player;
import app.game.players.TerminalPlayer;

public class TerminalGame {
  Game game;

  public TerminalGame(int numPlayers) {
    if (numPlayers > 4 || numPlayers < 2) {
      throw new IllegalArgumentException("Number of players must be between 2 and 4");
    }
    Player[] players = new Player[numPlayers];
    for (int i = 0; i < numPlayers; i++) {
      players[i] = new TerminalPlayer();
    }
    game = new Game(players);
  }

  private void play() {
    game.playGame();
  }

  public static void main(String[] args) {
    TerminalGame game = new TerminalGame(4);
    game.play();
  }
}
