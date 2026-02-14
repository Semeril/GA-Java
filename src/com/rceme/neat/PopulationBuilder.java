package com.rceme.neat;

import java.util.function.Consumer;

public class PopulationBuilder {

    int outs;
    double weightDeviation = 1;
    int ins;
    Consumer<Genome> fitnessFunction;
    int size = 100;
    double addConnectionProb = 0.05;
    double addNodeProb = 0.03;
    double weightMutationDeviation = 0.5;
    double weightMutationRate = 0.8;
    double compatibilityThreshold = 3.0;
    int elitism = 2;

    public PopulationBuilder numberOfInputs(int n) {
        ins = n;
        return this;
    }

    public PopulationBuilder numberOfOutputs(int n) {
        outs = n;
        return this;
    }

    public PopulationBuilder size(int s) {
        size = s;
        return this;
    }

    public PopulationBuilder weightDeviation(double d) {
        this.weightDeviation = d;
        return this;
    }

    public Population build() {
        return new Population(this);
    }

    public PopulationBuilder fitnessFunction(Consumer<Genome> func) {
        fitnessFunction = func;
        return this;
    }

}
