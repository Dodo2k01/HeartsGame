package DominikGameTests;

import app.game.Card;
import app.game.CardSuit;
import app.game.ComputerPlayer.CardTracker;
import app.game.ComputerPlayer.Determinize;
import app.game.ComputerPlayer.GameSimulation;
import app.game.ComputerPlayer.RandomPlayer;
import app.game.Player;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;


class DeterminizationTest {

    @Test
    void testPlayerCardConsistency() throws CloneNotSupportedException {
        List<GameSimulation> states = buildGameStates();
        for (var s : states) {
            Player player = s.getPlayers()[0];
            Determinize d = new Determinize(s);
            var determinized = d.determinize(player, RandomPlayer::new);
            var originalHand = player.getHand();
            var determinizedHand = determinized.getPlayers()[0].getHand();
            assertTrue(originalHand.containsAll(determinizedHand));
        }
    }

    @Test
    void handConstraintSuitSatisfaction() throws CloneNotSupportedException {
        List<GameSimulation> states = buildGameStates();
        for (var s : states) {
            Player player = s.getPlayers()[0];
            Determinize d = new Determinize(s);
            GameSimulation determinized = d.determinize(player, RandomPlayer::new);
            CardTracker cardTracker = s.getCardTracker();
            Map<Integer, Set<CardSuit>> voidSuits = cardTracker.getVoidSuits();
            for (Player p : determinized.getPlayers()) {
                if (p.equals(player)) {continue;}
                Set<CardSuit> voidSuitsPlayer = voidSuits.get(p.getID());
                assertFalse(p.getHand().stream().anyMatch(card -> voidSuitsPlayer.contains(card.getSuit())));
            }
        }
    }
    @Test
    void handConstraintCardSatisfaction() throws CloneNotSupportedException {
        List<GameSimulation> states = buildGameStates();
        for (var s : states) {
            Player player = s.getPlayers()[0];
            Determinize d = new Determinize(s);
            GameSimulation determinized = d.determinize(player, RandomPlayer::new);
            CardTracker cardTracker = s.getCardTracker();
            //Store all played cards from the game state
            List<Card> playedCards = new ArrayList<>();
            for (var l : cardTracker.getPlayedCards().values()) playedCards.addAll(l);
            //check if no player has a card that has been played
            for (Player p : determinized.getPlayers()) {
                assertFalse(p.getHand().stream().anyMatch(playedCards::contains));
            }
        }
    }
    @Test
    void noTwoPlayersHaveTheSameCard() throws CloneNotSupportedException {
        List<GameSimulation> states = buildGameStates();
        for (var s : states) {
            Player player = s.getPlayers()[0];
            Determinize d = new Determinize(s);
            GameSimulation determinized = d.determinize(player, RandomPlayer::new);
            for (Player p1 : determinized.getPlayers()) {
                var hand1 = p1.getHand();
                for (var p2 : determinized.getPlayers()){
                    if (p1.equals(p2)) {continue;}
                    var hand2 = p2.getHand();
                    assertFalse(hand1.stream().anyMatch(hand2::contains));
                }
            }
        }
    }

    private List<GameSimulation> buildGameStates(){
        List<GameSimulation> gameStates = new ArrayList<>();
        outerLoop:
        for(int i = 0; i < Integer.MAX_VALUE; i++){
            for(int j = 0; j <= 12; j++){
                for(int k = 0; k <=3; k++){
                    GameStateBuilder builder = new GameStateBuilder(4);
                    builder.advanceToState(i,j,k);
                    GameSimulation game = builder.getGame();
                    if (j == 0 && k == 0 && game.getRuleSet().isGameOver(game)) {break outerLoop;}
                    if (game.getPlayers()[0].getHand().isEmpty()) {continue;}
                    gameStates.add(game);
                }
            }
        }
        return gameStates;
    }
}
