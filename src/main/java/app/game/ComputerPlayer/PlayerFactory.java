package app.game.ComputerPlayer;

import app.game.Player;

@FunctionalInterface
public interface PlayerFactory {
    Player createPlayer();
}

