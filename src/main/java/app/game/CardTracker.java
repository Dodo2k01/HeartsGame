package app.game;

import java.util.*;
import java.util.stream.Collectors;

public class CardTracker implements Cloneable {

  private Map<Integer, List<Card>> playedCards = new HashMap<>();
  private Map<Integer, Set<CardSuit>> voidSuits = new HashMap<>();
  private Map<Integer, List<Card>> discardedCards = new HashMap<>();
  private Map<Integer, List<Card>> passedCards = new HashMap<>();

  public CardTracker() {}

  @Override
  public CardTracker clone() throws CloneNotSupportedException {
    CardTracker copy = (CardTracker) super.clone();
    copy.playedCards =
        this.playedCards.entrySet().stream()
            .collect(
                Collectors.toMap(
                    Map.Entry::getKey, // player
                    e -> new ArrayList<>(e.getValue()) // deep copy of cards list
                    ));
    copy.voidSuits =
        this.voidSuits.entrySet().stream()
            .collect(
                Collectors.toMap(
                    Map.Entry::getKey, // player
                    e -> new HashSet<>(e.getValue()) // deep copy of hashmap
                    ));
    return copy;
  }

  /**
   * Get all known cards in a game from a player's perspective.
   *
   * @param player player from which perspective card tracker looks.
   * @return concat list of all played cards and cards in the player's hand
   */
  public List<Card> getKnownCards(Player player) {
    List<Card> knownCards = new ArrayList<>(52);
    knownCards.addAll(player.getHand());
    for (List<Card> value : playedCards.values()) {
      knownCards.addAll(value);
    }
    // Cards we passed away
    // We know where these are (we gave them to someone), so they are "Known"
    if (passedCards.containsKey(player.getID())) {
      knownCards.addAll(passedCards.get(player.getID()));
    }
    return knownCards;
  }

    /**
   * Call after the passing phase is complete.
   * Stores the cards a player gave away so they remain "known".
   * * @param player The player who gave the cards.
   * @param cardsGiven The list of 3 cards passed away.
   */
    public void setPassedCards(Player player, List<Card> cardsGiven) {
      if (cardsGiven == null || cardsGiven.isEmpty()) return;
      // Store a copy of the list to prevent external modification issues
      this.passedCards.put(player.getID(), new ArrayList<>(cardsGiven));
  }
  
  /**
   * Gets all the unused cards of a specified suit and returns them sorted from highest to lowest
   *
   * @param desiredSuit suit we filter for and sort
   * @return List<Cards> of desired suit from highest to lowest remaining in the game (this.hand
   *     cards are excluded)
   */
  public List<Card> getRemainingCardsSuit(CardSuit desiredSuit, Player player) {
    Set<Card> knownCardsSet = new HashSet<>(this.getKnownCards(player));

    List<Card> remainingCards = UtilsCards.getFullDeck();

    remainingCards.removeIf(c -> c.getSuit() != desiredSuit || knownCardsSet.contains(c));

    UtilsCards.sortCards(remainingCards);
    return remainingCards;
  }

  /**
   * Get the map with playedCards of each player.
   *
   * @return Map<Player, List<Card>> with played cards
   */
  public Map<Integer, List<Card>> getPlayedCards() {
    return playedCards;
  }

  /**
   * Get the suits players are void in
   *
   * @return Map<Player, Set<CardSuit>> with played cards
   */
  public Map<Integer, Set<CardSuit>> getVoidSuits() {
    return voidSuits;
  }

  /**
   * Get the cards the player discarded and passed to the next player!
   *
   * @return Map<Player, List<Card> with discarded cards
   */
  public Map<Integer, List<Card>> getDiscardedCards() {
    return discardedCards;
  }

  public long getVoidSuitsMask(Player player) {
    long mask = 0L;
    for (CardSuit suit : voidSuits.getOrDefault(player.getID(), EnumSet.noneOf(CardSuit.class))) {
      mask |= 1L << suit.ordinal();
    }
    return mask;
  }

  public long getPlayedCardsMask(Player player) {
    long mask = 0L;
    for (Card card : playedCards.getOrDefault(player.getID(), Collections.emptyList())) {
      mask |= 1L << card.toIndex();
    }
    return mask;
  }

  private void setPlayedCardsFromMask(Player player, long mask) {
    List<Card> cards = this.playedCards.computeIfAbsent(player.getID(), k -> new ArrayList<>());
    cards.clear();
    while (mask != 0) {
      int i = Long.numberOfTrailingZeros(mask);
      cards.add(Card.getByIndex(i));
      mask &= ~(1L << i);
    }
  }

  private void setVoidSuitsFromMask(Player player, long mask) {
    Set<CardSuit> voidSuits =
        this.voidSuits.computeIfAbsent(player.getID(), k -> EnumSet.noneOf(CardSuit.class));
    voidSuits.clear();
    for (CardSuit suit : CardSuit.values()) {
      // If the bit at this suit's ordinal is 1...
      if ((mask & (1L << suit.ordinal())) != 0) {
        voidSuits.add(suit);
      }
    }
  }

  public void setCardTrackerFromMask(
      Player[] players, long[] voidSuitMask, long[] playedCardsMask) {
    for (int i = 0; i < players.length; i++) {
      setVoidSuitsFromMask(players[i], voidSuitMask[i]);
      setPlayedCardsFromMask(players[i], playedCardsMask[i]);
    }
  }

  public void resetBeforeRound(Player[] players) {
    this.playedCards.clear();
    this.voidSuits.clear();
    this.discardedCards.clear();
    this.passedCards.clear();
    for (Player player : players) {
      this.playedCards.put(player.getID(), new ArrayList<>());
      this.voidSuits.put(player.getID(), new HashSet<>());
      this.discardedCards.put(player.getID(), new ArrayList<>());
      this.passedCards.put(player.getID(), new ArrayList<>());
    }
  }

  public void updateCard(Player player, Card playedCard) {
    this.playedCards.computeIfAbsent(player.getID(), k -> new ArrayList<>()).add(playedCard);
  }

  // It only works correctly for a full deck of 52 cards
  public void updateVoidSuit(
      Player player, Player[] players, Card playedCard, CardSuit leadingSuit) {
    if (playedCard.getSuit() != leadingSuit) {
      this.voidSuits.computeIfAbsent(player.getID(), k -> new HashSet<>()).add(leadingSuit);
    }
    List<Card> knownCards = this.getKnownCards(player);
    int count = 0;
    for (Card card : knownCards) {
      if (card.getSuit() == leadingSuit) {
        count++;
      }
      if (count == 13) {
        for (Player p : players) {
          if (p.equals(player)) {
            continue;
          }
          this.voidSuits.computeIfAbsent(p.getID(), k -> new HashSet<>()).add(leadingSuit);
        }
        break;
      }
    }
  }

  public void updateDiscards(Player player, Card discardedCard) {
    this.discardedCards.computeIfAbsent(player.getID(), k -> new ArrayList<>()).add(discardedCard);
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
   * Says if a card has already been played in a round. In other words if anyone can still have the
   * card.
   *
   * @return true if it was, else false
   */
  public boolean playedCardsContain(Card card) {
    for (Card c : getAllPlayedCards()) {
      if (c.equals(card)) return true;
    }
    return false;
  }

  @Override
  public String toString() {
    StringBuilder str = new StringBuilder();
    for (int i : this.playedCards.keySet()) {
      str.append("Player ID#").append(i).append(" played cards:\n");
      str.append(playedCards.get(i)).append(" void suits:\n");
      str.append(voidSuits.get(i)).append("\n");
    }
    return str.toString();
  }
}
