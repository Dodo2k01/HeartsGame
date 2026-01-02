package app.game;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class RuleSetTest {

  @Test
  void testGetPenaltyQueenOfSpades() {
    RuleSet ruleSet = new RuleSet();
    Card queenOfSpades = new Card(CardSuit.SPADES, CardRank.QUEEN);

    assertEquals(13, ruleSet.getPenalty(queenOfSpades));
  }

  @Test
  void testGetPenaltyHeartsCards() {
    RuleSet ruleSet = new RuleSet();

    // Test all hearts cards
    assertEquals(1, ruleSet.getPenalty(new Card(CardSuit.HEARTS, CardRank.ACE)));
    assertEquals(1, ruleSet.getPenalty(new Card(CardSuit.HEARTS, CardRank.TWO)));
    assertEquals(1, ruleSet.getPenalty(new Card(CardSuit.HEARTS, CardRank.THREE)));
    assertEquals(1, ruleSet.getPenalty(new Card(CardSuit.HEARTS, CardRank.FOUR)));
    assertEquals(1, ruleSet.getPenalty(new Card(CardSuit.HEARTS, CardRank.FIVE)));
    assertEquals(1, ruleSet.getPenalty(new Card(CardSuit.HEARTS, CardRank.SIX)));
    assertEquals(1, ruleSet.getPenalty(new Card(CardSuit.HEARTS, CardRank.SEVEN)));
    assertEquals(1, ruleSet.getPenalty(new Card(CardSuit.HEARTS, CardRank.EIGHT)));
    assertEquals(1, ruleSet.getPenalty(new Card(CardSuit.HEARTS, CardRank.NINE)));
    assertEquals(1, ruleSet.getPenalty(new Card(CardSuit.HEARTS, CardRank.TEN)));
    assertEquals(1, ruleSet.getPenalty(new Card(CardSuit.HEARTS, CardRank.JACK)));
    assertEquals(1, ruleSet.getPenalty(new Card(CardSuit.HEARTS, CardRank.QUEEN)));
    assertEquals(1, ruleSet.getPenalty(new Card(CardSuit.HEARTS, CardRank.KING)));
  }

  @Test
  void testGetPenaltyNonPenaltyCards() {
    RuleSet ruleSet = new RuleSet();

    // Test spades cards (except Queen)
    assertEquals(0, ruleSet.getPenalty(new Card(CardSuit.SPADES, CardRank.ACE)));
    assertEquals(0, ruleSet.getPenalty(new Card(CardSuit.SPADES, CardRank.TWO)));
    assertEquals(0, ruleSet.getPenalty(new Card(CardSuit.SPADES, CardRank.JACK)));
    assertEquals(0, ruleSet.getPenalty(new Card(CardSuit.SPADES, CardRank.KING)));

    // Test diamonds cards
    assertEquals(0, ruleSet.getPenalty(new Card(CardSuit.DIAMONDS, CardRank.ACE)));
    assertEquals(0, ruleSet.getPenalty(new Card(CardSuit.DIAMONDS, CardRank.FIVE)));
    assertEquals(0, ruleSet.getPenalty(new Card(CardSuit.DIAMONDS, CardRank.QUEEN)));
    assertEquals(0, ruleSet.getPenalty(new Card(CardSuit.DIAMONDS, CardRank.KING)));

    // Test clubs cards
    assertEquals(0, ruleSet.getPenalty(new Card(CardSuit.CLUBS, CardRank.ACE)));
    assertEquals(0, ruleSet.getPenalty(new Card(CardSuit.CLUBS, CardRank.SEVEN)));
    assertEquals(0, ruleSet.getPenalty(new Card(CardSuit.CLUBS, CardRank.QUEEN)));
    assertEquals(0, ruleSet.getPenalty(new Card(CardSuit.CLUBS, CardRank.KING)));
  }

  @Test
  void testGetPenaltyAllSuits() {
    RuleSet ruleSet = new RuleSet();

    // Test Queen of each suit
    assertEquals(13, ruleSet.getPenalty(new Card(CardSuit.SPADES, CardRank.QUEEN))); // Special case
    assertEquals(
        1, ruleSet.getPenalty(new Card(CardSuit.HEARTS, CardRank.QUEEN))); // Hearts penalty
    assertEquals(0, ruleSet.getPenalty(new Card(CardSuit.DIAMONDS, CardRank.QUEEN))); // No penalty
    assertEquals(0, ruleSet.getPenalty(new Card(CardSuit.CLUBS, CardRank.QUEEN))); // No penalty
  }

  @Test
  void testGetPenaltyEdgeCases() {
    RuleSet ruleSet = new RuleSet();

    // Test some specific combinations to ensure logic is correct
    assertEquals(0, ruleSet.getPenalty(new Card(CardSuit.SPADES, CardRank.ACE)));
    assertEquals(0, ruleSet.getPenalty(new Card(CardSuit.SPADES, CardRank.KING)));
    assertEquals(1, ruleSet.getPenalty(new Card(CardSuit.HEARTS, CardRank.ACE)));
    assertEquals(0, ruleSet.getPenalty(new Card(CardSuit.DIAMONDS, CardRank.ACE)));
    assertEquals(0, ruleSet.getPenalty(new Card(CardSuit.CLUBS, CardRank.ACE)));
  }

  // Helper class to create concrete Player instances for testing
  private static class TestPlayer extends Player {
    private Card cardToPlay;

    public TestPlayer(PlayerType type) {
      super(type);
    }

    @Override
    public Card playTurn(Game game) {
      return cardToPlay;
    }
  }

  @Test
  void testCanPlayCardFirstRoundTwoOfClubs() {
    RuleSet ruleSet = new RuleSet();
    TestPlayer player = new TestPlayer(PlayerType.HUMAN);
    Card twoOfClubs = new Card(CardSuit.CLUBS, CardRank.TWO);
    Card otherCard = new Card(CardSuit.HEARTS, CardRank.ACE);

    player.addCard(twoOfClubs);
    player.addCard(otherCard);

    Player[] players = {player, new TestPlayer(PlayerType.AI)};
    Game game = new Game(players);

    // First round, first play must be two of clubs
    assertTrue(ruleSet.canPlayCard(game, player, twoOfClubs));
    assertFalse(ruleSet.canPlayCard(game, player, otherCard));
  }

  @Test
  void testCanPlayCardPlayerDoesNotHaveCard() {
    RuleSet ruleSet = new RuleSet();
    TestPlayer player = new TestPlayer(PlayerType.HUMAN);
    Card card = new Card(CardSuit.HEARTS, CardRank.ACE);

    Player[] players = {player, new TestPlayer(PlayerType.AI)};
    Game game = new Game(players);

    // Player doesn't have the card
    assertFalse(ruleSet.canPlayCard(game, player, card));
  }

  @Test
  void testCanPlayCardFollowSuit() {
    RuleSet ruleSet = new RuleSet();
    TestPlayer player1 = new TestPlayer(PlayerType.HUMAN);
    TestPlayer player2 = new TestPlayer(PlayerType.AI);

    Card leadCard = new Card(CardSuit.SPADES, CardRank.ACE);
    Card followCard = new Card(CardSuit.SPADES, CardRank.KING);
    Card differentSuit = new Card(CardSuit.HEARTS, CardRank.QUEEN);

    player1.addCard(leadCard);
    player2.addCard(followCard);
    player2.addCard(differentSuit);

    Player[] players = {player1, player2};
    Game game = new Game(players);

    // Simulate first player playing
    game.getPile().add(leadCard);

    // Player must follow suit if they can
    assertTrue(ruleSet.canPlayCard(game, player2, followCard));
    assertFalse(ruleSet.canPlayCard(game, player2, differentSuit));
  }

  @Test
  void testCanPlayCardCannotFollowSuit() {
    RuleSet ruleSet = new RuleSet();
    TestPlayer player1 = new TestPlayer(PlayerType.HUMAN);
    TestPlayer player2 = new TestPlayer(PlayerType.AI);

    Card leadCard = new Card(CardSuit.SPADES, CardRank.ACE);
    Card differentSuit = new Card(CardSuit.HEARTS, CardRank.QUEEN);

    player1.addCard(leadCard);
    player2.addCard(differentSuit); // Player 2 has no spades

    Player[] players = {player1, player2};
    Game game = new Game(players);

    // Simulate first player playing
    game.getPile().add(leadCard);

    // Player can play any card if they can't follow suit
    assertTrue(ruleSet.canPlayCard(game, player2, differentSuit));
  }

  @Test
  void testCanPlayCardHeartsNotBrokenFirstPlay() {
    RuleSet ruleSet = new RuleSet();
    TestPlayer player = new TestPlayer(PlayerType.HUMAN);
    Card heartsCard = new Card(CardSuit.HEARTS, CardRank.QUEEN);
    Card nonHeartsCard = new Card(CardSuit.CLUBS, CardRank.ACE);

    player.addCard(heartsCard);
    player.addCard(nonHeartsCard);

    Player[] players = {player, new TestPlayer(PlayerType.AI)};
    Game game = new Game(players);

    // Skip first trick (trickNumber = 0)
    java.lang.reflect.Field trickNumberField;
    try {
      trickNumberField = Game.class.getDeclaredField("trickNumber");
      trickNumberField.setAccessible(true);
      trickNumberField.set(game, 1);
    } catch (Exception e) {
      fail("Could not set round number");
    }

    // Hearts not broken, player has non-hearts cards, cannot play hearts first
    assertFalse(ruleSet.canPlayCard(game, player, heartsCard));
    assertTrue(ruleSet.canPlayCard(game, player, nonHeartsCard));
  }

  @Test
  void testCanPlayCardHeartsAllowedWhenBroken() {
    RuleSet ruleSet = new RuleSet();
    TestPlayer player = new TestPlayer(PlayerType.HUMAN);
    Card heartsCard = new Card(CardSuit.HEARTS, CardRank.THREE);
    Card nonHeartsCard = new Card(CardSuit.DIAMONDS, CardRank.ACE);

    player.addCard(heartsCard);
    player.addCard(nonHeartsCard);

    Player[] players = {player, new TestPlayer(PlayerType.AI)};
    Game game = new Game(players);

    // Not the first trick
    try {
      java.lang.reflect.Field trickNumberField = Game.class.getDeclaredField("trickNumber");
      trickNumberField.setAccessible(true);
      trickNumberField.set(game, 1);
      // Hearts has been broken
      java.lang.reflect.Field heartsBrokenField = Game.class.getDeclaredField("heartsBroken");
      heartsBrokenField.setAccessible(true);
      heartsBrokenField.set(game, true);
    } catch (Exception e) {
      fail("Could not set game fields");
    }

    // With hearts broken, player may open with hearts even if holding non-hearts
    assertTrue(ruleSet.canPlayCard(game, player, heartsCard));
  }

  @Test
  void testCanPlayCardHeartsAllowedWhenOnlyHearts() {
    RuleSet ruleSet = new RuleSet();
    TestPlayer player = new TestPlayer(PlayerType.HUMAN);
    Card heartsCard = new Card(CardSuit.HEARTS, CardRank.FIVE);

    player.addCard(heartsCard);

    Player[] players = {player, new TestPlayer(PlayerType.AI)};
    Game game = new Game(players);

    // Not the first trick, hearts not broken
    try {
      java.lang.reflect.Field trickNumberField = Game.class.getDeclaredField("trickNumber");
      trickNumberField.setAccessible(true);
      trickNumberField.set(game, 1);
    } catch (Exception e) {
      fail("Could not set trick number");
    }

    // Player only has hearts, so permitted to lead hearts
    assertTrue(ruleSet.canPlayCard(game, player, heartsCard));
  }

  @Test
  void testPenaltyCardsForcedOnFirstTrick() {
    RuleSet ruleSet = new RuleSet();
    TestPlayer leader = new TestPlayer(PlayerType.HUMAN);
    TestPlayer follower = new TestPlayer(PlayerType.AI);

    // First trick
    Player[] players = {leader, follower};
    Game game = new Game(players);

    // Lead with two of clubs
    Card twoOfClubs = new Card(CardSuit.CLUBS, CardRank.TWO);
    leader.addCard(twoOfClubs);
    game.getPile().add(twoOfClubs);

    // Follower only has penalty cards (hearts and queen of spades)
    Card queenOfSpades = new Card(CardSuit.SPADES, CardRank.QUEEN);
    Card heart = new Card(CardSuit.HEARTS, CardRank.TWO);
    follower.addCard(queenOfSpades);
    follower.addCard(heart);

    // On first trick, with only penalty cards, follower is forced to play penalty and it's allowed
    assertTrue(ruleSet.canPlayCard(game, follower, queenOfSpades));
    assertTrue(ruleSet.canPlayCard(game, follower, heart));
  }

  @Test
  void testCanPlayCardPenaltyCardsFirstRound() {
    RuleSet ruleSet = new RuleSet();
    TestPlayer player = new TestPlayer(PlayerType.HUMAN);
    Card queenOfSpades = new Card(CardSuit.SPADES, CardRank.QUEEN);
    Card heartsCard = new Card(CardSuit.HEARTS, CardRank.ACE);
    Card safeCard = new Card(CardSuit.CLUBS, CardRank.KING);

    player.addCard(queenOfSpades);
    player.addCard(heartsCard);
    player.addCard(safeCard);

    Player[] players = {player, new TestPlayer(PlayerType.AI)};
    Game game = new Game(players);

    // Simulate a card already played in first round
    game.getPile().add(new Card(CardSuit.CLUBS, CardRank.TWO));

    // Cannot play penalty cards in first round unless forced
    assertFalse(ruleSet.canPlayCard(game, player, queenOfSpades));
    assertFalse(ruleSet.canPlayCard(game, player, heartsCard));
    assertTrue(ruleSet.canPlayCard(game, player, safeCard));
  }

  @Test
  void testIsGameOverNoWinner() {
    RuleSet ruleSet = new RuleSet();
    TestPlayer player1 = new TestPlayer(PlayerType.HUMAN);
    TestPlayer player2 = new TestPlayer(PlayerType.AI);

    // Give players scores under 100
    player1.givePenalty(50);
    player2.givePenalty(75);

    Player[] players = {player1, player2};
    Game game = new Game(players);

    assertFalse(ruleSet.isGameOver(game));
  }

  @Test
  void testIsGameOverWithWinner() {
    RuleSet ruleSet = new RuleSet();
    TestPlayer player1 = new TestPlayer(PlayerType.HUMAN);
    TestPlayer player2 = new TestPlayer(PlayerType.AI);

    // Give one player 100+ points
    player1.givePenalty(100);
    player2.givePenalty(50);

    Player[] players = {player1, player2};
    Game game = new Game(players);

    assertTrue(ruleSet.isGameOver(game));
  }

  @Test
  void testIsGameOverExactly100Points() {
    RuleSet ruleSet = new RuleSet();
    TestPlayer player = new TestPlayer(PlayerType.HUMAN);

    player.givePenalty(100);

    Player[] players = {player, new TestPlayer(PlayerType.AI)};
    Game game = new Game(players);

    assertTrue(ruleSet.isGameOver(game));
  }

  @Test
  void testEndOfRoundPenaltyShotTheMoonOtherPlayerGets26() {
    RuleSet ruleSet = new RuleSet();

    // Two players
    Player shooter = new RuleSetTest.TestPlayer(PlayerType.HUMAN);
    Player other = new RuleSetTest.TestPlayer(PlayerType.AI);
    Player[] players = {shooter, other};
    Game game = new Game(players);

    // Shooter collects ALL hearts and the queen of spades
    java.util.List<Card> moonCards = new java.util.ArrayList<>();
    for (CardRank rank : CardRank.values()) {
      moonCards.add(new Card(CardSuit.HEARTS, rank));
    }
    moonCards.add(new Card(CardSuit.SPADES, CardRank.QUEEN));
    shooter.addCollectedCards(moonCards);

    // Ensure the other player has at least one non-moon card so they are not (incorrectly)
    // detected as having shot the moon due to empty collection
    other.addCollectedCards(java.util.List.of(new Card(CardSuit.CLUBS, CardRank.TWO)));

    // Other player should get 26 penalty points (shot-the-moon rule)
    assertEquals(26, ruleSet.getPenalty(game, other));
  }

  @Test
  void testEndOfRoundPenaltyShotTheMoonShooterGets0() {
    RuleSet ruleSet = new RuleSet();

    // Two players
    Player shooter = new RuleSetTest.TestPlayer(PlayerType.HUMAN);
    Player other = new RuleSetTest.TestPlayer(PlayerType.AI);
    Player[] players = {shooter, other};
    Game game = new Game(players);

    // Shooter collects ALL hearts and the queen of spades
    java.util.List<Card> moonCards = new java.util.ArrayList<>();
    for (CardRank rank : CardRank.values()) {
      moonCards.add(new Card(CardSuit.HEARTS, rank));
    }
    moonCards.add(new Card(CardSuit.SPADES, CardRank.QUEEN));
    shooter.addCollectedCards(moonCards);

    // Ensure the other player has at least one non-moon card
    other.addCollectedCards(java.util.List.of(new Card(CardSuit.DIAMONDS, CardRank.THREE)));

    // Shooter should get 0 (no penalty) when they shot the moon
    assertEquals(0, ruleSet.getPenalty(game, shooter));
  }

  @Test
  void testEndOfRoundPenaltySumWhenNoShotTheMoon() {
    RuleSet ruleSet = new RuleSet();

    // Two players
    Player p1 = new RuleSetTest.TestPlayer(PlayerType.HUMAN);
    Player p2 = new RuleSetTest.TestPlayer(PlayerType.AI);
    Player[] players = {p1, p2};
    Game game = new Game(players);

    // p1 collected two hearts and the queen of spades
    java.util.ArrayList<Card> collected = new java.util.ArrayList<>();
    collected.add(new Card(CardSuit.HEARTS, CardRank.TWO));
    collected.add(new Card(CardSuit.HEARTS, CardRank.FIVE));
    collected.add(new Card(CardSuit.SPADES, CardRank.QUEEN));
    p1.addCollectedCards(collected);

    // Add a non-moon card to ensure p1 did NOT shoot the moon
    p1.addCollectedCards(java.util.List.of(new Card(CardSuit.CLUBS, CardRank.ACE)));

    // Ensure p2 also has a non-moon card (avoid empty vacuous truth)
    p2.addCollectedCards(java.util.List.of(new Card(CardSuit.DIAMONDS, CardRank.FOUR)));

    // No one shot the moon, so penalty should be 1 + 1 + 13 = 15
    assertEquals(15, ruleSet.getPenalty(game, p1));
  }
}
