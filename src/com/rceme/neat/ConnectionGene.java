package com.rceme.neat;

import java.util.ArrayList;
import java.util.List;

class ConnectionGene {
    static List<List<Integer>> history = new ArrayList<>();

    int in;
    int out;
    double w;
    boolean enabled = true;
    int innov;

    ConnectionGene(int in, int out, double w) {
        this.in = in;
        this.out = out;
        this.w = w;
        this.innov = getInnovation();
    }

    ConnectionGene(ConnectionGene c) {
        this.in = c.in;
        this.out = c.out;
        this.w = c.w;
        this.innov = c.innov;
        this.enabled = c.enabled;
    }

    @Override
    public String toString() {
        return innov + "=(" + in + ((enabled) ? "->" : "x") + out + ")";
    }

    private int getInnovation() {
        int idx = history.indexOf(List.of(in, out));
        if (idx == -1) {
            history.add(List.of(in, out));
            return history.size() - 1;
        } else {
            return idx;
        }
    }
    //

    @Override
    public boolean equals(Object obj) {
        return this.innov == ((ConnectionGene) obj).innov;
    }

}
