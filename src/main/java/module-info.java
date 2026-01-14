/** Hearts game by Group 13 module declaration. */
module app {
  requires transitive javafx.controls;
  requires transitive javafx.fxml;
  requires transitive javafx.media;
  requires io.reactivex.rxjava3;
  requires jdk.jshell;

  opens app to
      javafx.fxml;
  opens app.gui to
      javafx.fxml;

  exports app;
  exports app.gui;
  exports app.game;
  exports app.game.ISMCTSPlayer;
  exports app.game.GameState;
  exports app.game.ISMCTSPlayer.Strategies;
  exports app.game.RuleBased;
  exports app.DataCollection;

  opens app.DataCollection to
      javafx.fxml;
}
