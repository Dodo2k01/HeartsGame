package app.game;

import app.game.GameState.Game;
import app.game.GameState.GameDataHolder;
import app.game.GameState.GameSimulation;

import java.util.*;

public class Determinize {
    final GameSimulation game;
    final GameDataHolder gameData;
    final int myIdx;
    final Player player;
    final long[] assignmentCardsMask;
    final long[] domainCardMask;
    public final long remainingCardsMask;
    final int[] targetHandCounts;
    int[] sortedDeckIndices;



    public Determinize(Game state, Player player) throws CloneNotSupportedException {
        int idx = -1;
        for (int i = 0; i<state.getPlayers().length; i++) {
            if (state.getPlayers()[i].equals(player)) {idx = i;break;}
        }
        if (idx == -1) {throw new IllegalStateException("Player not found in the game");}
        else this.myIdx = idx;
        this.game = new GameSimulation(state);
        this.game.setIsmcts(true);
        this.gameData = this.game.saveState();
        this.player = player;
        long knownCardMaskTmp = 0L;
//        knownCardMaskTmp |= this.gameData.playedCol()[idx];
        for (long mask : this.gameData.playedCardsMask()) {
            knownCardMaskTmp |= mask;
        }
        knownCardMaskTmp |= this.gameData.playerHandMasks()[idx];
        long fullDeckMask = (1L << 52) - 1;
        this.remainingCardsMask = fullDeckMask & ~knownCardMaskTmp;
        this.assignmentCardsMask = new long[state.getPlayers().length];
        Arrays.fill(assignmentCardsMask, 0L);
        long[] domainCardMaskTmp = new long[state.getPlayers().length];
        Arrays.fill(domainCardMaskTmp, this.remainingCardsMask);
        long[] voidSuitsMask = this.gameData.voidSuitsMasks();
        for (int i = 0; i < state.getPlayers().length; i++) {
            if(i == idx) continue;
            if (voidSuitsMask[i] == 0L) continue;
            for (CardSuit suit : CardSuit.values()) {
                if ((voidSuitsMask[i] & (1L << suit.ordinal())) != 0) {
                    // Remove that suit from the domain
                    domainCardMaskTmp[i] &= ~Card.SUIT_MASKS[suit.ordinal()];
                }
            }
        }
        int slots = 0;
        this.domainCardMask = domainCardMaskTmp;
//        //
//        @SuppressWarnings("unchecked")
//        List<Integer>[] buckets = (List<Integer>[]) new List[5];
//        for (int i=0; i<5; i++) buckets[i] = new ArrayList<>();
//
//        // Iterate all 52 bits
//        for (int cardIdx = 0; cardIdx < 52; cardIdx++) {
//            long cardBit = 1L << cardIdx;
//
//            // Check if this card is in the remaining deck
//            if ((this.remainingCardsMask & cardBit) == 0) continue;
//
//            // Count how many players can take this card
//            int count = 0;
//            for (int i = 0; i < state.getPlayers().length; i++) {
//                if (i == idx) continue; // Skip me
//                if ((this.domainCardMask[i] & cardBit) != 0) {
//                    count++;
//                }
//            }
//
//            // Add to appropriate bucket (Difficulty = Count)
//            buckets[count].add(cardIdx);
//        }
//        List<Integer> finalDeckOrder = new ArrayList<>();
//
//        for (int count = 0; count < 5; count++) {
//            List<Integer> bucket = buckets[count];
//            if (!bucket.isEmpty()) {
//                Collections.shuffle(bucket); // Randomize within same difficulty!
//                finalDeckOrder.addAll(bucket);
//            }
//        }
//
//        // --- STEP 3: Store as int[] for fast recursion ---
//        this.sortedDeckIndices = finalDeckOrder.stream().mapToInt(i -> i).toArray();
//        shuffleAndSetDeckIndices();
        this.targetHandCounts = new int[state.getPlayers().length];
        long[] hands = this.gameData.playerHandMasks();
        for (int i = 0; i < hands.length; i++) {
            if (i == idx) continue;
            int count = Long.bitCount(hands[i]);
            this.targetHandCounts[i] = count;
            slots += count;
        }
        if (slots != Long.bitCount(this.remainingCardsMask)) {
            throw new IllegalStateException("The number of cards to be distributed and the targets don't match!");
        }
    }

