package com.rceme.neat;

import java.util.ArrayList;
import java.util.List;

class ConnectionGene {
    static List<List<Integer>> history = new ArrayList<>();

    double weight;
    boolean enabled;
    int innovation;

    @Override
    public String toString() {
        return getNodes(innovation).toString() + ((enabled) ? "_" : "x") + innovation + ":" + weight;
    }

    ConnectionGene(int in, int out, double w) {
        this.weight = w;
        this.enabled = true;
        this.innovation = getInnovation(in, out);
    }

    ConnectionGene(ConnectionGene c) {
        this.weight = c.weight;
        this.innovation = c.innovation;
        this.enabled = c.enabled;
    }

    static int getInnovation(int in, int out) {
        int idx = history.indexOf(List.of(in, out));
        if (idx == -1) {
            history.add(List.of(in, out));
            return history.size() - 1;
        } else {
            return idx;
        }
    }

    static List<Integer> getNodes(int innovation) {
        return history.get(innovation);
    }
}
