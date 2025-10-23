package app.GUI;

import app.Utils;
import app.game.Card;
import app.game.Game;
import app.game.GameEvent;
import app.game.Player;
import app.game.PlayerType;
import app.utils.Ellipse;
import app.utils.TweenService;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Point2D;
import javafx.scene.layout.BorderPane;

class DemoPlayer extends Player {
  public DemoPlayer(PlayerType type) {
    super(type);
  }

  @Override
  public Card playTurn(Game game) {
    for (Card card : getHand()) {
      if (game.getRuleSet().canPlayCard(game, this, card) || game.isDiscardPhase()) {
        try {
          Thread.sleep(game.isDiscardPhase() ? 250 : new Random().nextInt(1500, 2000));
        } catch (InterruptedException e) {
          throw new RuntimeException(e);
        }
        return card;
      }
    }
    return null;
  }
}

public class Playfield {
  @FXML private BorderPane root;

  // Scoreboard labels (matches the fx:id in FXML)
  // @FXML private javafx.scene.control.Label p0Name, p1Name, p2Name, p3Name;
  // @FXML private javafx.scene.control.Label p0Score, p1Score, p2Score, p3Score;

  private int lastPlayerTurnIndex = 0;
  private Game game;
  private Map<Card, CardView> cardViews = new HashMap<>();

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
    DemoPlayer[] players = new DemoPlayer[numHumans + numAI];
    for (int i = 0; i < numHumans + numAI; i++) {
      players[i] = new DemoPlayer(i < numHumans ? PlayerType.HUMAN : PlayerType.AI);
    }
    this.game = new Game(players);
    this.game
        .events()
        .subscribe(
            ev -> {
              if (ev instanceof GameEvent.TrickEnded) {
                Thread.sleep(1000);
              } else if (ev instanceof GameEvent.RoundEnded) {
                Thread.sleep(1000);
              } else if (ev instanceof GameEvent.DiscardStarted) {
                Thread.sleep(2000);
              } else if (ev instanceof GameEvent.DiscardEnded) {
                Thread.sleep(1500);
              }
            });
    this.game.events().subscribe(ev -> Platform.runLater(() -> rerender(ev)));
    // this.game.distributeDeck();

    root.widthProperty().addListener((obs, oldVal, newVal) -> updateHeights());
    root.heightProperty().addListener((obs, oldVal, newVal) -> updateHeights());

    System.out.println("[DEBUG] Starting game thread...");
    gameThread = new Thread(() -> game.playGame());
    gameThread.setDaemon(true); // won’t keep the app alive after switching scenes
    gameThread.start();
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
      for (Player player : game.getPlayers()) {
        for (Card card : player.getHand()) {
          CardView cardView = cardViews.computeIfAbsent(card, c -> CardView.get(c));
          root.getChildren().add(cardView.getImage());
          cardView
              .getImage()
              .setOnMouseClicked(
                  event -> {
                    String location = "";
                    Player cardPlayer = null;

                    // Check if card is in pile
                    if (game.getPile().contains(card)) {
                      location = "Pile";
                    } else {
                      // Check which player's hand or collected cards
                      for (Player p : game.getPlayers()) {
                        if (p.getHand().contains(card)) {
                          location = "Hand";
                          cardPlayer = p;
                          break;
                        } else if (p.getCollectedCards().contains(card)) {
                          location = "Collected";
                          cardPlayer = p;
                          break;
                        }
                      }
                    }

                    String playerInfo =
                        (cardPlayer != null)
                            ? ", Player: "
                                + cardPlayer.getPlayerName()
                                + " (Type: "
                                + cardPlayer.getType().name()
                                + ")"
                            : "";
                    String handSize =
                        (cardPlayer != null) ? ", Hand size: " + cardPlayer.getHand().size() : "";

                    System.out.println(
                        "[DEBUG] Card clicked: "
                            + card.toString()
                            + " (Location: "
                            + location
                            + ")"
                            + playerInfo
                            + handSize);
                  });
        }
      }
      updateHeights();
      /* // Update scoreboard on events that can affect points
      if (ev instanceof GameEvent.TrickEnded
          || ev instanceof GameEvent.RoundEnded
          || ev instanceof GameEvent.GameEnded) {
        updateScoreboard();
      } */
    }

    // #region Hand rendering
    if (ev instanceof GameEvent.PlayerTurnStarted playerTurnEvent) {
      if (playerTurnEvent.player().getType() == PlayerType.HUMAN)
        this.lastPlayerTurnIndex = playerTurnEvent.offset();
    }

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
    }
    // #endregion

    // #region Pile rendering
    if (ev instanceof GameEvent.CardPlayed cardPlayedEvent) {
      Card card = cardPlayedEvent.card();
      CardView cardView = cardViews.get(card);
      if (cardView != null) {
        root.getChildren().remove(cardView.getImage());
        root.getChildren().add(cardView.getImage());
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
        root.getChildren().remove(cardView.getImage());
        root.getChildren().add(cardView.getImage());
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
    }
    // #endregion

    // #region Card interaction
    if (ev instanceof GameEvent.PlayerTurnStarted playerTurnStartedEvent) {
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
    }
    // #endregion
  }

  /*
   private void initScoreboard() {
      Player[] ps = game.getPlayers();
      javafx.scene.control.Label[] names = {p0Name, p1Name, p2Name, p3Name};
      for (int i = 0; i < names.length; i++) {
        String label;
        if (i < ps.length) {
          String n = ps[i].getPlayerName();
          if (n == null || n.isBlank()) {
            // fallback naming based on type if no name set
            label = (ps[i].getType() == PlayerType.AI) ? "CPU " + (i + 1) : "Player " + (i + 1);
          } else {
            label = n;
          }
        } else {
          label = "—";
        }
        names[i].setText(label);
      }
      updateScoreboard(); // initial scores
    }

    private void updateScoreboard() {
      if (game == null) return;
      Player[] ps = game.getPlayers();
      javafx.scene.control.Label[] scores = {p0Score, p1Score, p2Score, p3Score};
      for (int i = 0; i < scores.length; i++) {
        scores[i].setText((i < ps.length) ? String.valueOf(ps[i].getScore()) : "—");
      }
    }
  */
  @FXML
  public void handleBackToMenu() {
    if (gameThread != null && gameThread.isAlive()) {
      game.stop();
      gameThread.interrupt();
    }

    // Swap back to the Menu scene
    javafx.stage.Stage stage = (javafx.stage.Stage) root.getScene().getWindow();
    javafx.util.Pair<javafx.scene.layout.BorderPane, app.GUI.Menu> loaded =
        app.Utils.loadFXML("Menu");
    stage.setTitle("Hearts Game - Menu");
    stage.setScene(new javafx.scene.Scene(loaded.getKey(), 900, 700));
  }
}
