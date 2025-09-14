package app.game;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CardSuitTest {

  @Test
  void testGetName() {
    assertEquals("Hearts", CardSuit.HEARTS.getName());
    assertEquals("Diamonds", CardSuit.DIAMONDS.getName());
    assertEquals("Clubs", CardSuit.CLUBS.getName());
    assertEquals("Spades", CardSuit.SPADES.getName());
  }

  @Test
  void testEnumValues() {
    CardSuit[] suits = CardSuit.values();
    assertEquals(4, suits.length);
    assertEquals(CardSuit.HEARTS, suits[0]);
    assertEquals(CardSuit.DIAMONDS, suits[1]);
    assertEquals(CardSuit.CLUBS, suits[2]);
    assertEquals(CardSuit.SPADES, suits[3]);
  }

  @Test
  void testValueOf() {
    assertEquals(CardSuit.HEARTS, CardSuit.valueOf("HEARTS"));
    assertEquals(CardSuit.DIAMONDS, CardSuit.valueOf("DIAMONDS"));
    assertEquals(CardSuit.CLUBS, CardSuit.valueOf("CLUBS"));
    assertEquals(CardSuit.SPADES, CardSuit.valueOf("SPADES"));
  }

  @Test
  void testValueOfInvalid() {
    Exception exception =
        assertThrows(
            IllegalArgumentException.class,
            () -> {
              CardSuit.valueOf("INVALID_SUIT");
            });
    assertTrue(exception.getMessage().contains("No enum constant"));
  }
}
