package app.game.ISMCTSPlayer;

import app.game.*;
import app.game.GameState.Game;
import app.game.GameState.GameSimulation;
import app.game.ISMCTSPlayer.Strategies.MoveStrategy;
import app.game.ISMCTSPlayer.Strategies.RandomMoveStrategy;
import app.game.RuleBased.RuleBasedPlayer;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

//ISMCTS inspired by https://github.com/melvinzhang/ismcts/blob/master/ISMCTS.py#L289


public class ISMCTS {
    private int itermax = 5000;
    private double explorationConstant = 0.7;
    private int threadCount = Runtime.getRuntime().availableProcessors();
    private MoveStrategy rolloutStrategy = new RandomMoveStrategy();

    public ISMCTS() {}

    public ISMCTS(int itermax) {
        this.itermax = itermax;
    }

    public ISMCTS(int itermax, double explorationConstant) {
        this.itermax = itermax;
        this.explorationConstant = explorationConstant;
    }

    public ISMCTS(int itermax, double explorationConstant, int threadCount) {
        this.itermax = itermax;
        this.explorationConstant = explorationConstant;
        this.threadCount = Math.min(threadCount, Runtime.getRuntime().availableProcessors());
    }

    public ISMCTS(int itermax, double explorationConstant, int threadCount, MoveStrategy rolloutStrategy) {
        this.itermax = itermax;
        this.explorationConstant = explorationConstant;
        this.threadCount = Math.min(threadCount, Runtime.getRuntime().availableProcessors());
        this.rolloutStrategy = rolloutStrategy;
    }

    public Card evaluate(Game game, Player rootPlayer) {
        Node[] results = new Node[threadCount];
        Thread[] threads = new Thread[threadCount];

        //Start threads
        for (int i = 0; i < threadCount; i++) {
            final int idx = i;
            threads[i] = new Thread(()-> { try{
                results [idx] = runISMCTS(game, rootPlayer);
            }
            catch (Exception e) {
                e.printStackTrace();
            }
            });
            threads[i].start();
        }

        //Wait until all threads are finished
        for (int i = 0; i < threadCount; i++) {
            try {
                threads[i].join(); // Blocks until thread[i] is done
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        //Combine the results from the threads
        Map<Card, Integer> cardVisits = new HashMap<>();

        for (Node rootNode : results) {
            if (rootNode == null) {continue;}
            for (Node child : rootNode.getChildNodes()) {
                cardVisits.merge(child.getMove(), child.getVisits(), Integer::sum);
            }
        }

        return cardVisits.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .orElseThrow(() -> new IllegalStateException("No moves found!"))
                .getKey();
    }

    private Node runISMCTS(Game game, Player rootPlayer) throws CloneNotSupportedException {
        Determinize d = new Determinize(game, rootPlayer);
        Node root = new Node(null, null, null);

        for (int i = 0; i < itermax; i++) {
            GameSimulation state = d.determinize();
            for(int j = 0; j<10; j++){
                Node currentNode = root;
                GameSimulation rolloutState = state.clone();
                Player currentPlayer = rolloutState.getCurrentPlayerToMove();
                //Node is fully expanded(all children) and not terminal state
                while (currentNode.getUntriedCards(rolloutState.getRuleSet().getLegalMoves(rolloutState, currentPlayer)).isEmpty()
                        && !currentNode.getChildNodes().isEmpty()) {
                    var legalMoves = rolloutState.getRuleSet().getLegalMoves(rolloutState, currentPlayer);
                    Node nextNode = currentNode.selectChildUCB(legalMoves, explorationConstant);
                    if (nextNode == null) break;
                    currentNode = nextNode;
                    Card chosenCard = currentNode.getMove();
                    rolloutState.playCard(currentPlayer, chosenCard);
                    currentPlayer = rolloutState.getCurrentPlayerToMove();
                }
                //Expand
                List<Card> untriedMoves = currentNode.getUntriedCards(rolloutState.getRuleSet().getLegalMoves(rolloutState, currentPlayer));

                if (!untriedMoves.isEmpty()) {
                    Card chosenCard = rolloutStrategy.pickCard(rolloutState, currentPlayer, untriedMoves);
                    rolloutState.playCard(currentPlayer, chosenCard);
                    currentNode = currentNode.addChild(chosenCard, currentPlayer);
                    currentPlayer = rolloutState.getCurrentPlayerToMove();
                }

                //Simulate randomly the beginning from the last known state
                while(Arrays.stream(rolloutState.getPlayers()).anyMatch(p -> !p.getHand().isEmpty())) {
                    var legalMoves = rolloutState.getRuleSet().getLegalMoves(rolloutState, currentPlayer);
                    var chosenCard = rolloutStrategy.pickCard(rolloutState, currentPlayer, legalMoves);
                    rolloutState.playCard(currentPlayer, chosenCard);
                    currentPlayer = rolloutState.getCurrentPlayerToMove();
                }
                while (currentNode != null){
                    currentNode.update(rolloutState);
                    if (currentNode.getParent() == null) {break;}
                    currentNode = currentNode.getParent();
                }
            }

        }

        /*
        We select the move with the highest visit count because, in ISMCTS, the number of visits
        represents the algorithm's accumulated confidence that a move is superior, making it a more
        robust metric than average score which can be skewed by low sample sizes.
         */

        return root;
    }

}
