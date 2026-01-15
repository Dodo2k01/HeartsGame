package app.game;

import app.game.players.Player;

@FunctionalInterface
public interface PlayerFactory {
  Player createPlayer();
}
