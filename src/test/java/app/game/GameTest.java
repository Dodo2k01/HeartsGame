package app.game;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import org.junit.jupiter.api.Test;

class GameTest {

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
      // If a specific card is set to play, return that; otherwise return first card in hand
      if (cardToPlay != null) {
        return cardToPlay;
      }
      return getHand().isEmpty() ? null : getHand().get(0);
    }
  }

  // Helper player that always picks a legal card to satisfy RuleSet constraints
  private static class LegalPlayer extends Player {
    public LegalPlayer(PlayerType type) {
      super(type);
    }

    @Override
    public Card playTurn(Game game) {
      // During discard phase, any card in hand can be discarded
      if (game.isDiscardPhase()) {
        return getHand().isEmpty() ? null : getHand().get(0);
      }

      RuleSet ruleSet = new RuleSet();
      for (Card c : getHand()) {
        if (ruleSet.canPlayCard(game, this, c)) {
          return c;
        }
      }
      return null;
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
    TestPlayer player1 = new TestPlayer(PlayerType.HUMAN);
    TestPlayer player2 = new TestPlayer(PlayerType.AI);

    // First round must start with two of clubs
    Card twoOfClubs = new Card(CardSuit.CLUBS, CardRank.TWO);
    Card card2 = new Card(CardSuit.SPADES, CardRank.KING);

    player1.addCard(twoOfClubs);
    player2.addCard(card2);

    Player[] players = {player1, player2};
    Game game = new Game(players);

    game.playTrick();

    ArrayList<Card> pile = game.getPile();
    assertNotNull(pile);
    assertEquals(2, pile.size());
    assertTrue(pile.contains(twoOfClubs));
    assertTrue(pile.contains(card2));

    // Check that cards were removed from players' hands
    assertFalse(player1.hasCard(twoOfClubs));
    assertFalse(player2.hasCard(card2));
  }

  @Test
  void testGetRoundNumber() {
    Player[] players = {new TestPlayer(PlayerType.HUMAN), new TestPlayer(PlayerType.AI)};
    Game game = new Game(players);
    assertEquals(0, game.getRoundNumber());
  }

  @Test
  void testHasHeartsBroken() {
    Player[] players = {new TestPlayer(PlayerType.HUMAN), new TestPlayer(PlayerType.AI)};
    Game game = new Game(players);
    assertFalse(game.hasHeartsBroken());
  }

  @Test
  void testGetPileEmpty() {
    Player[] players = {new TestPlayer(PlayerType.HUMAN), new TestPlayer(PlayerType.AI)};
    Game game = new Game(players);
    ArrayList<Card> pile = game.getPile();
    assertNotNull(pile);
    assertTrue(pile.isEmpty());
  }

  @Test
  void testPlayRoundFirstRoundTwoOfClubs() {
    TestPlayer player1 = new TestPlayer(PlayerType.HUMAN);
    TestPlayer player2 = new TestPlayer(PlayerType.AI);

    Card twoOfClubs = new Card(CardSuit.CLUBS, CardRank.TWO);
    Card otherCard = new Card(CardSuit.HEARTS, CardRank.ACE);

    player1.addCard(twoOfClubs);
    player2.addCard(otherCard);

    Player[] players = {player1, player2};
    Game game = new Game(players);

    game.playTrick();

    // Check that two of clubs was played first
    ArrayList<Card> pile = game.getPile();
    assertEquals(2, pile.size());
    assertEquals(twoOfClubs, pile.get(0)); // First card should be two of clubs
  }

  @Test
  void testPlayRoundWinnerCalculation() {
    TestPlayer player1 = new TestPlayer(PlayerType.HUMAN);
    TestPlayer player2 = new TestPlayer(PlayerType.AI);

    // Player 1 plays lower card, Player 2 plays higher card of same suit
    Card lowCard = new Card(CardSuit.SPADES, CardRank.THREE);
    Card highCard = new Card(CardSuit.SPADES, CardRank.ACE);

    player1.addCard(lowCard);
    player2.addCard(highCard);

    Player[] players = {player1, player2};
    Game game = new Game(players);

    // Skip first trick logic by setting trick number
    try {
      java.lang.reflect.Field trickNumberField = Game.class.getDeclaredField("trickNumber");
      trickNumberField.setAccessible(true);
      trickNumberField.set(game, 1);
    } catch (Exception e) {
      fail("Could not set trick number");
    }

    int player2InitialScore = player2.getScore();

    game.playTrick();

    // Player 2 should win and get no penalty (no penalty cards played)
    assertEquals(player2InitialScore, player2.getScore());
  }

  @Test
  void testPlayRoundWithPenaltyCards() {
    TestPlayer player1 = new TestPlayer(PlayerType.HUMAN);
    TestPlayer player2 = new TestPlayer(PlayerType.AI);

    // Player 1 plays lead card, Player 2 plays Queen of Spades
    Card leadCard = new Card(CardSuit.SPADES, CardRank.THREE);
    Card queenOfSpades = new Card(CardSuit.SPADES, CardRank.QUEEN);

    player1.addCard(leadCard);
    player2.addCard(queenOfSpades);

    Player[] players = {player1, player2};
    Game game = new Game(players);

    // Skip first trick logic
    try {
      java.lang.reflect.Field trickNumberField = Game.class.getDeclaredField("trickNumber");
      trickNumberField.setAccessible(true);
      trickNumberField.set(game, 1);
    } catch (Exception e) {
      fail("Could not set trick number");
    }

    int player2InitialScore = player2.getScore();

    game.playTrick();

    // Player 2 should win (higher spade) and get 13 penalty points
    // NOTE: Points are now applied at ROUND_END, so score should remain 0 here.
    assertEquals(player2InitialScore, player2.getScore());
    assertTrue(player2.getCollectedCards().contains(queenOfSpades));
  }

  @Test
  void testPlayRoundDifferentSuits() {
    TestPlayer player1 = new TestPlayer(PlayerType.HUMAN);
    TestPlayer player2 = new TestPlayer(PlayerType.AI);

    // Player 1 leads with spades, Player 2 can't follow suit
    Card leadCard = new Card(CardSuit.SPADES, CardRank.THREE);
    Card differentSuit = new Card(CardSuit.HEARTS, CardRank.ACE);

    player1.addCard(leadCard);
    player2.addCard(differentSuit);

    Player[] players = {player1, player2};
    Game game = new Game(players);

    // Skip first trick logic
    try {
      java.lang.reflect.Field trickNumberField = Game.class.getDeclaredField("trickNumber");
      trickNumberField.setAccessible(true);
      trickNumberField.set(game, 1);
    } catch (Exception e) {
      fail("Could not set trick number");
    }

    int player1InitialScore = player1.getScore();

    game.playTrick();

    // Player 1 should win (only one following suit) and get 1 penalty point (hearts)
    // NOTE: Points are now applied at ROUND_END, so score should remain 0 here.
    assertEquals(player1InitialScore, player1.getScore());
    assertTrue(player1.getCollectedCards().contains(differentSuit));
  }

  @Test
  void testPlayRoundPlayerPlaysNull() {
    TestPlayer player1 = new TestPlayer(PlayerType.HUMAN);
    TestPlayer player2 = new TestPlayer(PlayerType.AI);

    // Ensure both players have empty hands so playTurn returns null for the first player
    Player[] players = {player1, player2};
    Game game = new Game(players);

    // Should not throw exception, just end round/trick gracefully
    assertDoesNotThrow(() -> game.playTrick());
  }

  @Test
  void testPlayRoundPlayerPlaysCardTheyDontHave() {
    TestPlayer player1 = new TestPlayer(PlayerType.HUMAN);
    TestPlayer player2 = new TestPlayer(PlayerType.AI);

    // Player 1 will try to play a card they don't have
    Card cardTheyHave = new Card(CardSuit.SPADES, CardRank.ACE);
    Card cardTheyDontHave = new Card(CardSuit.HEARTS, CardRank.KING);

    player1.addCard(cardTheyHave);
    player1.setCardToPlay(cardTheyDontHave); // This should cause an exception

    player2.addCard(new Card(CardSuit.HEARTS, CardRank.TWO));

    Player[] players = {player1, player2};
    Game game = new Game(players);

    Exception exception =
        assertThrows(
            IllegalStateException.class,
            () -> {
              game.playTrick();
            });
    assertTrue(exception.getMessage().contains("tried to play a card that they do not have"));
  }

  @Test
  void testPlayGameBasic() {
    LegalPlayer player1 = new LegalPlayer(PlayerType.HUMAN);
    LegalPlayer player2 = new LegalPlayer(PlayerType.AI);

    // Give player1 enough penalty to end the game
    player1.givePenalty(100);

    Player[] players = {player1, player2};
    Game game = new Game(players);

    // playGame should complete first round and immediately exit when game is already over
    assertDoesNotThrow(() -> game.playGame());
  }

  @Test
  void testPlayGameCoversContinueBranchAndStopsOnPlayerException() {
    // Custom player that plays legally, then throws during the second round to exit the loop
    class ExplodingLegalPlayer extends LegalPlayer {
      public ExplodingLegalPlayer(PlayerType type) {
        super(type);
      }

      @Override
      public Card playTurn(Game game) {
        if (game.getRoundNumber() >= 1) {
          throw new RuntimeException("Stop game after first continue branch");
        }
        return super.playTurn(game);
      }
    }

    Player[] players = {
      new ExplodingLegalPlayer(PlayerType.HUMAN), new ExplodingLegalPlayer(PlayerType.AI)
    };
    Game game = new Game(players);

    RuntimeException ex =
        assertThrows(
            RuntimeException.class,
            () -> {
              game.playGame();
            });

    assertTrue(ex.getMessage().contains("Stop game"));
    // Verify we passed through the continue path at least once
    assertTrue(game.getRoundNumber() >= 1);
  }

  @Test
  void testPlayRoundContinuesWhenGameOverTrue() {
    // When a player already has >=100, playRound should continue past the first trick
    LegalPlayer player1 = new LegalPlayer(PlayerType.HUMAN);
    LegalPlayer player2 = new LegalPlayer(PlayerType.AI);
    player1.givePenalty(100);

    Player[] players = {player1, player2};
    Game game = new Game(players);

    // Should not throw and should increment trickNumber at least once
    assertDoesNotThrow(() -> game.playRound());
    assertTrue(game.getTrickNumber() >= 1);
  }

  @Test
  void testDistributeDeckTwoPlayers() {
    TestPlayer player1 = new TestPlayer(PlayerType.HUMAN);
    TestPlayer player2 = new TestPlayer(PlayerType.AI);

    Player[] players = {player1, player2};
    Game game = new Game(players);

    // Initially players should have no cards
    assertTrue(player1.getHand().isEmpty());
    assertTrue(player2.getHand().isEmpty());

    game.distributeDeck();

    // After distribution, each player should have cards
    assertFalse(player1.getHand().isEmpty());
    assertFalse(player2.getHand().isEmpty());

    // With 52 cards and 2 players, each should get 26 cards (52 is evenly divisible by 2)
    assertEquals(26, player1.getHand().size());
    assertEquals(26, player2.getHand().size());

    // Total cards distributed should be 52
    assertEquals(52, player1.getHand().size() + player2.getHand().size());
  }

  @Test
  void testDistributeDeckThreePlayers() {
    TestPlayer player1 = new TestPlayer(PlayerType.HUMAN);
    TestPlayer player2 = new TestPlayer(PlayerType.AI);
    TestPlayer player3 = new TestPlayer(PlayerType.AI);

    Player[] players = {player1, player2, player3};
    Game game = new Game(players);

    game.distributeDeck();

    // With 52 cards and 3 players, we need to remove 1 card (52 % 3 = 1)
    // Each player should get 17 cards (51 / 3 = 17)
    assertEquals(17, player1.getHand().size());
    assertEquals(17, player2.getHand().size());
    assertEquals(17, player3.getHand().size());

    // Total cards distributed should be 51 (one non-penalty card removed)
    assertEquals(
        51, player1.getHand().size() + player2.getHand().size() + player3.getHand().size());
  }

  @Test
  void testDistributeDeckFourPlayers() {
    TestPlayer player1 = new TestPlayer(PlayerType.HUMAN);
    TestPlayer player2 = new TestPlayer(PlayerType.AI);
    TestPlayer player3 = new TestPlayer(PlayerType.AI);
    TestPlayer player4 = new TestPlayer(PlayerType.HUMAN);

    Player[] players = {player1, player2, player3, player4};
    Game game = new Game(players);

    game.distributeDeck();

    // With 52 cards and 4 players, each should get 13 cards (52 is evenly divisible by 4)
    assertEquals(13, player1.getHand().size());
    assertEquals(13, player2.getHand().size());
    assertEquals(13, player3.getHand().size());
    assertEquals(13, player4.getHand().size());

    // Total cards distributed should be 52
    assertEquals(
        52,
        player1.getHand().size()
            + player2.getHand().size()
            + player3.getHand().size()
            + player4.getHand().size());
  }

  @Test
  void testDistributeDeckAllCardsUnique() {
    TestPlayer player1 = new TestPlayer(PlayerType.HUMAN);
    TestPlayer player2 = new TestPlayer(PlayerType.AI);

    Player[] players = {player1, player2};
    Game game = new Game(players);

    game.distributeDeck();

    // Collect all distributed cards
    ArrayList<Card> allCards = new ArrayList<>();
    allCards.addAll(player1.getHand());
    allCards.addAll(player2.getHand());

    // Check that all cards are unique (no duplicates)
    for (int i = 0; i < allCards.size(); i++) {
      for (int j = i + 1; j < allCards.size(); j++) {
        assertNotEquals(
            allCards.get(i), allCards.get(j), "Found duplicate card: " + allCards.get(i));
      }
    }
  }

  @Test
  void testDistributeDeckShuffleEffect() {
    TestPlayer player1 = new TestPlayer(PlayerType.HUMAN);
    TestPlayer player2 = new TestPlayer(PlayerType.AI);

    Player[] players = {player1, player2};
    Game game1 = new Game(players);
    Game game2 = new Game(players);

    // Clear any existing cards
    player1.clearHand();
    player2.clearHand();

    // Distribute deck twice
    game1.distributeDeck();
    ArrayList<Card> firstDistribution = new ArrayList<>();
    firstDistribution.addAll(player1.getHand());
    firstDistribution.addAll(player2.getHand());

    // Clear hands for second distribution
    player1.clearHand();
    player2.clearHand();

    game2.distributeDeck();
    ArrayList<Card> secondDistribution = new ArrayList<>();
    secondDistribution.addAll(player1.getHand());
    secondDistribution.addAll(player2.getHand());

    // Due to shuffling, the order should be different (with very high probability)
    // We'll check if at least some positions are different
    boolean orderDifferent = false;
    for (int i = 0; i < Math.min(firstDistribution.size(), secondDistribution.size()); i++) {
      if (!firstDistribution.get(i).equals(secondDistribution.get(i))) {
        orderDifferent = true;
        break;
      }
    }

    // With proper shuffling, it's extremely unlikely all cards are in the same order
    // If this fails consistently, there might be an issue with shuffling
    assertTrue(
        orderDifferent,
        "Cards appear to be in the same order after shuffle - shuffling may not be working");
  }

  @Test
  void testDistributeDeckRemovesNonPenaltyCards() {
    // Test with 5 players where 52 % 5 = 2, so 2 cards need to be removed
    TestPlayer[] players = new TestPlayer[5];
    for (int i = 0; i < 5; i++) {
      players[i] = new TestPlayer(PlayerType.HUMAN);
    }

    Game game = new Game(players);
    game.distributeDeck();

    // With 5 players, we should have 50 cards distributed (52 - 2 = 50)
    // Each player gets 10 cards
    for (TestPlayer player : players) {
      assertEquals(10, player.getHand().size());
    }

    // Collect all distributed cards and verify no penalty cards were removed
    ArrayList<Card> allCards = new ArrayList<>();
    for (TestPlayer player : players) {
      allCards.addAll(player.getHand());
    }

    // Check that Queen of Spades is still in the distributed cards
    boolean hasQueenOfSpades =
        allCards.stream()
            .anyMatch(
                card -> card.getSuit() == CardSuit.SPADES && card.getRank() == CardRank.QUEEN);
    assertTrue(hasQueenOfSpades, "Queen of Spades (penalty card) should not be removed");

    // Check that hearts are still in the distributed cards
    boolean hasHearts = allCards.stream().anyMatch(card -> card.getSuit() == CardSuit.HEARTS);
    assertTrue(hasHearts, "Hearts (penalty cards) should not be removed");
  }

  @Test
  void testDistributeDeckMultipleCalls() {
    TestPlayer player1 = new TestPlayer(PlayerType.HUMAN);
    TestPlayer player2 = new TestPlayer(PlayerType.AI);

    Player[] players = {player1, player2};
    Game game = new Game(players);

    // First distribution
    game.distributeDeck();
    int firstDistributionSize = player1.getHand().size() + player2.getHand().size();

    // Second distribution (should add more cards, not replace)
    game.distributeDeck();
    int secondDistributionSize = player1.getHand().size() + player2.getHand().size();

    // Second distribution should add another full deck
    assertEquals(firstDistributionSize * 2, secondDistributionSize);
  }
}
