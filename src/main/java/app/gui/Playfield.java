package app.gui;

import app.Utils;
import app.game.Card;
import app.game.GameEvent;
import app.game.players.MCTSPlayer;
import app.game.players.Player;
import app.game.players.PlayerType;
import app.game.players.UIPlayer;
import app.game.state.Game;
import app.mcts.ISMCTS;
import app.mcts.SmartMCTSPlayer;
import app.utils.Ellipse;
import app.utils.TweenService;
import java.util.*;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Point2D;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class Playfield {
  @FXML private BorderPane root;
  @FXML private Pane gamePane;
  @FXML private Button revealCardsButton;
  @FXML private Label roundMessageLabel;
  @FXML private VBox pileListContainer;

  // Scoreboard labels (matches the fx:id in FXML)
  @FXML private Label sbName1, sbScore1, sbName2, sbScore2, sbName3, sbScore3, sbName4, sbScore4;

  private int lastPlayerTurnIndex = 0;
  private boolean enableCardReveal = false;
  private Game game;
  private Map<Card, CardView> cardViews = new HashMap<>();
  private Map<Player, Label> playerLabels = new HashMap<>();
  private Player currentPlayer;

  private Thread gameThread;

  private double assignPlayerAngle(Player player) {
    double playerIndex = Arrays.asList(game.getPlayers()).indexOf(player);
    return (double) (playerIndex - this.lastPlayerTurnIndex)
            % game.getPlayers().length
            / game.getPlayers().length
            * Math.PI
            * 2
        + Math.PI / 2;
  }

  public void launchGame(int numHumans, int numAI) {
    this.enableCardReveal = numHumans > 1;
    Player[] players = new Player[numHumans + numAI];
    for (int i = 0; i < numHumans + numAI; i++) {
      players[i] =
          i < numHumans
              ? new UIPlayer(cardViews)
              : new MCTSPlayer(new ISMCTS(2000, 1.4, 8));
    }
    this.game = new Game(players);
    initScoreboard();
    this.game
        .events()
        .subscribe(
            ev -> {
              if (ev instanceof GameEvent.TrickEnded) {
                Thread.sleep(1000);
              } else if (ev instanceof GameEvent.RoundEnded) {
                Thread.sleep(1000);
              } else if (ev instanceof GameEvent.DiscardStarted) {
                // [debug] System.out.println("DiscardStarted event triggered - showing round
                // message: " + "Start of round, please select 3 cards to give to another player.");
                Platform.runLater(
                    () -> {
                      roundMessageLabel.setText(
                          "Start of round, please select 3 cards to give to another player.");
                      FadeTransition fadeIn =
                          new FadeTransition(Duration.seconds(1), roundMessageLabel);
                      fadeIn.setFromValue(0.0);
                      fadeIn.setToValue(1.0);
                      fadeIn.setOnFinished(
                          e -> {
                            PauseTransition pause = new PauseTransition(Duration.seconds(5));
                            pause.setOnFinished(
                                p -> {
                                  FadeTransition fadeOut =
                                      new FadeTransition(Duration.seconds(1), roundMessageLabel);
                                  fadeOut.setFromValue(1.0);
                                  fadeOut.setToValue(0.0);
                                  fadeOut.setOnFinished(f -> roundMessageLabel.setVisible(false));
                                  fadeOut.play();
                                });
                            pause.play();
                          });
                      roundMessageLabel.setVisible(true);
                      fadeIn.play();
                    });
                Thread.sleep(2000);
              } else if (ev instanceof GameEvent.DiscardEnded) {
                Thread.sleep(1500);
              }
            });
    this.game.events().subscribe(ev -> Platform.runLater(() -> rerender(ev)));

    root.widthProperty().addListener((obs, oldVal, newVal) -> updateHeights());
    root.heightProperty().addListener((obs, oldVal, newVal) -> updateHeights());

    gameThread = new Thread(() -> game.playGame());
    gameThread.setDaemon(true); // won’t keep the app alive after switching scenes
    gameThread.start();

    // [TEMPORARY DEBUG] Immediately show end game screen for testing
    // handleGameEnded();
  }

  private void updateHeights() {
    double cardHeight =
        Math.min(Math.floor(Math.min(root.getWidth(), root.getHeight())) * 0.2, 200);
    for (CardView cardView : cardViews.values()) {
      cardView.getImage().setFitHeight(cardHeight);
    }
  }

  private void rerender(GameEvent ev) {
    if (this.game == null) return;

    if (ev instanceof GameEvent.DeckDistributed) {
      root.getChildren().removeIf(node -> node instanceof javafx.scene.image.ImageView);
      for (Player player : game.getPlayers()) {
        for (Card card : player.getHand()) {
          CardView cardView = cardViews.computeIfAbsent(card, c -> CardView.get(c));
          cardView.setCard(null);
          root.getChildren().add(cardView.getImage());
        }
      }
      updateHeights();
    }

    // #region Card hiding and showing
    // Pardon the mess :P
    if (ev instanceof GameEvent.PlayerTurnStarted || ev instanceof GameEvent.DiscardingStarted) {
      Player player = null;
      if (ev instanceof GameEvent.PlayerTurnStarted playerTurnEvent)
        player = playerTurnEvent.player();
      else if (ev instanceof GameEvent.DiscardingStarted discardingStartedEvent)
        player = discardingStartedEvent.player();
      currentPlayer = player;
      if (player.getType() == PlayerType.HUMAN) {
        for (Player p : game.getPlayers())
          for (Card card : p.getHand())
            if (cardViews.get(card) != null) cardViews.get(card).setCard(null);
        this.lastPlayerTurnIndex = Arrays.asList(game.getPlayers()).indexOf(player);
        for (Card card : player.getHand())
          cardViews.get(card).setCard(enableCardReveal ? null : card);
        // reveal the button "Reveal Cards"
        if (enableCardReveal) {
          revealCardsButton.setVisible(true);
          revealCardsButton.setDisable(false);
        }
      }
    } else if (ev instanceof GameEvent.DiscardingStarted discardingStartedEvent) {
      currentPlayer = discardingStartedEvent.player();
    } else if (ev instanceof GameEvent.DiscardingEnded) {
      for (Player p : game.getPlayers())
        if (p.getType() == PlayerType.AI)
          for (Card card : p.getHand()) cardViews.get(card).setCard(null);
      for (Card card : game.getPlayers()[this.lastPlayerTurnIndex].getHand())
        cardViews.get(card).setCard(card);
    }
    // #endregion

    // #region Hand rendering
    for (int playerIndex = 0; playerIndex < game.getPlayers().length; playerIndex++) {
      double playerAngle = assignPlayerAngle(game.getPlayers()[playerIndex]);
      Player player = game.getPlayers()[playerIndex];
      List<Card> hand = player.getHand();

      Ellipse cardEllipse =
          new Ellipse(
              Math.abs(Math.sin(playerAngle)) * 0.3 + 0.2,
              Math.abs(Math.cos(playerAngle)) * 0.3 + 0.2,
              Math.cos(playerAngle) * 0.6 + 0.5,
              Math.sin(playerAngle) * 0.6 + 0.5);

      // Position cards
      for (int cardIndex = 0; cardIndex < hand.size(); cardIndex++) {
        double fanAngle =
            hand.size() > 1
                ? (((double) cardIndex / (hand.size() - 1) - 0.5) * hand.size() * Math.PI / 48)
                : 0;
        Point2D cardPos = cardEllipse.pointAt(playerAngle + Math.PI + fanAngle);
        CardView cardView = cardViews.get(hand.get(cardIndex));
        if (cardView == null) continue;
        double delay = 250 + cardIndex * 25;
        TweenService.moveTo(cardView.getImage(), cardPos, delay, delay);
        TweenService.rotateTo(
            cardView.getImage(), Math.toDegrees(playerAngle + fanAngle) - 90, delay, delay);
      }

      // Position player label
      Point2D labelPos = cardEllipse.pointAt(playerAngle + Math.PI);
      // Offset towards the edge of the screen
      double offsetX = -Math.sin(playerAngle) * 0.4;
      double offsetY = -Math.cos(playerAngle) * 0.4;
      labelPos = labelPos.add(offsetX, offsetY);

      Label label =
          playerLabels.computeIfAbsent(
              player,
              p -> {
                Label newLabel = new Label();
                newLabel.getStyleClass().add("player-name");
                newLabel.setMouseTransparent(true); // Allow mouse events to pass through
                gamePane.getChildren().add(newLabel);
                return newLabel;
              });

      // Set text
      String name =
          "Player " + (playerIndex + 1) + (player.getType() == PlayerType.AI ? " [AI]" : "");
      label.setText(name);

      // Apply highlight if current player
      label.getStyleClass().remove("current-player");
      if (player == currentPlayer) {
        label.getStyleClass().add("current-player");
      }

      // Set rotation and adjust position for all separate players
      double rotation = 0;
      if (Math.abs(playerAngle - Math.PI) < 0.5) { // Left player
        rotation = 90;
        labelPos = labelPos.add(0.15, -0.4);
      } else if (Math.abs(playerAngle) < 0.5
          || Math.abs(playerAngle - 2 * Math.PI) < 0.5) { // Right player
        rotation = -90;
        labelPos = labelPos.add(-0.175, 0.4);
      }
      label.setRotate(rotation);

      // Move label
      TweenService.moveTo(label, labelPos, 250, 0);

      // Ensure label is on top of cards
      label.toFront();
    }
    // #endregion

    // #region Pile rendering
    if (ev instanceof GameEvent.CardPlayed cardPlayedEvent) {
      Card card = cardPlayedEvent.card();
      CardView cardView = cardViews.get(card);
      if (cardView != null) {
        cardView.getImage().toFront();
        cardView.setCard(card);
        TweenService.moveTo(cardView.getImage(), new Point2D(0.5, 0.5), 250, 0);
        TweenService.rotateTo(cardView.getImage(), Math.random() * 45 - 22.5, 250, 0);
      }
    }
    // #endregion

    // #region Collected cards rendering
    if (ev instanceof GameEvent.TrickEnded trickEndedEvent) {
      List<Card> pileSnapshot = trickEndedEvent.pileSnapshot();
      double playerAngle = assignPlayerAngle(game.getPlayers()[trickEndedEvent.winnerIndex()]);
      pileListContainer.getChildren().clear();
      for (Card card : pileSnapshot) {
        Point2D cardPos =
            new Point2D(0.5, 0.5).add(Math.cos(playerAngle), Math.sin(playerAngle)).multiply(1.1);
        CardView cardView = cardViews.get(card);
        if (cardView == null) continue;
        double delay = new Random().nextInt(0, 250);
        double duration = 750;
        TweenService.moveTo(
            cardView.getImage(),
            cardPos,
            new Point2D(0, 0),
            new Point2D(0.5, 0.5),
            duration,
            delay);
        TweenService.rotateTo(
            cardView.getImage(), Math.toDegrees(playerAngle) - 90, duration, delay);
      }
    }
    // #endregion

    // #region Card discarded rendering
    if (ev instanceof GameEvent.CardDiscarded cardDiscardedEvent) {
      Card card = cardDiscardedEvent.card();
      CardView cardView = cardViews.get(card);
      if (cardView != null) {
        cardView.getImage().toFront();
        double playerAngle = assignPlayerAngle(cardDiscardedEvent.player());
        Point2D cardPos =
            new Point2D(Math.cos(playerAngle), Math.sin(playerAngle)).multiply(0.6).add(0.5, 0.5);
        TweenService.moveTo(cardView.getImage(), cardPos, 250, 0);
        TweenService.rotateTo(cardView.getImage(), Math.toDegrees(playerAngle) - 90, 250, 0);
      }
    }
    // #endregion

    // #region Sound effects
    if (ev instanceof GameEvent.CardPlayed) {
      String[] sounds = {"card1", "card3"};
      String soundFile = sounds[new Random().nextInt(sounds.length)];
      Utils.playSound(soundFile, 0.2);
      updatePileList();
    }
    // #endregion

    // #region Card interaction
    if (ev instanceof GameEvent.PlayerTurnStarted playerTurnStartedEvent) {
      currentPlayer = playerTurnStartedEvent.player();
      for (Card card : playerTurnStartedEvent.player().getHand()) {
        boolean canPlay =
            game.getRuleSet().canPlayCard(game, playerTurnStartedEvent.player(), card);
        cardViews.get(card).setSelectable(canPlay);
        cardViews.get(card).setDisabled(!canPlay);
      }
    } else if (ev instanceof GameEvent.CardPlayed cardPlayedEvent) {
      cardViews.get(cardPlayedEvent.card()).setSelectable(false);
      cardViews.get(cardPlayedEvent.card()).setDisabled(false);
      for (Card card : cardPlayedEvent.player().getHand()) {
        cardViews.get(card).setDisabled(false);
        cardViews.get(card).setSelectable(false);
      }
    } else if (ev instanceof GameEvent.DiscardingStarted discardingStartedEvent) {
      for (Card card : discardingStartedEvent.player().getHand()) {
        cardViews.get(card).setSelectable(true);
      }
    } else if (ev instanceof GameEvent.DiscardingEnded discardingEndedEvent) {
      for (Card card : discardingEndedEvent.player().getHand()) {
        cardViews.get(card).setSelectable(false);
      }
    }
    // #endregion

    // Update scoreboard on events that can affect points
    if (ev instanceof GameEvent.TrickEnded || ev instanceof GameEvent.RoundEnded) {
      updateScoreboard();
    } else if (ev instanceof GameEvent.GameEnded) {
      updateScoreboard();
      // Switch to end game screen
      handleGameEnded();
    }
  }

  private void initScoreboard() {
    if (game == null) return;
    Player[] ps = game.getPlayers();
    Label[] names = {sbName1, sbName2, sbName3, sbName4};
    for (int i = 0; i < names.length; i++) {
      String name;
      if (i < ps.length) {
        name = "Player " + (i + 1) + (ps[i].getType() == PlayerType.AI ? " [AI]" : "");
      } else {
        name = "—";
      }
      names[i].setText(name);
    }
    updateScoreboard(); // initial scores
  }

  private void updateScoreboard() {
    if (game == null) return;
    Player[] ps = game.getPlayers();
    Label[] scores = {sbScore1, sbScore2, sbScore3, sbScore4};
    for (int i = 0; i < scores.length; i++) {
      scores[i].setText((i < ps.length) ? "  " + String.valueOf(ps[i].getScore()) : "  —");
    }
  }

  private void updatePileList() {
    pileListContainer.getChildren().clear();
    if (game == null) return;

    List<Card> pile = this.game.getPile();

    for (int i = 0; i < pile.size(); i++) {
      String text = (i + 1) + ". " + pile.get(i).getShortName();
      Label labelCard = new Label(text);
      labelCard.setStyle(
          "-fx-text-fill: white; -fx-font-size: 11px; -fx-font-weight: bold; -fx-effect: dropshadow(one-pass-box, black, 2, 0.5, 0, 0);");
      pileListContainer.getChildren().add(labelCard);
    }
  }

  @FXML
  public void handleBackToMenu() {
    if (gameThread != null && gameThread.isAlive()) {
      game.stop();
      gameThread.interrupt();
    }

    // Swap back to the Menu scene
    javafx.stage.Stage stage = (javafx.stage.Stage) root.getScene().getWindow();
    javafx.util.Pair<javafx.scene.layout.BorderPane, app.gui.Menu> loaded =
        app.Utils.loadFXML("Menu");
    stage.setTitle("Hearts Game - Menu");
    javafx.scene.Scene scene = new javafx.scene.Scene(loaded.getKey(), 900, 700);
    scene.getStylesheets().add(getClass().getResource("/css/menu.css").toExternalForm());
    stage.setScene(scene);
  }

  @FXML
  public void handleRevealCardsButton(ActionEvent e) {
    if (!enableCardReveal) return;
    Player currentPlayer = game.getPlayers()[lastPlayerTurnIndex];
    boolean isPassing = game.isDiscardPhase();
    for (Card card : currentPlayer.getHand()) {
      CardView cardView = cardViews.get(card);
      if (cardView != null) {
        cardViews.get(card).setCard(card); // Reveal card
        if (isPassing) {
          // Passing phase: all cards selectable, none dimmed
          cardView.setSelectable(true);
          cardView.setDisabled(false);
        } else {
          // Regular play: only eligible ones selectable
          boolean canPlay = game.getRuleSet().canPlayCard(game, currentPlayer, card);
          cardView.setSelectable(canPlay);
          cardView.setDisabled(!canPlay);
        }
      }
    }
    // Disable/hide the button after use:
    revealCardsButton.setVisible(false);
    revealCardsButton.setDisable(true);
  }

  private void handleGameEnded() {
    if (gameThread != null && gameThread.isAlive()) {
      game.stop();
      gameThread.interrupt();
    }

    // Swap to the EndGame scene
    javafx.stage.Stage stage = (javafx.stage.Stage) root.getScene().getWindow();
    javafx.util.Pair<javafx.scene.layout.BorderPane, app.gui.EndGame> loaded =
        app.Utils.loadFXML("EndGame");
    stage.setTitle("Hearts Game - Game Over");
    javafx.scene.Scene scene = new javafx.scene.Scene(loaded.getKey(), 900, 700);
    scene.getStylesheets().add(getClass().getResource("/css/menu.css").toExternalForm());
    stage.setScene(scene);

    // Set the game results in the EndGame controller
    loaded.getValue().setGameResults(game.getPlayers());
  }
}
