package com.rceme.topology;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

public class Network {
    private ArrayList<Node> nodes = new ArrayList<>();

    public void addNode(NodeType type, double bias, DoubleUnaryOperator activation) {
        nodes.add(new Node(type, bias, activation));
    }

    public void addInputNode() {
        nodes.add(new Node.InputNode());
    }

    public void connectNodes(int id1, int id2, double weight) {
        new Connection(nodes.get(id1), nodes.get(id2), weight);
    }

    public List<Double> run(double... inputs) {
        ArrayList<Double> output = new ArrayList<>();
        int idx = 0;
        for (Node node : nodes) {
            switch (node.type) {
            case INPUT -> {
                node.input = inputs[idx];
                node.feedForwardAndReset();
            }
            case HIDDEN -> node.feedForwardAndReset();
            case OUTPUT -> {
                output.add(node.activation.applyAsDouble(node.input + node.bias));
                node.input = 0;
            }
            }
            idx++;
        }
        return output;
    }

    @Override
    public String toString() {
        StringBuilder bld = new StringBuilder();
        for (Node node : nodes) {
            bld.append(node.toString());
        }
        return bld.toString();
    }

}
