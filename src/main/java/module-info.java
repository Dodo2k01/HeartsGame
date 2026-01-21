/** Hearts game by Group 13 module declaration. */
module app {
  requires transitive javafx.controls;
  requires transitive javafx.fxml;
  requires transitive javafx.media;
  requires io.reactivex.rxjava3;
  requires jdk.jshell;
  requires smile.base;
  requires org.apache.commons.csv;
  requires smile.core;
  requires java.logging;

  opens app to
      javafx.fxml;
  opens app.gui to
      javafx.fxml;

  exports app;
  exports app.gui;
  exports app.game;
  exports app.mcts;
  exports app.game.state;
  exports app.mcts.strategies.move;
  exports app.mcts.strategies.reward;
  exports app.game.players;
  exports app.DataCollection;

  opens app.DataCollection to
      javafx.fxml;
}
