package app.game;

import app.ml.TreeSearchable;
import java.util.Collections;
import java.util.List;

public class GameTreeSearchable implements TreeSearchable<Game, Card> {

  private Game game;
  private String targetPlayer;

  public GameTreeSearchable(Game game, Player player) {
    this.game = game.clone();
    this.targetPlayer = player.getPlayerName();
  }

  @Override
  public Game getRoot() {
    return this.game;
  }

  @Override
  public List<Card> getChildren(Game node) {
    return Collections.emptyList();
  }

  @Override
  public Game explore(Card card) {
    return null;
  }

  @Override
  public double getScore(Game node) {
    return 0;
  }
}
