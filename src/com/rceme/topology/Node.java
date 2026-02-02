package com.rceme.topology;

import java.util.ArrayList;
import java.util.function.DoubleUnaryOperator;

class Node {
    static int latestId = 0;
    int id;
    DoubleUnaryOperator activation;
    double input = 0;
    NodeType type;
    ArrayList<Connection> forwardConnections = new ArrayList<>();
    double bias;

    Node(NodeType type, double bias, DoubleUnaryOperator activation) {
        this.bias = bias;
        this.type = type;
        this.activation = activation;
        this.id = latestId;
        latestId++;
    }

    static class InputNode extends Node {
        InputNode() {
            super(NodeType.INPUT, 0, n -> n);
        }
    }

    void feedForwardAndReset() {
        for (Connection connection : forwardConnections) {
            connection.partner.input += connection.weight * activation.applyAsDouble(this.input + this.bias);
        }
        this.input = 0;
    }

    @Override
    public String toString() {
        StringBuilder bld = new StringBuilder();
        bld.append("[id: " + this.id + ", connections: (");
        for (Connection connection : forwardConnections) {
            bld.append(connection.toString());
            if (connection != forwardConnections.getLast()) {
                bld.append(", ");
            }
        }
        bld.append("), bias: " + this.bias + ", type: " + this.type + ", activation: ");
        bld.append(activation);
        bld.append("]");
        return bld.toString();
    }
}
