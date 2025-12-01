package app.game.ComputerPlayer;

import app.game.*;
import app.game.Game.Game;

import java.util.*;

public class Utils {

    //TODO critical bug connected with the TODO in the game. Player misalignment in the CardTracker.
    protected static Game determinize(Game game, Player player) throws CloneNotSupportedException {
        ArrayList<Card> deck = new ArrayList<>();
        for (CardSuit suit : CardSuit.values()) {
            for (CardRank rank : CardRank.values()) {
                deck.add(new Card(suit, rank));
            }
        }
        ArrayList<Card> knownCards = new ArrayList<>(player.getHand());
        for (var l : game.getCardTracker().getPlayedCards().values()){knownCards.addAll(l);}

        deck.removeIf(c -> knownCards.stream().anyMatch(card -> card.equals(c)));

        Game determinized = game.clone();
        List<Player> eligiblePlayers = new ArrayList<>(Arrays.stream(determinized.getPlayers()).toList());
        eligiblePlayers.removeIf(p -> p.equals(player));

        //store hand sizes
        Map<Player, Integer> targetSize = new HashMap<>();
        for (Player p : eligiblePlayers) {
            targetSize.computeIfAbsent(p, k -> p.getHand().size());
        }

        //track assignment and domain state
        Map<Player, List<Card>> assignedCards = new HashMap<>();
        for (Player p : eligiblePlayers) {assignedCards.put(p, new ArrayList<>());}
        Map<Player, List<Card>> possibilities = new HashMap<>();

        //determines the domain of the possible cards(which players can possibly get this c card)
        for (Card c : deck) {
            for (Player p : eligiblePlayers) {
                if(determinized.getCardTracker().getVoidSuits().get(p).contains(c.getSuit())) continue;
                possibilities.computeIfAbsent(p, k -> new ArrayList<>()).add(c);
            }
        }
        Map<Card, Integer> cardPossibilitiesCounts = new HashMap<>();
        for (Card c_tmp : deck) {
            Integer count = Math.toIntExact(possibilities.values().stream().flatMap(List::stream).filter(c -> c.equals(c_tmp)).count());
            cardPossibilitiesCounts.put(c_tmp, count);
        }
//        deck.sort(Comparator.comparingLong(cardDomainCounts::get));
        Map<Integer, List<Card>> sameCountCards = new HashMap<>();
        for (var entry : cardPossibilitiesCounts.entrySet()){
            sameCountCards.computeIfAbsent(entry.getValue(), v -> new ArrayList<>()).add(entry.getKey());
        }
        for (var list : sameCountCards.values()){
            Collections.shuffle(list);
        }
        deck.clear();
        List<Integer> sortedCounts = new ArrayList<>(sameCountCards.keySet());
        Collections.sort(sortedCounts);
        for (Integer count : sortedCounts) {
            deck.addAll(sameCountCards.get(count));
        }
        if((52-knownCards.size()) != deck.size()) throw new IllegalStateException("Some cards were lost during the randomization");

        Collections.shuffle(eligiblePlayers);

        boolean cardsDistributed = distributeCards(deck, assignedCards, possibilities, eligiblePlayers, targetSize);
        if (cardsDistributed) {
            for (Map.Entry<Player, List<Card>> entry : assignedCards.entrySet()) {
                entry.getKey().setHand(new ArrayList<>(entry.getValue()));
            }
        }
        else{
            throw new IllegalStateException("Cards should be distributable");
        }

        return determinized;
    }

    private static boolean distributeCards(List<Card> remaining, Map<Player,List<Card>> assignment, Map<Player,List<Card>> possibilities, List<Player> players, Map<Player, Integer> targetSize) {
        if (remaining.isEmpty()) return true;
        Card c = remaining.removeFirst();
        for (Player p : players) {
            if(!possibilities.get(p).contains(c)) continue;
            if(assignment.get(p).size() >= targetSize.get(p)) continue;
            assignment.computeIfAbsent(p, k -> new ArrayList<>()).add(c);
            if(distributeCards(remaining, assignment, possibilities, players, targetSize)) return true;
            assignment.get(p).remove(c);
        }
        remaining.addFirst(c);
        return false;
    }

    /**
     * Sorts cards from highest to the lowest.
     * (Ace is a special case not following CardRank ordinal)
     *
     * @param cards
     */
    public static void sortCards(List<Card> cards) {
        cards.sort((c1, c2) -> {
            int c1Val = c1.getRank()==CardRank.ACE ? 14 : c1.getRank().getValue();
            int c2Val = c2.getRank()==CardRank.ACE ? 14 : c2.getRank().getValue();
            return Integer.compare(c2Val, c1Val);
        });
    }
    public static void sortCardsSuits(List<Card> cards){
        for (CardSuit cs : CardSuit.values()) {
            List<Card> suit = new ArrayList<>();
            for (Card c : cards) {
                if(c.getSuit().equals(cs)){
                    suit.add(c);

                }
            }

        }
    }
}
