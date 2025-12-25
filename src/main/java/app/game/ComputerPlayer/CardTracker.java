package app.game.ComputerPlayer;

import app.game.Card;
import app.game.CardSuit;
import app.game.Player;

import java.util.*;
import java.util.stream.Collectors;

public class CardTracker implements Cloneable {

    private Map<Integer, List<Card>> playedCards = new HashMap<>();
    private Map<Integer, Set<CardSuit>> voidSuits = new HashMap<>();

    public CardTracker() {}

    /**
     * Get the playedCards of each player
     *
     * @return Map<Player, List<Card>> with played cards
     */
    public Map<Integer, List<Card>> getPlayedCards() {return playedCards;}

    /**
     * Get the suits players are void in
     *
     * @return Map<Player, Set<CardSuit>> with played cards
     */
    public Map<Integer, Set<CardSuit>> getVoidSuits() {return voidSuits;}

    @Override
    public CardTracker clone() throws CloneNotSupportedException {
        CardTracker copy = (CardTracker) super.clone();
        copy.playedCards = this.playedCards.entrySet()
                .stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey, // player
                        e -> new ArrayList<>(e.getValue()) // deep copy of cards list
                ));
        copy.voidSuits = this.voidSuits.entrySet()
                .stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey, //player
                        e -> new HashSet<>(e.getValue()) //deep copy of hashmap
                ));
        return copy;
    }

    public void update(Player player){
        this.playedCards.put(player.getID(), new ArrayList<>());
        this.voidSuits.put(player.getID(), new HashSet<>());
    }

    public void updateCard(Player player, Card playedCard) {
        this.playedCards.computeIfAbsent(player.getID(), k -> new ArrayList<>()).add(playedCard);
    }

    //It only works correctly for a full deck of 52 cards
    public void updateVoidSuit(Player player, Player[] players, Card playedCard, CardSuit leadingSuit) {
        if(playedCard.getSuit() != leadingSuit) {
            this.voidSuits.computeIfAbsent(player.getID(), k -> new HashSet<>()).add(leadingSuit);
        }
        if(player.getHand().isEmpty()) return;
        for(CardSuit cs : CardSuit.values()) {
            long playerSuitCount = player.getHand().stream().filter( c -> c.getSuit() == cs).count();
            long playedSuitCount = this.playedCards.values().stream().flatMap(List::stream).filter( c -> c.getSuit() == cs).count();
            if (playedSuitCount==13) {
                for(Player p : players) {
                    this.voidSuits.computeIfAbsent(p.getID(), k -> new HashSet<>()).add(cs);
                }
            }
            else if((13-playedSuitCount)==playerSuitCount) {
                for(Player p : players) {
                    if(p.equals(player)) continue;
                    this.voidSuits.computeIfAbsent(p.getID(), k -> new HashSet<>()).add(cs);
                }
            }
        }
    }

    /**
     * List of all played cards in a round.
     *
     * @return List of all played cards
     */
    public List<Card> getAllPlayedCards() {
        return playedCards.values().stream().flatMap(List::stream).collect(Collectors.toList());
    }

    /**
     * Says if a card has already been played in a round.
     * In other words if anyone can still have the card.
     *
     * @return true if it was, else false
     */
    public boolean playedCardsContain(Card card) {
        for(Card c : getAllPlayedCards()) {
            if(c.equals(card)) return true;
        }
        return false;
    }

    @Override
    public String toString(){
        StringBuilder str = new StringBuilder();
        for(int i : this.playedCards.keySet()){
            str.append("Player ID#").append(i).append(" played cards:\n");
            str.append(playedCards.get(i)).append(" void suits:\n");
            str.append(voidSuits.get(i)).append("\n");
        }
        return str.toString();
    }

    public void print(Player[] players) {
        for(Player player : players) {
            if (playedCards.containsKey(player.getID())) {
                System.out.println(player.getPlayerName() + " played cards: ");
                System.out.println(playedCards.get(player.getID()));
            }
            if (voidSuits.containsKey(player.getID())) {
                System.out.println(player.getPlayerName() + " void suits: ");
                System.out.println(voidSuits.get(player.getID()));
            }
        }
    }

    public void clear() {
        this.playedCards.clear();
        this.voidSuits.clear();
    }
}
