package com.rceme.neat;

import com.rceme.topology.Activation;
import com.rceme.topology.NodeType;

public class Main {
    public static void main(String[] args) {
        Genome g = new Genome(4, 3, 1);
        g.addNode();
        g.addConnection(1);
        System.out.println(g.toNetwork(Activation.IDENTITY).encode());
    }
}
