package app.game.ComputerPlayer;

import app.game.*;
import app.game.Game.Game;

import java.util.ArrayList;
import java.util.List;

public class GameSimulation extends Game {

    public GameSimulation(Player[] players) {
        super(players);
    }

    /**
     * Plays a trick of hearts.
     */
    @Override
    public void playTrick() {
        this.pile.clear();

        if (this.trickNumber == 0) {
            // For the first trick, the player with a two of clubs
            Card twoOfClubs = new Card(CardSuit.CLUBS, CardRank.TWO);
            for (int i = 0; i < this.players.length; i++) {
                if (this.players[i].hasCard(twoOfClubs)) {
                    this.firstPlayerOffset = i;
                    break;
                }
            }
        }
        CardSuit suit = null;
        // Play the trick
        for (int i = 0; i < this.players.length; i++) {
            int currentPlayerIdx = (this.firstPlayerOffset + i) % this.players.length;
            Player player = this.players[currentPlayerIdx];
            Card playedCard = player.playTurn(this);

            if (playedCard == null || !this.ruleSet.canPlayCard(this, player, playedCard)) {
                System.out.println("Played card " + playedCard);
                System.out.println("Pile :" + this.pile.toString());
                System.out.println(this.trickNumber);
                System.out.println(player.getPlayerName() +" hand: "+player.getHand().toString());
                List<Card> legalMoves = new ArrayList<>();
                for (Card c : player.getHand()) {
                    boolean canPlayC = this.getRuleSet().canPlayCard(this, player, c);
                    if (canPlayC) legalMoves.add(c);
                }
                System.out.println("Legal moves: " + legalMoves.toString());
                throw new IllegalStateException(
                        "The player tried to play a card that they do not have or that they cannot play.");
            }
            player.removeCard(playedCard);
            this.pile.add(playedCard);
            if (this.pile.size() == 1) suit = this.pile.get(0).getSuit();
            this.cardTracker.updateCard(player, playedCard);
            this.cardTracker.updateVoidSuit(player, this.players, playedCard, suit);
            if (playedCard.getSuit() == CardSuit.HEARTS) {
                this.heartsBroken = true;
            }
        }
        // Gets the player who played the highest card of that suit
        int highestValue = 0;
        int winnerIndex = 0;
        for (int i = 0; i < this.pile.size(); i++) {
            Card card = this.pile.get(i);
            if (card.getSuit() != suit) continue;
            byte value = card.getRank() == CardRank.ACE ? 14 : card.getRank().getValue();
            if (value <= highestValue) continue;
            highestValue = value;
            winnerIndex = (firstPlayerOffset + i) % this.players.length;
        }

        // Give penalty to the winner of the trick
        this.players[winnerIndex].getCollectedCards().addAll(this.pile);

//        int penaltyPoints = this.pile.stream().mapToInt(this.ruleSet::getPenalty).sum();
//        if (penaltyPoints != 0) {
//            this.players[winnerIndex].givePenalty(penaltyPoints);
//        }

        // The winner of the trick is the one to begin in the next trick
        this.firstPlayerOffset = winnerIndex;
    }
    /** Plays a round of hearts. */
    @Override
    public void playRound() {
        this.trickNumber = 0;
        this.heartsBroken = false;
        this.cardTracker.clear();
        this.distributeDeck();

        this.discardPhase = true;
        // Get the discards
        ArrayList<ArrayList<Card>> discards = new ArrayList<>();
        for (Player player : this.players) {
            ArrayList<Card> playerDiscards = new ArrayList<>();
            for (int x = 0; x < 3; x++) {
                if (this.stop) return;
                Card card = player.playTurn(this);
                if (!player.hasCard(card))
                    throw new IllegalStateException(
                            "The player tried to discard a card that they do not have.");
                player.removeCard(card);
                playerDiscards.add(card);
            }
            discards.add(playerDiscards);
        }

        // Pass the discards to the next player
        for (int i = 0; i < this.players.length; i++) {
            this.players[(i + 1) % this.players.length].addCards(discards.get(i));
        }
        this.discardPhase = false;

        while (!this.stop) {
            this.playTrick();
            if (this.players[0].getHand().isEmpty()) {
                break;
            }
            this.trickNumber++;
        }
    }
    /** Plays a game of cards. */
    @Override
    public void playGame() {
        this.roundNumber = 0;
        while (!this.stop) {
            this.playRound();
            // Apply penalties at the end of the round
            for (Player player : this.players) {
                int penalty = this.ruleSet.getPenalty(this, player);
//                System.out.println(player.getCollectedCards());
                player.givePenalty(penalty);
            }

            // Reset collected cards
            for (Player player : this.players) {
                player.clearCollectedCards();
            }

            if (this.ruleSet.isGameOver(this)) {
                int[] scores = new int[this.players.length];
                for (int i = 0; i < this.players.length; i++) {
                    scores[i] = this.players[i].getScore();
                }
                this.stop = true;
            }
            this.roundNumber++;
            System.out.printf("Round %d scores: \n", this.roundNumber);
            for (Player player : this.players) {System.out.printf("Player %s score: %d\n", player.getPlayerName(), player.getScore());}
            if(this.roundNumber == 13) this.stop = true;
        }
    }
}
