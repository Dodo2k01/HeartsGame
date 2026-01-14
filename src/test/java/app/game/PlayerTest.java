package app.game;

import static org.junit.jupiter.api.Assertions.*;

import app.game.GameState.Game;
import app.game.players.Player;
import app.game.players.PlayerType;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;

class PlayerTest {

  // Helper class to create concrete Player instances for testing
  private static class TestPlayer extends Player {
    private Card cardToPlay;

    public TestPlayer(PlayerType type) {
      super(type);
    }

    public void setCardToPlay(Card card) {
      this.cardToPlay = card;
    }

    @Override
    public Card playTurn(Game game) {
      return cardToPlay;
    }
  }

  @Test
  void testConstructorHuman() {
    TestPlayer player = new TestPlayer(PlayerType.HUMAN);
    assertEquals(PlayerType.HUMAN, player.getType());
    assertNotNull(player.getHand());
    assertTrue(player.getHand().isEmpty());
  }

  @Test
  void testConstructorAI() {
    TestPlayer player = new TestPlayer(PlayerType.AI);
    assertEquals(PlayerType.AI, player.getType());
    assertNotNull(player.getHand());
    assertTrue(player.getHand().isEmpty());
  }

  @Test
  void testGetType() {
    TestPlayer humanPlayer = new TestPlayer(PlayerType.HUMAN);
    TestPlayer aiPlayer = new TestPlayer(PlayerType.AI);

    assertEquals(PlayerType.HUMAN, humanPlayer.getType());
    assertEquals(PlayerType.AI, aiPlayer.getType());
  }

  @Test
  void testGetHandEmpty() {
    TestPlayer player = new TestPlayer(PlayerType.HUMAN);
    ArrayList<Card> hand = player.getHand();
    assertNotNull(hand);
    assertTrue(hand.isEmpty());
  }

  @Test
  void testAddCard() {
    TestPlayer player = new TestPlayer(PlayerType.HUMAN);
    Card card = Card.get(CardSuit.HEARTS, CardRank.ACE);

    player.addCard(card);

    assertEquals(1, player.getHand().size());
    assertTrue(player.getHand().contains(card));
    assertTrue(player.hasCard(card));
  }

  @Test
  void testAddMultipleCards() {
    TestPlayer player = new TestPlayer(PlayerType.HUMAN);
    Card card1 = Card.get(CardSuit.HEARTS, CardRank.ACE);
    Card card2 = Card.get(CardSuit.SPADES, CardRank.KING);
    Card card3 = Card.get(CardSuit.DIAMONDS, CardRank.QUEEN);

    player.addCard(card1);
    player.addCard(card2);
    player.addCard(card3);

    assertEquals(3, player.getHand().size());
    assertTrue(player.hasCard(card1));
    assertTrue(player.hasCard(card2));
    assertTrue(player.hasCard(card3));
  }

  @Test
  void testAddCards() {
    TestPlayer player = new TestPlayer(PlayerType.HUMAN);
    ArrayList<Card> cards = new ArrayList<>();
    cards.add(Card.get(CardSuit.HEARTS, CardRank.TWO));
    cards.add(Card.get(CardSuit.CLUBS, CardRank.FIVE));
    cards.add(Card.get(CardSuit.DIAMONDS, CardRank.TEN));

    player.addCards(cards);

    assertEquals(3, player.getHand().size());
    for (Card card : cards) {
      assertTrue(player.hasCard(card));
    }
  }

  @Test
  void testRemoveCard() {
    TestPlayer player = new TestPlayer(PlayerType.HUMAN);
    Card card = Card.get(CardSuit.SPADES, CardRank.JACK);

    player.addCard(card);
    assertTrue(player.hasCard(card));

    player.removeCard(card);
    assertFalse(player.hasCard(card));
    assertTrue(player.getHand().isEmpty());
  }

  @Test
  void testRemoveCardNotInHand() {
    TestPlayer player = new TestPlayer(PlayerType.HUMAN);
    Card card = Card.get(CardSuit.HEARTS, CardRank.SEVEN);

    // removeCard doesn't throw exception, it just doesn't remove anything
    // This should not throw an exception
    assertDoesNotThrow(() -> player.removeCard(card));

    // Hand should still be empty
    assertTrue(player.getHand().isEmpty());
    assertFalse(player.hasCard(card));
  }

