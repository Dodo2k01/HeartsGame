package app.game;

import app.ml.TreeSearchable;
import java.util.List;

public class GameTreeSearchable implements TreeSearchable<Game, Card> {

  private Game game;
  private String targetPlayer;

  GameTreeSearchable(Game game, Player player) {
    this.game = game.clone();
    this.targetPlayer = player.getPlayerName();
  }

  @Override
  public Game getRoot() {
    return this.game;
  }

  @Override
  public List<Card> getChildren(Game node) {
    
  }

  @Override
  public Game explore(Card card) {
    
  }

  @Override
  public double getScore(Game node) {
    return 0;
  }

}
