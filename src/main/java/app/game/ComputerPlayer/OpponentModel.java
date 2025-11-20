package app.game.ComputerPlayer;

import app.game.Card;
import app.game.CardSuit;
import app.game.Player;

import java.util.*;

public class OpponentModel {
    // Track suits that a player is void in
    private final Map<Player, Set<CardSuit>> voidSuits = new HashMap<>();
    // Set of all cards that have been played
    private final Set<Card> playedCards = new HashSet<>();
    // All players except self
    private final List<Player> opponents;
    // Self player
    private final Player self;

    public OpponentModel(List<Player> allPlayers, Player self) {
        this.self = self;
        this.opponents = new ArrayList<>(allPlayers);
        this.opponents.remove(self);
        for (Player p : opponents) {
            voidSuits.put(p, new HashSet<>());
        }
    }

    /**
     * Call this at the end of every trick, passing the cards played and their players.
     */
    public void update(List<Player> playersOrder, List<Card> cardsPlayed) {
        CardSuit ledSuit = null;
        if (!cardsPlayed.isEmpty()) {
            ledSuit = cardsPlayed.get(0).getSuit();
        }
        // For each card played, check if that player is void in led suit
        for (int i = 0; i < playersOrder.size(); i++) {
            Player p = playersOrder.get(i);
            Card c = cardsPlayed.get(i);
            playedCards.add(c);
            if (!p.equals(self)) {
                // If did NOT follow suit and not first to play --> void
                if (ledSuit != null && !c.getSuit().equals(ledSuit)) {
                    voidSuits.get(p).add(ledSuit);
                }
            }
        }
    }

    /**
     * Returns probability that player still has a card of the given suit.
     * Uses observed void info and suit distribution.
     */
    public double getProbability(Player opponent, CardSuit suit) {
        if (voidSuits.get(opponent).contains(suit)) {
            return 0.0;
        }
        // Estimate from remaining unseen cards
        int unseen = 52 - playedCards.size() - self.getHand().size();
        int suitLeft = 13; // Init number of cards per suit
        for (Card c : playedCards) {
            if (c.getSuit() == suit) suitLeft--;
        }
        for (Card c : (List<Card>) self.getHand()) {
            if (c.getSuit() == suit) suitLeft--;
        }
        int oppHand = opponent.getHand().size();
        if (unseen <= 0) return 0;
        return Math.min(1.0, (double) suitLeft / unseen * oppHand);
    }

    /**
     * Was opponent proven void in suit?
     */
    public boolean isVoid(Player opponent, CardSuit suit) {
        return voidSuits.get(opponent).contains(suit);
    }

    /**
     * Get all cards played so far.
     */
    public Set<Card> getPlayedCards() {
        return playedCards;
    }
}
