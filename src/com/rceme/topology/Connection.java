package com.rceme.topology;

final class Connection {
    Node partner;
    double weight;

    Connection(Node from, Node to, double weight) {
        this.partner = to;
        this.weight = weight;
        from.forwardConnections.add(this);
    }

    @Override
    public String toString() {
        return "<id: " + this.partner.id + ", w: " + this.weight + ">";
    }
}
