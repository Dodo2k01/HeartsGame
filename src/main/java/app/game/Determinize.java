package app.game;

import app.game.GameState.Game;
import app.game.GameState.GameSimulation;

import java.util.*;

public class Determinize {
    final Game game;

    public Determinize(Game state) {
        this.game = state;
    }

    public GameSimulation determinize(Player player) throws CloneNotSupportedException {
        return this.determinize(player, null, null);
    }

    public GameSimulation determinize(Player player, PlayerFactory factoryOthers) throws CloneNotSupportedException {
        return this.determinize(player, null, factoryOthers);
    }

    public GameSimulation determinize(Player player,PlayerFactory factoryThis, PlayerFactory factoryOthers) throws CloneNotSupportedException, IllegalStateException {
        //Get unknown cards to distribute later
        List<Card> deck = UtilsCards.getFullDeck();
        ArrayList<Card> knownCards = new ArrayList<>(player.getHand());
        for (var l : game.getCardTracker().getPlayedCards().values()){knownCards.addAll(l);}
        deck.removeIf(c -> knownCards.stream().anyMatch(card -> card.equals(c)));

        GameSimulation determinized = new GameSimulation(game);
        Player[] currentPlayers = determinized.getPlayers();
        Map<Player, Integer> targetSize = new HashMap<>();
        List<Player> eligiblePlayers = new ArrayList<>(currentPlayers.length);

        for (int i = 0; i < currentPlayers.length; i++) {
            if (currentPlayers[i].equals(player)) {
                if(currentPlayers[i].getHand().isEmpty()) {
                    throw new IllegalStateException(
                            "There is no point in determinizing the state with this player. Player has no cards.");
                }
                if (factoryThis != null) {
                    Player playerTmp = factoryThis.createPlayer();
                    playerTmp.setID(currentPlayers[i].getID());
                    String name = currentPlayers[i].getPlayerName();
                    playerTmp.setPlayerName(name.substring(0, name.length()-1) + currentPlayers[i].getID());
                    currentPlayers[i] = playerTmp;
                }
            }
            else {
                Player playerTmp;
                if (factoryOthers == null) {
                    playerTmp = currentPlayers[i];
                }
                else{
                    playerTmp = factoryOthers.createPlayer();
                    playerTmp.setID(currentPlayers[i].getID());
                    String name = currentPlayers[i].getPlayerName();
                    playerTmp.setPlayerName(name.substring(0, name.length()-1) + currentPlayers[i].getID());
                }
                eligiblePlayers.add(playerTmp);
                targetSize.put(playerTmp, currentPlayers[i].getHand().size());
                currentPlayers[i] = playerTmp;
            }
        }
        //Safe check - theoretically can be removed
        eligiblePlayers.removeIf(p -> p.equals(player));

        //To track assignment and domain state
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
