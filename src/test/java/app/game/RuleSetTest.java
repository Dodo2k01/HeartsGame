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
}
