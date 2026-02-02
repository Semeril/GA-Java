package com.rceme.app;

import com.rceme.topology.*;

public class Main {

    public static void main(String[] args) {
        Network network = new Network();
        network.addInputNode();
        network.addInputNode();
        network.addNode(NodeType.HIDDEN, 2, n -> 3 * n / 2);
        network.addNode(NodeType.OUTPUT, 1, n -> 3 * n / 2);
        network.addNode(NodeType.OUTPUT, 0, n -> n * 2);
        network.connectNodes(0, 2, 3);
        network.connectNodes(1, 2, 1);
        network.connectNodes(2, 3, 2);
        network.connectNodes(2, 4, 1);
        System.out.println(network);
    }

}
