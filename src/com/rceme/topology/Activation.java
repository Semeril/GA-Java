package com.rceme.topology;

import java.util.function.DoubleUnaryOperator;

public enum Activation {
    IDENTITY(x -> x), SIGMOID(x -> 1.0 / (1.0 + Math.exp(-x))), TANH(Math::tanh), RELU(x -> Math.max(0, x));

    private final DoubleUnaryOperator op;

    Activation(DoubleUnaryOperator op) {
        this.op = op;
    }

    public double applyAsDouble(double x) {
        return op.applyAsDouble(x);
    }
}