  @Test
  void testHasCard() {
    TestPlayer player = new TestPlayer(PlayerType.HUMAN);
    Card card1 = Card.get(CardSuit.HEARTS, CardRank.NINE);
    Card card2 = Card.get(CardSuit.CLUBS, CardRank.FOUR);

    assertFalse(player.hasCard(card1));
    assertFalse(player.hasCard(card2));

    player.addCard(card1);
    assertTrue(player.hasCard(card1));
    assertFalse(player.hasCard(card2));

    player.addCard(card2);
    assertTrue(player.hasCard(card1));
    assertTrue(player.hasCard(card2));
  }

  @Test
  void testGivePenaltyPositive() {
    TestPlayer player = new TestPlayer(PlayerType.HUMAN);

    player.givePenalty(5);
    // Note: We can't directly test score as it's private, but we can test the behavior
    // The givePenalty method should work without throwing exceptions
    assertDoesNotThrow(() -> player.givePenalty(3));
  }

  @Test
  void testGivePenaltyNegative() {
    TestPlayer player = new TestPlayer(PlayerType.HUMAN);

    // Giving a negative penalty should not cause issues (Math.max ensures score >= 0)
    assertDoesNotThrow(() -> player.givePenalty(-5));
  }

  @Test
  void testResetScore() {
    TestPlayer player = new TestPlayer(PlayerType.HUMAN);

    player.givePenalty(10);
    player.resetScore();
    // The method should execute without throwing exceptions
    assertDoesNotThrow(() -> player.resetScore());
  }

  @Test
  void testPlayTurnAbstract() {
    TestPlayer player = new TestPlayer(PlayerType.HUMAN);
    Card card = Card.get(CardSuit.DIAMONDS, CardRank.ACE);
    player.setCardToPlay(card);

    // Create a minimal game for testing
    Player[] players = {player, new TestPlayer(PlayerType.AI)};
    Game game = new Game(players);

    Card playedCard = player.playTurn(game);
    assertEquals(card, playedCard);
  }

  @Test
  void testGetScoreInitial() {
    TestPlayer player = new TestPlayer(PlayerType.HUMAN);
    assertEquals(0, player.getScore());
  }

  @Test
  void testGetScoreAfterPenalty() {
    TestPlayer player = new TestPlayer(PlayerType.HUMAN);

    player.givePenalty(10);
    assertEquals(10, player.getScore());

    player.givePenalty(5);
    assertEquals(15, player.getScore());
  }

  @Test
  void testGetScoreAfterReset() {
    TestPlayer player = new TestPlayer(PlayerType.HUMAN);

    player.givePenalty(25);
    assertEquals(25, player.getScore());

    player.resetScore();
    assertEquals(0, player.getScore());
  }

  @Test
  void testGetScoreNegativePenalty() {
    TestPlayer player = new TestPlayer(PlayerType.HUMAN);

    // Give positive penalty first
    player.givePenalty(10);
    assertEquals(10, player.getScore());

    // Try to give negative penalty - Math.max(0, 10 + (-5)) = Math.max(0, 5) = 5
    player.givePenalty(-5);
    assertEquals(5, player.getScore());
  }

  @Test
  void testRemoveCardActualRemoval() {
    TestPlayer player = new TestPlayer(PlayerType.HUMAN);
    Card card1 = Card.get(CardSuit.HEARTS, CardRank.ACE);
    Card card2 = Card.get(CardSuit.SPADES, CardRank.KING);
    Card card3 = Card.get(CardSuit.DIAMONDS, CardRank.QUEEN);

    player.addCard(card1);
    player.addCard(card2);
    player.addCard(card3);
    assertEquals(3, player.getHand().size());

    // Remove middle card
    player.removeCard(card2);
    assertEquals(2, player.getHand().size());
    assertTrue(player.hasCard(card1));
    assertFalse(player.hasCard(card2));
    assertTrue(player.hasCard(card3));
  }
}
