package app.game;

import static org.junit.jupiter.api.Assertions.*;

import app.game.players.PlayerType;
import org.junit.jupiter.api.Test;

class PlayerTypeTest {

  @Test
  void testEnumValues() {
    PlayerType[] types = PlayerType.values();
    assertEquals(2, types.length);
    assertEquals(PlayerType.HUMAN, types[0]);
    assertEquals(PlayerType.AI, types[1]);
  }

  @Test
  void testValueOf() {
    assertEquals(PlayerType.HUMAN, PlayerType.valueOf("HUMAN"));
    assertEquals(PlayerType.AI, PlayerType.valueOf("AI"));
  }

  @Test
  void testValueOfInvalid() {
    Exception exception =
        assertThrows(
            IllegalArgumentException.class,
            () -> {
              PlayerType.valueOf("INVALID_TYPE");
            });
    assertTrue(exception.getMessage().contains("No enum constant"));
  }

  @Test
  void testEnumEquality() {
    assertEquals(PlayerType.HUMAN, PlayerType.HUMAN);
    assertEquals(PlayerType.AI, PlayerType.AI);
    assertNotEquals(PlayerType.HUMAN, PlayerType.AI);
    assertNotEquals(PlayerType.AI, PlayerType.HUMAN);
  }
}
