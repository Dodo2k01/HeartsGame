module app {
  requires transitive javafx.controls;
  requires transitive javafx.fxml;

  opens app to
      javafx.fxml;

  exports app;
}
