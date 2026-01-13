package app.game.ISMCTSPlayer;

import app.game.*;
import app.game.GameState.Game;
import app.game.GameState.GameSimulation;
import app.game.ISMCTSPlayer.Strategies.MoveStrategy;
import app.game.ISMCTSPlayer.Strategies.RandomMoveStrategy;
import app.game.ISMCTSPlayer.Strategies.RewardStrategy;
import app.game.ISMCTSPlayer.Strategies.StandardRewardStrategy;
import java.util.*;

// ISMCTS inspired by https://github.com/melvinzhang/ismcts/blob/master/ISMCTS.py#L289

public class ISMCTS {
  private int iterMaxPerCard = 500;
  private double explorationConstant = 0.7;
  private int threadCount = Runtime.getRuntime().availableProcessors();
  private MoveStrategy rolloutStrategy = new RandomMoveStrategy();
  private RewardStrategy myRewardStrategy = new StandardRewardStrategy();
  private RewardStrategy opponentRewardStrategy = new StandardRewardStrategy();

  public ISMCTS() {}

  public ISMCTS(int iterMaxPerCard) {
    this.iterMaxPerCard = iterMaxPerCard;
  }

  public ISMCTS(int iterMaxPerCard, double explorationConstant) {
    this.iterMaxPerCard = iterMaxPerCard;
    this.explorationConstant = explorationConstant;
  }

  public ISMCTS(int iterMaxPerCard, double explorationConstant, int threadCount) {
    this.iterMaxPerCard = iterMaxPerCard;
    this.explorationConstant = explorationConstant;
    this.threadCount = Math.min(threadCount, Runtime.getRuntime().availableProcessors());
  }

  public ISMCTS(
      int iterMaxPerCard,
      double explorationConstant,
      int threadCount,
      MoveStrategy rolloutStrategy) {
    this.iterMaxPerCard = iterMaxPerCard;
    this.explorationConstant = explorationConstant;
    this.threadCount = Math.min(threadCount, Runtime.getRuntime().availableProcessors());
    this.rolloutStrategy = rolloutStrategy;
  }

  public void setMyRewardStrategy(RewardStrategy myRewardStrategy) {
    this.myRewardStrategy = myRewardStrategy;
  }

  public RewardStrategy getMyRewardStrategy() {
    return this.myRewardStrategy;
  }

  public Card evaluate(Game game, Player rootPlayer) {
    var legalMoves = game.getRuleSet().getLegalMoves(game, rootPlayer);
    if (legalMoves.size() == 1) {
      return legalMoves.getFirst();
    }
    Node[] results = new Node[threadCount];
    Thread[] threads = new Thread[threadCount];

    // Start threads
    for (int i = 0; i < threadCount; i++) {
      final int idx = i;
      threads[i] =
          new Thread(
              () -> {
                try {
                  results[idx] = runISMCTS(game, rootPlayer);
                } catch (Exception e) {
                  e.printStackTrace();
                }
              });
      threads[i].start();
    }

    // Wait until all threads are finished
    for (int i = 0; i < threadCount; i++) {
      try {
        threads[i].join(); // Blocks until thread[i] is done
      } catch (InterruptedException e) {
        e.printStackTrace();
      }
    }
    // Combine the results from the threads
    Map<Card, Integer> cardVisits = new HashMap<>();

    for (Node rootNode : results) {
      if (rootNode == null) {
        continue;
      }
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

    // Dynamic iterations count for optimized, no overkill search
    int factor = this.iterMaxPerCard;
    int cards = rootPlayer.getHand().size();
    //        int minIter = 1000; // Never go below 1000 to ensure variance reduction needed for
    // determinizations
    //        int maxIter = this.itermax; // Cap at your original max

    int dynamicIterMax = Math.max(5000, cards * factor);

    for (int i = 0; i < dynamicIterMax; i++) {
      GameSimulation state = d.determinize();
      Node currentNode = root;
      Player currentPlayer = state.getCurrentPlayerToMove();
      // Node is fully expanded(all children) and not terminal state
      while (currentNode
              .getUntriedCards(state.getRuleSet().getLegalMoves(state, currentPlayer))
              .isEmpty()
          && !currentNode.getChildNodes().isEmpty()) {
        var legalMoves = state.getRuleSet().getLegalMoves(state, currentPlayer);
        Node nextNode = currentNode.selectChildUCB(legalMoves, explorationConstant);
        if (nextNode == null) break;
        currentNode = nextNode;
        Card chosenCard = currentNode.getMove();
        state.playCard(currentPlayer, chosenCard);
        currentPlayer = state.getCurrentPlayerToMove();
      }
      // Expand
      List<Card> untriedMoves =
          currentNode.getUntriedCards(state.getRuleSet().getLegalMoves(state, currentPlayer));

      if (!untriedMoves.isEmpty()) {
        Card chosenCard = rolloutStrategy.pickCard(state, currentPlayer, untriedMoves);
        state.playCard(currentPlayer, chosenCard);
        currentNode = currentNode.addChild(chosenCard, currentPlayer);
        currentPlayer = state.getCurrentPlayerToMove();
      }

      // Simulate randomly the beginning from the last known state
      while (Arrays.stream(state.getPlayers()).anyMatch(p -> !p.getHand().isEmpty())) {
        var legalMoves = state.getRuleSet().getLegalMoves(state, currentPlayer);
        var chosenCard = rolloutStrategy.pickCard(state, currentPlayer, legalMoves);
        state.playCard(currentPlayer, chosenCard);
        currentPlayer = state.getCurrentPlayerToMove();
      }
      while (currentNode != null) {
        currentNode.update(
            state,
            rootPlayer,
            d.getGameData().scores(),
            this.myRewardStrategy,
            this.opponentRewardStrategy);
        if (currentNode.getParent() == null) {
          break;
        }
        currentNode = currentNode.getParent();
      }

      if (i >= 100 && i % 100 == 0) {
        int remainingIterations = dynamicIterMax - i;
        if (canStopEarly(root, remainingIterations)) {
          root.normalizeVisits(dynamicIterMax);
          return root;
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

  private boolean canStopEarly(Node root, int remainingIterations) {
    List<Node> children = root.getChildNodes();
    if (children.size() < 2) {
      return false;
    }
    int maxVisits = -1;
    int secondMaxVisits = -1;
    for (Node child : children) {
      if (child.getVisits() > maxVisits) {
        secondMaxVisits = maxVisits;
        maxVisits = child.getVisits();
      } else if (child.getVisits() > secondMaxVisits) {
        secondMaxVisits = child.getVisits();
      }
    }
    return maxVisits > (secondMaxVisits + remainingIterations);
  }
}