    private void shuffleAndSetDeckIndices() {
        //
        @SuppressWarnings("unchecked")
        List<Integer>[] buckets = (List<Integer>[]) new List[5];
        for (int i=0; i<5; i++) buckets[i] = new ArrayList<>();

        // Iterate all 52 bits
        for (int cardIdx = 0; cardIdx < 52; cardIdx++) {
            long cardBit = 1L << cardIdx;

            // Check if this card is in the remaining deck
            if ((this.remainingCardsMask & cardBit) == 0) continue;

            // Count how many players can take this card
            int count = 0;
            for (int i = 0; i < this.game.getPlayers().length; i++) {
                if (i == this.myIdx) continue; // Skip me
                if ((this.domainCardMask[i] & cardBit) != 0) {
                    count++;
                }
            }

            // Add to appropriate bucket (Difficulty = Count)
            buckets[count].add(cardIdx);
        }
        List<Integer> finalDeckOrder = new ArrayList<>();

        for (int count = 0; count < 5; count++) {
            List<Integer> bucket = buckets[count];
            if (!bucket.isEmpty()) {
                Collections.shuffle(bucket); // Randomize within same difficulty!
                finalDeckOrder.addAll(bucket);
            }
        }
        this.sortedDeckIndices = finalDeckOrder.stream().mapToInt(i -> i).toArray();
    }
    public boolean randomnessPossible(){
        long seenBits = 0L;
        long intersectionBits = 0L;
        for (int i = 0; i < this.game.getPlayers().length; i++) {
            if (i == this.myIdx) continue;
            long playerPossibleCards = this.domainCardMask[i] & this.remainingCardsMask;
            intersectionBits |= (seenBits & playerPossibleCards);
            seenBits |= playerPossibleCards;
        }
        return intersectionBits != 0L;
    }

//    public GameSimulation determinize() throws CloneNotSupportedException, IllegalStateException {
//        this.game.restoreState(this.gameData);
//        Arrays.fill(this.assignmentCardsMask, 0L);
//        if(distributeCards(this.remainingCardsMask)){
//            //assign cards from mask
//            Player[] players = this.game.getPlayers();
//            for (int i = 0; i < players.length; i++) {
//                if (i == this.myIdx) continue;
//                player.setHandFromMask(this.assignmentCardsMask[i]);
//            }
//            return this.game;
//        }
//        else throw new IllegalStateException("Could not distribute cards! Impossible state.");
//    }
    public GameSimulation determinize() throws IllegalStateException {
        this.game.restoreState(this.gameData);
        Arrays.fill(this.assignmentCardsMask, 0L);
        //Call with index 0
        shuffleAndSetDeckIndices();
        if(distributeCards(0)){
            //assign cards from mask
            Player[] players = this.game.getPlayers();
            for (int i = 0; i < players.length; i++) {
                if (i == this.myIdx) continue;
                players[i].setHandFromMask(this.assignmentCardsMask[i]);
            }
            return this.game;
        }
        else throw new IllegalStateException("Could not distribute cards! Impossible state.");
    }

