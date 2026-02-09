package com.rceme.neat;

import java.util.ArrayList;
import java.util.List;

import com.rceme.topology.NodeType;

class NodeGene {
    int id;
    int incomeEdges = 0;
    NodeType type;

    NodeGene(int id, NodeType type) {
        this.id = id;
        this.type = type;
    }

    NodeGene(NodeGene n) {
        this.id = n.id;
        this.type = n.type;
        this.incomeEdges = n.incomeEdges;
    }

    @Override
    public String toString() {
        return id + "_" + type;
    }

}
