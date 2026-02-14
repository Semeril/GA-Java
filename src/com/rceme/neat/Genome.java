package com.rceme.neat;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Random;

import com.rceme.topology.Activation;
import com.rceme.topology.Network;

public class Genome {
    Random rnd = new Random();
    List<ConnectionGene> connections = new ArrayList<>();
    int numberOfNodes = 0;
    public double fitness = 0;
    int numberOfI;
    int numberOfO;

    Genome(int inputNodes, int outputNodes, double weightDeviation) {
        numberOfI = inputNodes;
        numberOfO = outputNodes;
        numberOfNodes += inputNodes + outputNodes;
        for (int i = 0; i < inputNodes; i++) {
            for (int j = inputNodes; j < numberOfNodes; j++) {
                connections.add(new ConnectionGene(i, j, rnd.nextGaussian(0, weightDeviation)));
            }
        }
    }

    void mutateWeights(double rate, double strength) {
        for (ConnectionGene connectionGene : connections) {
            if (rnd.nextDouble() < rate) {
                connectionGene.weight += rnd.nextGaussian(0, strength);
            }
        }
    }

    @Override
    public String toString() {
        return "Genome [connections=" + connections + ", nodes=" + getTopoorder() + "]";
    }

    ConnectionGene findInnovation(int innovation) {
        for (ConnectionGene connectionGene : connections) {
            if (connectionGene.innovation == innovation) {
                return connectionGene;
            }
        }
        return null;
    }

    List<Integer> getTopoorder() {
        int[] indegree = getIndegree();
        List<Integer> topoorder = new ArrayList<>();
        Queue<Integer> queue = new LinkedList<>();
        for (int i = 0; i < indegree.length; i++) {
            if (indegree[i] == 0) {
                queue.add(i);
            }
        }
        while (!queue.isEmpty()) {
            int u = queue.remove();
            topoorder.add(u);
            for (int v : adjacentOf(u)) {
                if (findInnovation(ConnectionGene.getInnovation(u, v)).enabled) {
                    indegree[v]--;
                    if (indegree[v] == 0) {
                        queue.add(v);
                    }
                }
            }
        }
        return topoorder;
    }

    private int[] getIndegree() {
        int[] indegree = new int[numberOfNodes];
        for (ConnectionGene c : connections) {
            if (c.enabled) {
                indegree[ConnectionGene.getNodes(c.innovation).getLast()]++;
            }
        }
        return indegree;
    }

    public Network toNetwork(Activation activation) {
        Network network = new Network(numberOfNodes, activation);
        List<Integer> topoorder = getTopoorder();
        for (ConnectionGene c : connections) {
            if (c.enabled) {
                network.setWeight(topoorder.indexOf(ConnectionGene.getNodes(c.innovation).getFirst()),
                        topoorder.indexOf(ConnectionGene.getNodes(c.innovation).getLast()), c.weight);
            }
        }
        network.setIns(numberOfI);
        network.setOuts(numberOfO);
        return network;
    }

    void updateNumberOfNodes() {
        for (ConnectionGene connectionGene : connections) {
            numberOfNodes = Math.max(numberOfNodes, ConnectionGene.getNodes(connectionGene.innovation).getLast() + 1);
        }
    }

    int maxInnovation() {
        int max = 0;
        for (ConnectionGene connectionGene : connections) {
            if (connectionGene.innovation > max) {
                max = connectionGene.innovation;
            }
        }
        return max;
    }

    void add(ConnectionGene c) {
        if (c != null) {
            connections.add(c);
        }
    }

    private Genome(int numberOfI, int numberOfO) {
        this.numberOfI = numberOfI;
        this.numberOfO = numberOfO;
    }

    double difference(Genome other) {
        int maxInnov = Math.max(maxInnovation(), other.maxInnovation());
        double wdiff = 0;
        int c = 0;
        for (int i = 0; i <= maxInnov; i++) {
            ConnectionGene ac = findInnovation(i);
            ConnectionGene bc = other.findInnovation(i);

            if (ac != null && bc != null) {
                c++;
                wdiff += Math.abs(ac.weight - bc.weight);
            }
        }
        if (c != 0) {
            wdiff /= c;
        }
        Genome biggerG = ((connections.size() > other.connections.size()) ? this : other);
        if (biggerG.connections.size() >= 20) {
            return ((double) Math.abs(connections.size() - other.connections.size())) / biggerG.connections.size()
                    + 0.4 * wdiff;
        }
        return Math.abs(connections.size() - other.connections.size()) + 0.4 * wdiff;

    }

    Genome crossover(Genome other) {
        Genome g = new Genome(numberOfI, numberOfO);
        int maxInnov = Math.max(maxInnovation(), other.maxInnovation());
        for (int i = 0; i <= maxInnov; i++) {
            ConnectionGene ac = findInnovation(i);
            ConnectionGene bc = other.findInnovation(i);

            if (ac != null && bc != null) {
                g.add(new ConnectionGene(((rnd.nextDouble() < 0.5) ? ac : bc)));
                if ((!ac.enabled || !bc.enabled) && rnd.nextDouble() < 0.95) {
                    g.connections.getLast().enabled = false;
                }
            } else {
                if (this.fitness >= other.fitness) {
                    g.add(ac);
                }
                if (other.fitness >= this.fitness) {
                    g.add(bc);
                }
            }
        }

        g.updateNumberOfNodes();
        return g;
    }

    void addNode() {

        List<ConnectionGene> possibleConnections = new ArrayList<>();
        for (ConnectionGene connectionGene : possibleConnections) {
            if (connectionGene.enabled) {
                possibleConnections.add(connectionGene);
            }
        }
        if (possibleConnections.isEmpty()) {
            return;
        }
        ConnectionGene rndConnection = possibleConnections.get(rnd.nextInt(possibleConnections.size()));
        rndConnection.enabled = false;

        connections.add(
                new ConnectionGene(ConnectionGene.getNodes(rndConnection.innovation).getFirst(), numberOfNodes, 1));
        connections.add(new ConnectionGene(numberOfNodes, ConnectionGene.getNodes(rndConnection.innovation).getLast(),
                rndConnection.weight));
        numberOfNodes++;
    }

    boolean reachable(int u, int v) {
        boolean[] visited = new boolean[numberOfNodes];

        dfs(u, visited);

        return visited[v];

    }

    List<Integer> adjacentOf(int node) {
        List<Integer> res = new ArrayList<>();
        for (ConnectionGene c : connections) {
            if (ConnectionGene.getNodes(c.innovation).getFirst() == node) {
                res.add(ConnectionGene.getNodes(c.innovation).getLast());
            }
        }
        return res;
    }

    void dfs(int u, boolean[] visited) {
        visited[u] = true;
        for (int v : adjacentOf(u))
            if (!visited[v])
                dfs(v, visited);
    }

    void addConnection(double weightDeviation) {
        List<List<Integer>> possiblePairs = new ArrayList<>();
        for (int i = 0; i < numberOfNodes; i++) {
            for (int j = numberOfI; j < numberOfNodes; j++) {
                if ((i < numberOfI || i >= numberOfI + numberOfO) && !ConnectionGene.history.contains(List.of(i, j))
                        && !reachable(j, i)) {
                    possiblePairs.add(List.of(i, j));
                }
            }
        }

        if (possiblePairs.isEmpty()) {
            return;
        }
        List<Integer> pair = possiblePairs.get(rnd.nextInt(possiblePairs.size()));
        connections.add(new ConnectionGene(pair.getFirst(), pair.getLast(),
                rnd.nextGaussian(0, weightDeviation)));
    }

}
