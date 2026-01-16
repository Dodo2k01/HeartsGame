package app.game;

import app.game.players.Player;
import java.util.ArrayList;

@FunctionalInterface
public interface PlayerFactory {
  Player createPlayer();

  default Player createPlayer(Player src) {
    Player newPlayer = createPlayer();
    if (src != null) {
      newPlayer.setID(src.getID());
      newPlayer.setPlayerName(src.getPlayerName());
      newPlayer.setScore(src.getScore());
      newPlayer.setHand(new ArrayList<>(src.getHand()));
      newPlayer.setCollectedCards(new ArrayList<>(src.getCollectedCards()));
    }
    return newPlayer;
  }
}
