/** Hearts game by Group 13 module declaration. */
module app {
  requires transitive javafx.controls;
  requires transitive javafx.fxml;

  opens app to
      javafx.fxml;
  opens app.GUI to
      javafx.fxml;

  exports app;
  exports app.GUI;
  exports app.game;
}
