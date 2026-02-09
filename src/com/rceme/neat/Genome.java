package com.rceme.neat;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.Set;

import com.rceme.topology.Activation;
import com.rceme.topology.Network;
import com.rceme.topology.NodeType;

class Genome {
    Random rnd = new Random();
    List<NodeGene> nodes = new ArrayList<>();
    List<ConnectionGene> connections = new ArrayList<>();
    public double fitness = 0;

    Genome(int inputNodes, int outputNodes, double weightDeviation) {
        for (int i = 0; i < inputNodes; i++)
            nodes.add(new NodeGene(nodes.size(), NodeType.INPUT));
        for (int i = 0; i < outputNodes; i++) {
            nodes.add(new NodeGene(nodes.size(), NodeType.OUTPUT));
            for (int index = 0; index < inputNodes; index++) {
                connections.add(
                        new ConnectionGene(nodes.get(index), nodes.getLast(), rnd.nextGaussian(0, weightDeviation)));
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

    Genome crossover(Genome other) {
        Genome g = new Genome(0, 0, 0);
        for (ConnectionGene connectionGene : connections) {
            int otherConnectionGeneIndex = other.connections.indexOf(connectionGene);
            if (otherConnectionGeneIndex != -1) {
                g.connections.add(new ConnectionGene(
                        new NodeGene(connectionGene.inNode.id, connectionGene.inNode.type),
                        new NodeGene(connectionGene.outNode.id, connectionGene.outNode.type),
                        ((rnd.nextDouble() < 0.5) ? connectionGene.weight
                                : other.connections.get(otherConnectionGeneIndex).weight)));
            }
        }
        if (this.fitness > other.fitness) {
            for (ConnectionGene connectionGene : connections) {
                int otherConnectionGeneIndex = other.connections.indexOf(connectionGene);
                if (otherConnectionGeneIndex == -1) {
                    g.connections.add(new ConnectionGene(null, null, otherConnectionGeneIndex))
                }
            }
        }
        return g;
    }

    void addNode() {
        ConnectionGene rndConnection = connections.get(rnd.nextInt(connections.size()));
        while (!rndConnection.enabled) {
            rndConnection = connections.get(rnd.nextInt(connections.size()));
        }
        rndConnection.enabled = false;
        NodeGene newNode = new NodeGene(nodes.size(), NodeType.HIDDEN);
        nodes.add(newNode);
        connections.add(new ConnectionGene(rndConnection.inNode, newNode, 1));
        connections.add(new ConnectionGene(newNode, rndConnection.outNode, rndConnection.weight));
    }

    void addConnection(double weightDeviation) {
        // NodeGene n1 = nodes.get(rnd.nextInt(nodes.size()));
        // NodeGene n2 = nodes.get(rnd.nextInt(nodes.size()));
        List<List<NodeGene>> possiblePairs = new ArrayList<>();
        for (NodeGene gene1 : nodes) {
            for (NodeGene gene2 : nodes) {
                if (!(gene1.type == NodeType.OUTPUT || gene2.type == NodeType.INPUT || gene2.canReach(gene1)
                        || ConnectionGene.history.contains(List.of(gene1.id, gene2.id)))) {
                    possiblePairs.add(List.of(gene1, gene2));
                }
            }
        }
        if (possiblePairs.size() == 0) {
            return;
        }
        List<NodeGene> pair = possiblePairs.get(rnd.nextInt(possiblePairs.size()));
        connections.add(new ConnectionGene(pair.getFirst(), pair.getLast(), rnd.nextGaussian(0, weightDeviation)));
    }

    @Override
    public String toString() {
        return "Genome [nodes=" + nodes + ", connections=" + connections + "]";
    }

    Network toNetwork(Activation activation) {
        Network network = new Network();
        Queue<NodeGene> sortingQueue = new LinkedList<>();
        int[] edgesTo = new int[nodes.size()];
        for (ConnectionGene conn : connections) {
            if (conn.enabled) {
                edgesTo[conn.outNode.id]++;
            }
        }
        for (int i = 0; i < edgesTo.length; i++) {
            if (edgesTo[i] == 0) {
                sortingQueue.add(nodes.get(i));
            }
        }
        while (!sortingQueue.isEmpty()) {
            NodeGene a = sortingQueue.remove();
            network.addNode(a.type, 0, activation);
            for (ConnectionGene e : a.connections) {
                if (e.enabled) {
                    edgesTo[e.outNode.id]--;
                    if (edgesTo[e.outNode.id] == 0) {
                        sortingQueue.add(e.outNode);
                    }
                }
            }
        }
        for (ConnectionGene c : connections) {
            if (c.enabled) {
                network.connectNodes(c.inNode.id, c.outNode.id, c.weight);
            }
        }
        return network;
    }
}
