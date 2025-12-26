package app.game.ISMCTSPlayer;

import app.game.*;
import app.game.GameState.Game;
import app.game.GameState.GameSimulation;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class ISMCTS {
    private int itermax = 5000;
    private double explorationConstant = 0.7;
    private final Random rnd = new Random();
//    private int threadCount = Runtime.getRuntime().availableProcessors();

    public ISMCTS() {}

    public ISMCTS(int itermax) {
        this.itermax = itermax;
    }

    public ISMCTS(int itermax, double explorationConstant) {
        this.itermax = itermax;
        this.explorationConstant = explorationConstant;
    }

    public Card evaluate(Game game, Player rootPlayer) throws CloneNotSupportedException {
        Determinize d = new Determinize(game);
        Node root = new Node(null, null, null);

        for (int i = 0; i < itermax; i++) {
            Node currentNode = root;
            GameSimulation state = d.determinize(rootPlayer);
            Player currentPlayer = state.getCurrentPlayerToMove();

            //Node is fully expanded(all children) and not terminal state
            while (currentNode.getUntriedCards(state.getRuleSet().getLegalMoves(state, currentPlayer)).isEmpty()
                    && !currentNode.getChildNodes().isEmpty()) {
                    var legalMoves = state.getRuleSet().getLegalMoves(state, currentPlayer);
                    Node nextNode = currentNode.selectChildUCB(legalMoves, explorationConstant);
                    if (nextNode == null) break;
                    currentNode = nextNode;
                    Card chosenCard = currentNode.getMove();
                    state.playCard(currentPlayer, chosenCard);
                    currentPlayer = state.getCurrentPlayerToMove();
            }
            //Expand
            List<Card> untriedMoves = currentNode.getUntriedCards(state.getRuleSet().getLegalMoves(state, currentPlayer));

            if (!untriedMoves.isEmpty()) {
                Card chosenCard = untriedMoves.get(rnd.nextInt(untriedMoves.size()));
                state.playCard(currentPlayer, chosenCard);
                currentNode = currentNode.addChild(chosenCard, currentPlayer);
                currentPlayer = state.getCurrentPlayerToMove();
            }

            //Simulate randomly the beginning from the last known state
            while(Arrays.stream(state.getPlayers()).anyMatch(p -> !p.getHand().isEmpty())) {
                var legalMoves = state.getRuleSet().getLegalMoves(state, currentPlayer);
                var chosenCard = legalMoves.get(rnd.nextInt(legalMoves.size()));
                state.playCard(currentPlayer, chosenCard);
                currentPlayer = state.getCurrentPlayerToMove();
            }
            while (currentNode != null){
                currentNode.update(state);
                if (currentNode.getParent() == null) {break;}
                currentNode = currentNode.getParent();
            }
        }
        /*
        We select the move with the highest visit count because, in ISMCTS, the number of visits
        represents the algorithm's accumulated confidence that a move is superior, making it a more
        robust metric than average score which can be skewed by low sample sizes.
         */
        return root.getChildNodes().stream()
                .max(Comparator.comparing(Node::getVisits))
                .orElseThrow(() -> new IllegalStateException("No moves found!"))
                .getMove();
    }

}
