package app.game;

import app.game.ComputerPlayer.PlayerFactory;
import app.game.ComputerPlayer.RandomPlayer;
import app.game.ComputerPlayer.Utils;

import java.util.*;

public class Determinize {
    final Game game;

    public Determinize(Game state) {
        this.game = state;
    }

    public GameSimulation determinize(Player player, PlayerFactory factory) throws CloneNotSupportedException, IllegalStateException {
        List<Card> deck = Utils.getFullDeck();
        ArrayList<Card> knownCards = new ArrayList<>(player.getHand());
        for (var l : game.getCardTracker().getPlayedCards().values()){knownCards.addAll(l);}

        deck.removeIf(c -> knownCards.stream().anyMatch(card -> card.equals(c)));

        GameSimulation determinized = new GameSimulation(game);
        Player[] currentPlayers = determinized.getPlayers();
        Map<Player, Integer> targetSize = new HashMap<>();
        List<Player> eligiblePlayers = new ArrayList<>(currentPlayers.length);

        for (int i = 0; i < currentPlayers.length; i++) {
            if (currentPlayers[i].equals(player)) {
                Player playerThis = new RandomPlayer();
                int id = currentPlayers[i].getID();
                playerThis.setID(id);
                String str = currentPlayers[i].getPlayerName();
                str = str.substring(0, str.length()-1);
                playerThis.setPlayerName(str + id);
                if(currentPlayers[i].getHand().isEmpty()) {
                    throw new IllegalStateException("The player needs cards to determinize");
                }
                playerThis.setHand(new ArrayList<>(currentPlayers[i].getHand()));
                currentPlayers[i] = playerThis;
            }
            else {
                int handSize = currentPlayers[i].getHand().size();
                Player customPlayer = factory.createPlayer();
                int id = currentPlayers[i].getID();
                customPlayer.setID(id);
                String str = currentPlayers[i].getPlayerName();
                str = str.substring(0, str.length()-1);
                customPlayer.setPlayerName(str + id);
                currentPlayers[i] = customPlayer;

                eligiblePlayers.add(customPlayer);
                targetSize.put(customPlayer, handSize);
            }
        }
        eligiblePlayers.removeIf(p -> p.equals(player));

        //track assignment and domain state
        Map<Player, List<Card>> assignedCards = new HashMap<>();
        for (Player p : eligiblePlayers) {assignedCards.put(p, new ArrayList<>());}
        Map<Player, List<Card>> possibilities = new HashMap<>();

        //determines the domain of the possible cards(which players can possibly get this c card)
        for (Card c : deck) {
            for (Player p : eligiblePlayers) {
                Set<CardSuit> voidSuits = determinized.getCardTracker().getVoidSuits().get(p.getID());
                if(voidSuits != null && voidSuits.contains(c.getSuit())) continue;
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

    private boolean distributeCards(List<Card> remainingCards,
                                           Map<Player,List<Card>> assignmentCards,
                                           Map<Player,List<Card>> possibilitiesCards,
                                           List<Player> players,
                                           Map<Player, Integer> targetSizeHand) {
        if (remainingCards.isEmpty()) return true;
        Card c = remainingCards.removeFirst();
        for (Player p : players) {
            List<Card> possibleCards = possibilitiesCards.get(p);
            if(possibleCards == null || !possibleCards.contains(c)) continue;
            if(assignmentCards.get(p).size() >= targetSizeHand.get(p)) continue;
            assignmentCards.computeIfAbsent(p, k -> new ArrayList<>()).add(c);
            if(distributeCards(remainingCards, assignmentCards, possibilitiesCards, players, targetSizeHand)) return true;
            assignmentCards.get(p).remove(c);
        }
        remainingCards.addFirst(c);
        return false;
    }

}
