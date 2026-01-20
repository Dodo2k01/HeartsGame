package app.mcts;

import app.game.*;
import app.game.players.Player;
import app.game.state.Game;
import app.game.state.GameSimulation;
import app.mcts.strategies.move.MoveStrategy;
import app.mcts.strategies.move.RandomMoveStrategy;
import app.mcts.strategies.reward.RewardStrategy;
import app.mcts.strategies.reward.StandardRewardStrategy;
import java.util.*;

// ISMCTS inspired by https://github.com/melvinzhang/ismcts/blob/master/ISMCTS.py#L289

public class ISMCTS {
  private int iterMax = 50000;
  private double explorationConstant = 1.4;
  private int threadCount = Runtime.getRuntime().availableProcessors();
  private MoveStrategy rolloutStrategy = new RandomMoveStrategy();
  private RewardStrategy myRewardStrategy = new StandardRewardStrategy();
  private RewardStrategy opponentRewardStrategy = new StandardRewardStrategy();

  public ISMCTS() {}

  public ISMCTS(int iterMax) {
    this.iterMax = iterMax;
  }

  public ISMCTS(int iterMax, double explorationConstant) {
    this.iterMax = iterMax;
    this.explorationConstant = explorationConstant;
  }

  public ISMCTS(int iterMax, double explorationConstant, int threadCount) {
    this.iterMax = iterMax;
    this.explorationConstant = explorationConstant;
    this.threadCount = Math.min(threadCount, Runtime.getRuntime().availableProcessors());
  }

  public ISMCTS(
      int iterMax, double explorationConstant, int threadCount, MoveStrategy rolloutStrategy) {
    this.iterMax = iterMax;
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
    Map<Card, Double> cardVisits = new HashMap<>();

    for (Node rootNode : results) {
      if (rootNode == null || rootNode.getVisits() == 0) {
        continue;
      }
      double totalVisits = rootNode.getVisits();
      for (Node child : rootNode.getChildNodes()) {
        double score = (double) child.getVisits() / totalVisits;
        cardVisits.merge(child.getMove(), score, Double::sum);
      }
    }
    double max = Integer.MIN_VALUE;
    Card best = null;
    for (Map.Entry<Card, Double> entry : cardVisits.entrySet()) {
      double val = entry.getValue();
      if (val > max) {
        max = val;
        best = entry.getKey();
      }
    }
    if (best == null) {
      throw new IllegalStateException("No moves found!");
    }
    return best;
  }

  private Node runISMCTS(Game game, Player rootPlayer) throws CloneNotSupportedException {
    Determinize d = new Determinize(game, rootPlayer, "ISMCTS");
    Node root = new Node(null, null, null);

    for (int i = 0; i < this.iterMax; i++) {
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
        if (state.getRuleSet().getLegalMoves(state, currentPlayer).isEmpty()) {
          System.out.println(currentPlayer);
          System.out.println(state.getTrickNumber());
          System.out.println("Pile = " + state.getPile() + "\nsize = " + state.getPile().size());
          System.out.println("First player offset = " + state.getFirstPlayerOffset());
          int idx = (state.getFirstPlayerOffset()+state.getPile().size())%state.getPlayers().length;
          System.out.println("Player with idx " + idx + " should be moving");
          int correct = -1;
          for (int j = 0; j < state.getPlayers().length; j++) {
            if (state.getPlayers()[j].hasCard(Card.get(CardSuit.CLUBS, CardRank.TWO))) {
              correct = j;
            }
          }
          int mov = (correct + state.getPile().size()) % state.getPlayers().length;
          System.out.println("Correct first player idx " + state.getPlayers()[correct]);
          System.out.println("Correct current player idx" + mov);
          System.out.println("Legal moves is empty");
        }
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
        if (canStopEarly(root)) break;
      }
    }
    return root;
  }

  private boolean canStopEarly(Node root) {
    List<Node> children = root.getChildNodes();
    if (children.size() < 2) return true;
    children.sort((a, b) -> b.getVisits() - a.getVisits());
    Node best = children.get(0);
    Node secondBest = children.get(1);
    boolean dominantGap = best.getVisits() > (secondBest.getVisits() * 1.5);
    double globalEntropy = root.calculateNormalizedEntropy();

    if (dominantGap && globalEntropy < 0.3) {
      return true;
    }
    if (((double) best.getVisits() / root.getVisits()) > 0.55) {
      return true;
    }
    return false;
  }
}
