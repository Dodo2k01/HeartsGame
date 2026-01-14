package app.game;

import static org.junit.jupiter.api.Assertions.assertEquals;

import app.game.players.Player;
import app.game.players.PlayerType;
import app.game.state.Game;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;

class ScoringTest {

  private static class TestPlayer extends Player {
    public TestPlayer() {
      super(PlayerType.HUMAN);
    }

    @Override
    public Card playTurn(Game game) {
      return null;
    }
  }

  @Test
  void testScoringDoubleCounting() {
    Player p1 = new TestPlayer();
    Player p2 = new TestPlayer();
    Player[] players = {p1, p2};
    Game game = new Game(players);

    // Simulate a trick where p1 wins a heart
    Card heart = Card.get(CardSuit.HEARTS, CardRank.TWO);
    Card club = Card.get(CardSuit.CLUBS, CardRank.THREE);
    
    // Manually updating state as if a trick happened
    ArrayList<Card> trick = new ArrayList<>();
    trick.add(heart);
    trick.add(club);
    
    // In Game.determineTrickWinner, penalties are added immediately
    p1.getCollectedCards().addAll(trick);
    p1.givePenalty(1); // 1 point for the heart
    
    // Verify score is 1 before end of round
    assertEquals(1, p1.getScore());

    // Now End of Round happens
    game.applyPenaltiesResetCards();

    // If double counting exists, score will be 2 (1 from trick + 1 from end of round calc)
    // We expect it to be 1 if logic is correct
    assertEquals(1, p1.getScore(), "Score should remain 1, but if double counting it will be 2");
  }

  @Test
  void testShootingTheMoonScoring() {
    Player shooter = new TestPlayer();
    Player other = new TestPlayer();
    Player[] players = {shooter, other};
    Game game = new Game(players);

    // Shooter collects ALL hearts and Queen of Spades
    // Total 26 points
    int expectedTrickPoints = 26;
    
    for (CardRank rank : CardRank.values()) {
        shooter.getCollectedCards().add(Card.get(CardSuit.HEARTS, rank));
    }
    shooter.getCollectedCards().add(Card.get(CardSuit.SPADES, CardRank.QUEEN));
    
    // Apply points obtained during tricks
    shooter.givePenalty(expectedTrickPoints);
    
    assertEquals(26, shooter.getScore());
    assertEquals(0, other.getScore());

    // End of round
    game.applyPenaltiesResetCards();

    // Expected: Shooter score becomes 0 (26 - 26), Other score becomes 26 (0 + 26)
    assertEquals(0, shooter.getScore(), "Shooter score should be 0");
    assertEquals(26, other.getScore(), "Other player score should be 26");
  }
}
