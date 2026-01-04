package app.game.ISMCTSPlayer;

import app.game.Card;
import app.game.GameState.Game;
import app.game.Player;

import java.util.ArrayList;
import java.util.List;

public class Node {
    private Node parent; //previous state
    private List<Node> childNodes = new ArrayList<>(); //possible legal Cards
    private double wins = 0; //small win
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
        List <Card> untriedCards = new ArrayList<>(legalMoves);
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
        for (Node n : childNodes) if(legalMoves.contains(n.getMove())) legalChildren.add(n);
        // UCB1 Formula
        // wins/visits + C * sqrt(log(avails)/visits)
        Node bestChild = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (Node n : legalChildren) {
            double exploitation = n.wins / (double) n.visits;
            double exploration = C * Math.sqrt(Math.log(n.available)/n.visits);
            double UCB = exploitation + exploration;
            if (UCB > bestScore) {bestScore = UCB; bestChild = n;}
        }
        for (Node child : legalChildren) child.available++;

        return bestChild;
    }

    public void update(Game terminalState){
        this.visits++;
        if (this.playerJustMoved == null) return;
        //this.wins does not get updated by a reward bc someone else shot the moon -> the worst possible outcome
        for (Player p : terminalState.getPlayers()) {
            if(p.equals(this.playerJustMoved)) continue;
            int pts = 0;
            for (Card c : p.getCollectedCards()){
                pts += terminalState.getRuleSet().getPenalty(c);
            }
            if(pts == 26) return;
        }
        //no one else shot the moon -> maybe this player did?
        int myPoints = 0;
        for (Player p : terminalState.getPlayers()){
            if(!p.equals(this.playerJustMoved)) continue;
            int pts = 0;
            List<Card> collectedCards = p.getCollectedCards();
            for (Card c : collectedCards) {
                pts += terminalState.getRuleSet().getPenalty(c);
            }
            if (pts == 26){
                if(p.equals(this.playerJustMoved)){
                    this.wins += 1.0;
                }
                return;
            }
            else if (p.equals(this.playerJustMoved)){
                myPoints = pts;
            }
        }

        this.wins += 0.5 + 0.5*(0.9 * (1 - (myPoints/26.0)));
    }

    @Override
    public String toString(){
        StringBuilder str = new StringBuilder();
        str.append("Wins: ").append(wins).append("\n");
        str.append("Visits: ").append(visits).append("\n");
        str.append("Available: ").append(available).append("\n");
        if(this.move==null) str.append("Move is null\n");
        else str.append("Move: ").append(move).append("\n");
        if(this.playerJustMoved==null) str.append("Player just moved is null\n");
        else str.append("Player: ").append(playerJustMoved.getPlayerName()).append("\n");
        str.append("Child array size: ").append(childNodes.size()).append("\n");
        return str.toString();
    }




}
