/** Hearts game by Group 13 module declaration. */
module app {
  requires transitive javafx.controls;
  requires transitive javafx.fxml;
  requires transitive javafx.media;
  requires io.reactivex.rxjava3;

  opens app to
      javafx.fxml;
  opens app.gui to
      javafx.fxml;

  exports app;
  exports app.gui;
  exports app.game;
}
