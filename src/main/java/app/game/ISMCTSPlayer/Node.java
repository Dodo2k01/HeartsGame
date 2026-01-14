package app.game.ISMCTSPlayer;

import app.game.Card;
import app.game.GameState.Game;
import app.game.ISMCTSPlayer.Strategies.RewardStrategy;
import app.game.players.Player;
import java.util.ArrayList;
import java.util.List;

public class Node {
  private Node parent; // previous state
  private List<Node> childNodes = new ArrayList<>(); // possible legal Cards
  private double wins = 0; // small win
  private int visits = 0;
  private int available = 0;
  private Card move;
  private Player playerJustMoved = null;

  public Node(Player playerJustMoved, Card prevCard, Node parent) {
    this.move = prevCard;
    this.playerJustMoved = playerJustMoved;
    this.parent = parent;
  }

  public int getVisits() {
    return visits;
  }

  public Card getMove() {
    return move;
  }

  public Node getParent() {
    return parent;
  }

  public List<Node> getChildNodes() {
    return childNodes;
  }

  public List<Card> getUntriedCards(List<Card> legalMoves) {
    List<Card> untriedCards = new ArrayList<>(legalMoves);
    for (Node n : childNodes) untriedCards.remove(n.getMove());
    return untriedCards;
  }

  public Node addChild(Card move, Player player) {
    var n = new Node(player, move, this);
    childNodes.add(n);
    return n;
  }

  public Node selectChildUCB(List<Card> legalMoves, double C) {
    List<Node> legalChildren = new ArrayList<>();
    for (Node n : childNodes) if (legalMoves.contains(n.getMove())) legalChildren.add(n);
    // UCB1 Formula
    // wins/visits + C * sqrt(log(avails)/visits)
    Node bestChild = null;
    double bestScore = Double.NEGATIVE_INFINITY;
    for (Node n : legalChildren) {
      double exploitation = n.wins / (double) n.visits;
      double exploration = C * Math.sqrt(Math.log(n.available) / n.visits);
      double UCB = exploitation + exploration;
      if (UCB > bestScore) {
        bestScore = UCB;
        bestChild = n;
      }
    }
    for (Node child : legalChildren) child.available++;

    return bestChild;
  }

  public void update(
      Game terminalState,
      Player rootPlayer,
      int[] scores,
      RewardStrategy rootStrategy,
      RewardStrategy opponentStrategy) {
    this.visits++;
    if (this.playerJustMoved == null) return;
    if (this.playerJustMoved.equals(rootPlayer)) {
      this.wins += rootStrategy.calculateReward(terminalState, this.playerJustMoved, scores);
    } else {
      this.wins += opponentStrategy.calculateReward(terminalState, this.playerJustMoved, scores);
    }
  }

  protected double calculateNormalizedEntropy() {
    if (visits == 0 || childNodes.isEmpty()) return 1.0;
    if (childNodes.size() == 1) return 0.0;
    double entropy = 0.0;
    for (Node child : childNodes) {
      if (child.getVisits() == 0) continue;
      double p = (double) child.getVisits() / this.visits;
      // Shannon Entropy Formula: -sum(p * log(p))
      entropy -= p * Math.log(p);
    }

    // Normalizing by log(N:availability) so the range is always 0.0 to 1.0
    // 0.0 = All visits on one node
    // 1.0 = Visits spread perfectly evenly
    // The lower the entropy the better certainty we have got.
    double maxEntropy = Math.log(childNodes.size());
    return entropy / maxEntropy;
  }

  @Override
  public String toString() {
    StringBuilder str = new StringBuilder();
    str.append("Wins: ").append(wins).append("\n");
    str.append("Visits: ").append(visits).append("\n");
    str.append("Available: ").append(available).append("\n");
    if (this.move == null) str.append("Move is null\n");
    else str.append("Move: ").append(move).append("\n");
    if (this.playerJustMoved == null) str.append("Player just moved is null\n");
    else str.append("Player: ").append(playerJustMoved.getPlayerName()).append("\n");
    str.append("Child array size: ").append(childNodes.size()).append("\n");
    return str.toString();
  }
}
