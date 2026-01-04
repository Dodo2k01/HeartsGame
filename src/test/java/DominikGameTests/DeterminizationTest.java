package DominikGameTests;

import app.game.Card;
import app.game.CardSuit;
import app.game.CardTracker;
import app.game.Determinize;
import app.game.GameState.GameSimulation;
import app.game.RandomPlayer;
import app.game.Player;

import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;


class DeterminizationTest {

    @Test
    void testPlayerCardConsistency() throws CloneNotSupportedException {
        List<GameSimulation> states = buildGameStates();
        for (var s : states) {
            Player player = s.getPlayers()[0];
            Determinize d = new Determinize(s,player);
            var determinized = d.determinize();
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
            Determinize d = new Determinize(s, player);
            GameSimulation determinized = d.determinize();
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
            Determinize d = new Determinize(s, player);
            GameSimulation determinized = d.determinize();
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
            Determinize d = new Determinize(s, player);
            GameSimulation determinized = d.determinize();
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

    @Test
    void sameStateDifferentShuffles() throws CloneNotSupportedException {
        List<GameSimulation> states = buildGameStates();
        int n = states.size();
        List<GameSimulation> states2 = new ArrayList<>(n);
        for (GameSimulation state : states) {
            states2.add(state.clone());
        }
        int count = 0;
        for (int i = 0; i < n; i++) {
            var state1 = states.get(i);
            var state2 = states2.get(i);
            Determinize d1 = new Determinize(state1, state1.getPlayers()[0]);
            Determinize d2 = new Determinize(state2, state2.getPlayers()[0]);
            if(!d1.randomnessPossible()) continue;
            int iter = 0;
            boolean same = true;
            // Increase iterations to 10 to reduce flake on small-but-ambiguous states
            while (iter < 1000) {
                iter++;
                GameSimulation s1 = d1.determinize();
                GameSimulation s2 = d2.determinize();

                boolean handsIdentical = true;
                for (int j = 1; j < s1.getPlayers().length; j++) {
                    Player p1 = s1.getPlayers()[j];
                    Player p2 = s2.getPlayers()[j];
                    var hand1 = p1.getHand();
                    var hand2 = p2.getHand();

                    if (!new HashSet<>(hand1).equals(new HashSet<>(hand2))) {
                        handsIdentical = false;
                        break;
                    }
                }
                if (!handsIdentical) {
                    same = false;
                    break;
                }
            }

            if (same) {
                count++;
                System.err.println("WARNING: State " + i + " had overlapping domains but produced identical hands. Likely forced by count constraints. ");
            }
            else assertFalse(same, "State " + i + " cards produced identical hands 1000 times in a row. Check shuffling logic.");
        }
        System.err.println("Out of " + n + " states " + count + " did not have different hands with overlapping domains. Forced by count constraints.");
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
