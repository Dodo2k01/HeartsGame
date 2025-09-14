package app.game;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CardRankTest {

  @Test
  void testGetName() {
    assertEquals("Ace", CardRank.ACE.getName());
    assertEquals("Two", CardRank.TWO.getName());
    assertEquals("Three", CardRank.THREE.getName());
    assertEquals("Four", CardRank.FOUR.getName());
    assertEquals("Five", CardRank.FIVE.getName());
    assertEquals("Six", CardRank.SIX.getName());
    assertEquals("Seven", CardRank.SEVEN.getName());
    assertEquals("Eight", CardRank.EIGHT.getName());
    assertEquals("Nine", CardRank.NINE.getName());
    assertEquals("Ten", CardRank.TEN.getName());
    assertEquals("Jack", CardRank.JACK.getName());
    assertEquals("Queen", CardRank.QUEEN.getName());
    assertEquals("King", CardRank.KING.getName());
  }

  @Test
  void testGetValue() {
    assertEquals(1, CardRank.ACE.getValue());
    assertEquals(2, CardRank.TWO.getValue());
    assertEquals(3, CardRank.THREE.getValue());
    assertEquals(4, CardRank.FOUR.getValue());
    assertEquals(5, CardRank.FIVE.getValue());
    assertEquals(6, CardRank.SIX.getValue());
    assertEquals(7, CardRank.SEVEN.getValue());
    assertEquals(8, CardRank.EIGHT.getValue());
    assertEquals(9, CardRank.NINE.getValue());
    assertEquals(10, CardRank.TEN.getValue());
    assertEquals(11, CardRank.JACK.getValue());
    assertEquals(12, CardRank.QUEEN.getValue());
    assertEquals(13, CardRank.KING.getValue());
  }

  @Test
  void testGetCardRankValidValues() {
    for (byte i = 1; i <= 13; i++) {
      CardRank rank = CardRank.getCardRank(i);
      assertEquals(i, rank.getValue());
    }
  }

  @Test
  void testGetCardRankInvalidLow() {
    Exception exception =
        assertThrows(
            IllegalArgumentException.class,
            () -> {
              CardRank.getCardRank((byte) 0);
            });
    assertTrue(exception.getMessage().contains("Value must be in [1, 13]"));
  }

  @Test
  void testGetCardRankInvalidHigh() {
    Exception exception =
        assertThrows(
            IllegalArgumentException.class,
            () -> {
              CardRank.getCardRank((byte) (13 + 1));
            });
    assertTrue(exception.getMessage().contains("Value must be in [1, 13]"));
  }
}
