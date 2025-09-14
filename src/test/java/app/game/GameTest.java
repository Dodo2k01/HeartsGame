package app.game;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import org.junit.jupiter.api.Test;

class GameTest {

  // Helper class to create concrete Player instances for testing
  private static class TestPlayer extends Player {
    public TestPlayer(PlayerType type) {
      super(type);
    }

    @Override
    public Card playTurn(Game game) {
      // Return the first card in hand for testing
      return getHand().isEmpty() ? null : getHand().get(0);
    }
  }

  @Test
  void testConstructorValidPlayers() {
    Player[] players = {new TestPlayer(PlayerType.HUMAN), new TestPlayer(PlayerType.AI)};
    Game game = new Game(players);
    assertNotNull(game);
    assertEquals(2, game.getPlayers().length);
  }

  @Test
  void testConstructorMultiplePlayers() {
    Player[] players = {
      new TestPlayer(PlayerType.HUMAN),
      new TestPlayer(PlayerType.AI),
      new TestPlayer(PlayerType.AI),
      new TestPlayer(PlayerType.HUMAN)
    };
    Game game = new Game(players);
    assertEquals(4, game.getPlayers().length);
  }

  @Test
  void testConstructorTooFewPlayers() {
    Player[] players = {new TestPlayer(PlayerType.HUMAN)};
    Exception exception =
        assertThrows(
            IllegalArgumentException.class,
            () -> {
              new Game(players);
            });
    assertTrue(exception.getMessage().contains("There must be at least 2 players"));
  }

  @Test
  void testConstructorEmptyPlayers() {
    Player[] players = {};
    Exception exception =
        assertThrows(
            IllegalArgumentException.class,
            () -> {
              new Game(players);
            });
    assertTrue(exception.getMessage().contains("There must be at least 2 players"));
  }

  @Test
  void testGetPlayers() {
    Player[] players = {
      new TestPlayer(PlayerType.HUMAN), new TestPlayer(PlayerType.AI), new TestPlayer(PlayerType.AI)
    };
    Game game = new Game(players);
    Player[] retrievedPlayers = game.getPlayers();

    assertEquals(players.length, retrievedPlayers.length);
    assertSame(players[0], retrievedPlayers[0]);
    assertSame(players[1], retrievedPlayers[1]);
    assertSame(players[2], retrievedPlayers[2]);
  }

  @Test
  void testPlayRoundWithCards() {
    Player[] players = {new TestPlayer(PlayerType.HUMAN), new TestPlayer(PlayerType.AI)};
    Game game = new Game(players);

    // Add cards to players
    Card card1 = new Card(CardSuit.HEARTS, CardRank.ACE);
    Card card2 = new Card(CardSuit.SPADES, CardRank.KING);
    players[0].addCard(card1);
    players[1].addCard(card2);

    game.playRound();

    ArrayList<Card> pile = game.getPile();
    assertNotNull(pile);
    assertEquals(2, pile.size());
    assertTrue(pile.contains(card1));
    assertTrue(pile.contains(card2));

    // Check that cards were removed from players' hands
    assertFalse(players[0].hasCard(card1));
    assertFalse(players[1].hasCard(card2));
  }
}
