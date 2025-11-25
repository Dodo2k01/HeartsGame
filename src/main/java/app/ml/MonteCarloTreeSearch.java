package app.ml;

import java.util.List;
import java.util.Random;

public class MonteCarloTreeSearch<Node, Edge> implements TreeSearch<Node, Edge> {
  private MonteCarloTreeSearchParameters parameters;

  private Random random = new Random();

  public MonteCarloTreeSearch(MonteCarloTreeSearchParameters parameters) {
    this.parameters = parameters;
  }

  @Override
  public Edge search(TreeSearchable<Node, Edge> problem) {
    Node root = problem.getRoot();
    List<Edge> children = problem.getChildren(root);
    double[] childScores = new double[children.size()];
    double[] childVisits = new double[children.size()];

    for (int i = 0; i < parameters.getNumIterations(); i++) {
      Edge initialEdge = children.get(random.nextInt(children.size()));
      double score = simulate(problem, initialEdge);
      System.out.println("Score: " + score);
      childScores[children.indexOf(initialEdge)] += score;
      childVisits[children.indexOf(initialEdge)]++;
    }

    double bestScore = Double.NEGATIVE_INFINITY;
    int bestIndex = -1;
    for (int i = 0; i < children.size(); i++) {
      double score = childScores[i] / childVisits[i];
      if (score > bestScore) {
        bestScore = score;
        bestIndex = i;
      }
    }

    return children.get(bestIndex);
  }

  private double simulate(TreeSearchable<Node, Edge> problem, Edge initialEdge) {
    Node currentNode = problem.explore(initialEdge);
    while (problem.getChildren(currentNode).size() > 0) {
      Edge nextEdge =
          problem
              .getChildren(currentNode)
              .get(random.nextInt(problem.getChildren(currentNode).size()));
      currentNode = problem.explore(nextEdge);
    }
    return problem.getScore(currentNode);
  }
}
