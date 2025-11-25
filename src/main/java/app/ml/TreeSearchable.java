package app.ml;

import java.util.List;

/**
 * Defines a problem that can be solved using a tree search algorithm.
 *
 * @param <Node> Individual nodes in the tree, usually representing a state of the problem.
 * @param <Edge> Edges connecting the nodes in the tree. Used to represent a move, action, or other
 *     transition between states.
 */
public interface TreeSearchable<Node, Edge> {
  /**
   * Gets the root node of the tree.
   *
   * @return The root node of the tree.
   */
  Node getRoot();

  /**
   * Gets the children of a node.
   *
   * @param node The node to get the children of.
   * @return The edges connecting the node to its children.
   */
  List<Edge> getChildren(Node node);

  /**
   * Explores an edge.
   *
   * @param edge The edge to explore.
   * @return The node at the end of the edge.
   */
  Node explore(Edge edge);

  /**
   * Gets the score of a node.
   *
   * @param node The node to get the score of.
   * @return The score of the node.
   */
  double getScore(Node node);
}
