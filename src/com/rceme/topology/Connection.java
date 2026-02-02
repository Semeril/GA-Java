package com.rceme.topology;

final class Connection {
    final Node partner;
    final double weight;

    Connection(Node from, Node to, double weight) {
        this.partner = to;
        this.weight = weight;
        from.forwardConnections.add(this);
    }

    @Override
    public String toString() {
        return "{" + this.partner.id + ":" + this.weight + "}";
    }
}
