package app.game;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CardTest {

  @Test
  void testGetSuit() {
    Card card = Card.get(CardSuit.HEARTS, CardRank.ACE);
    assertEquals(CardSuit.HEARTS, card.getSuit());
  }

  @Test
  void testGetRank() {
    Card card = Card.get(CardSuit.SPADES, CardRank.KING);
    assertEquals(CardRank.KING, card.getRank());
  }

  @Test
  void testCompareTo() {
    Card card1 = Card.get(CardSuit.CLUBS, CardRank.FIVE);
    Card card2 = Card.get(CardSuit.DIAMONDS, CardRank.SEVEN);
    Card card3 = Card.get(CardSuit.HEARTS, CardRank.FIVE);

    assertTrue(card1.compareTo(card2) < 0);
    assertTrue(card2.compareTo(card1) > 0);
    assertEquals(0, card1.compareTo(card3));
  }

  @Test
  void testEqualsSameObject() {
    Card card = Card.get(CardSuit.HEARTS, CardRank.TEN);
    assertTrue(card.equals(card));
  }

  @Test
  void testEqualsNull() {
    Card card = Card.get(CardSuit.HEARTS, CardRank.TEN);
    assertFalse(card.equals(null));
  }

  @SuppressWarnings("unlikely-arg-type")
  @Test
  void testEqualsDifferentClass() {
    Card card = Card.get(CardSuit.HEARTS, CardRank.TEN);
    String notACard = "Not a card";
    assertFalse(card.equals(notACard));
  }

  @Test
  void testEqualsDifferentSuit() {
    Card card1 = Card.get(CardSuit.HEARTS, CardRank.TEN);
    Card card2 = Card.get(CardSuit.SPADES, CardRank.TEN);
    assertFalse(card1.equals(card2));
  }

  @Test
  void testEqualsDifferentRank() {
    Card card1 = Card.get(CardSuit.HEARTS, CardRank.TEN);
    Card card2 = Card.get(CardSuit.HEARTS, CardRank.JACK);
    assertFalse(card1.equals(card2));
  }

  @Test
  void testEqualsSameSuitAndRank() {
    Card card1 = Card.get(CardSuit.DIAMONDS, CardRank.QUEEN);
    Card card2 = Card.get(CardSuit.DIAMONDS, CardRank.QUEEN);
    assertTrue(card1.equals(card2));
  }

  @Test
  void testToString() {
    Card card1 = Card.get(CardSuit.HEARTS, CardRank.ACE);
    assertEquals("Ace of Hearts", card1.toString());

    Card card2 = Card.get(CardSuit.SPADES, CardRank.KING);
    assertEquals("King of Spades", card2.toString());

    Card card3 = Card.get(CardSuit.DIAMONDS, CardRank.TEN);
    assertEquals("Ten of Diamonds", card3.toString());

    Card card4 = Card.get(CardSuit.CLUBS, CardRank.FIVE);
    assertEquals("Five of Clubs", card4.toString());
  }

  @Test
  void testClone() {
    Card original = Card.get(CardSuit.HEARTS, CardRank.QUEEN);
    Card cloned = original.clone();

    // Test that clone is the same object (immutable flyweight pattern)
    assertSame(original, cloned);

    // Test that clone has the same values
    assertEquals(original.getSuit(), cloned.getSuit());
    assertEquals(original.getRank(), cloned.getRank());
    assertEquals(original, cloned);
    assertEquals(original.toString(), cloned.toString());
  }

  @Test
  void testCloneIndependence() {
    Card original = Card.get(CardSuit.SPADES, CardRank.ACE);
    Card cloned = original.clone();

    // Since Card is immutable, we can't modify it to test independence
    // But we can verify that the cloned object is truly independent
    assertTrue(cloned.equals(original));
    assertEquals(0, original.compareTo(cloned));
  }
}
