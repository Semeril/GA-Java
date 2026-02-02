package com.rceme.topology;

import java.util.ArrayList;
import java.util.List;

public class Network {
    private ArrayList<Node> nodes = new ArrayList<>();

    public void addNode(NodeType type, double bias, Activation activation) {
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
        bld.append("{");
        for (Node node : nodes) {
            bld.append(node.toString());
            if (node != nodes.getLast()) {
                bld.append("!");
            }
        }
        bld.append("}");
        return bld.toString();
    }

    public static Network parseNetwork(String str) {
        Network network = new Network();
        String[] arrayOfNodeStrings = str.substring(1, str.length() - 1).split("!");
        for (String nodeString : arrayOfNodeStrings) {
            String[] arrayOfAtributes = nodeString.substring(1, nodeString.length() - 1).split("@");
            network.addNode(NodeType.valueOf(arrayOfAtributes[3]), Double.parseDouble(arrayOfAtributes[2]),
                    Activation.valueOf(arrayOfAtributes[4]));
        }
        for (String nodeString : arrayOfNodeStrings) {
            String[] arrayOfAtributes = nodeString.substring(1, nodeString.length() - 1).split("@");
            String[] arrayOfConnections = arrayOfAtributes[1].substring(1, arrayOfAtributes[1].length() - 1).split("#");
            for (String conn : arrayOfConnections) {
                if (conn.equals(""))
                    continue;
                String[] idAndWeight = conn.substring(1, conn.length() - 1).split(":");
                network.connectNodes(Integer.parseInt(arrayOfAtributes[0]), Integer.parseInt(idAndWeight[0]),
                        Double.parseDouble(idAndWeight[1]));
            }
        }
        return network;
    }
}
