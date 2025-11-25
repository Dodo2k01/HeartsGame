package app.ml;

/**
 * Defines a tree search algorithm.
 *
 * @param <Node> Individual nodes in the tree, usually representing a state of the problem.
 * @param <Edge> Edges connecting the nodes in the tree. Used to represent a move, action, or other
 *     transition between states.
 */
public interface TreeSearch<Node, Edge> {
  /**
   * Search for the best edge from the root node to minimize the final score.
   *
   * @param problem The problem to solve.
   * @return The best edge from the root (aka the best move to make).
   */
  Edge search(TreeSearchable<Node, Edge> problem);
}