    // CHANGED: Accepts int index instead of long mask
    private boolean distributeCards(int deckIndex){
        if(deckIndex >= this.sortedDeckIndices.length) {
            return true;
        }
        // Determine next card from sorted array
        int cardIdx = this.sortedDeckIndices[deckIndex];
        long cardMasked = 1L << cardIdx;

        // Look for candidates for this card
        int[] candidatesIndexes = new int[this.game.getPlayers().length-1];
        int count = 0;
        for (int i = 0; i < this.game.getPlayers().length; i++) {
            if(i==this.myIdx) continue;
            // If (Domain & Card) is 0, it means this card is forbidden.
            if((this.domainCardMask[i] & cardMasked) == 0) {
                continue;
            }
            //If the # of cards already assigned equals the goal # of cards continue
            if(Long.bitCount(this.assignmentCardsMask[i]) >= this.targetHandCounts[i]) {
                continue;
            }
            candidatesIndexes[count++] = i;
        }
        //Sort with bubble sort
        for(int i=0; i<count-1; i++) {
            for(int j=0; j<count-i-1; j++) {
                int pA = candidatesIndexes[j];
                int pB = candidatesIndexes[j+1];

                int spaceA = this.targetHandCounts[pA] - Long.bitCount(assignmentCardsMask[pA]);
                int spaceB = this.targetHandCounts[pB] - Long.bitCount(assignmentCardsMask[pB]);

                if(spaceB > spaceA) { // Swap
                    candidatesIndexes[j] = pB;
                    candidatesIndexes[j+1] = pA;
                }
            }
        }
        //Trying to give the card to the player with the most space
        for (int i=0; i<count; i++) {
//            System.out.println("Player with index i = " + i + " is being tested");
            int pIdx = candidatesIndexes[i];
            //Adding the card to players hands
            this.assignmentCardsMask[pIdx] |= cardMasked;

            // Recurse to next index
            int nextIdx = deckIndex+1;
//            System.out.println("Card with index i = " + nextIdx + " will be tested next iteration");
            if(distributeCards(nextIdx)) {return true;}
            else {
                this.assignmentCardsMask[pIdx] &= ~cardMasked;
            }
        }
        //Everyone tried and the backtracking failed
        return false;
    }

//    private boolean distributeCards(int currentDeck){
//        if(currentDeck == 0) return true;
//        //Determine next card and update the deck
//        int cardIdx = Long.numberOfTrailingZeros(currentDeck);
//        long cardMasked = 1L << cardIdx;
//        long updatedDeckMask = currentDeck & ~cardMasked;
//        //Look for candidates for this card
//        int[] candidatesIndexes = new int[this.game.getPlayers().length-1];
//        int count = 0;
//        for (int i = 0; i < this.game.getPlayers().length; i++) {
//            if(i==this.myIdx) continue;
//            // If (Domain & Card) is 0, it means this card is forbidden.
//            if((this.domainCardMask[i] & cardMasked) == 0) continue;
//            //If the # of cards already assigned equals the goal # of cards continue
//            if(Long.bitCount(this.assignmentCardsMask[i]) >= this.targetHandCounts[i]) continue;
//            candidatesIndexes[count++] = i;
//        }
//        //Sort with bubble sort for faster backtracking solution (More space for cards goes first)
//        for(int i=0; i<count-1; i++) {
//            for(int j=0; j<count-i-1; j++) {
//                int pA = candidatesIndexes[j];
//                int pB = candidatesIndexes[j+1];
//
//                int spaceA = this.targetHandCounts[pA] - Long.bitCount(assignmentCardsMask[pA]);
//                int spaceB = this.targetHandCounts[pB] - Long.bitCount(assignmentCardsMask[pB]);
//
//                if(spaceB > spaceA) { // Swap
//                    candidatesIndexes[j] = pB;
//                    candidatesIndexes[j+1] = pA;
//                }
//            }
//        }
//        //Trying to give the card to the player with the most space
//        for (int i=0; i<count; i++) {
//            int pIdx = candidatesIndexes[i];
//            //Adding the card to players hands
//            this.assignmentCardsMask[pIdx] |= cardMasked;
//            if(distributeCards(updatedDeckMask)) {return true;}
//            else this.assignmentCardsMask[pIdx] &= ~cardMasked;
//        }
//        //Everyone tried and the backtracking failed
//        return false;
//    }
}
