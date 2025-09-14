/** Hearts game by Group 13 module declaration. */
module app {
  requires transitive javafx.controls;
  requires transitive javafx.fxml;

  opens app to
      javafx.fxml;

  exports app;
}
