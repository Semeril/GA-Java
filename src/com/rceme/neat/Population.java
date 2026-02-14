package com.rceme.neat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

public class Population {
    Random rnd = new Random();
    List<Genome> genomes = new ArrayList<>();
    List<Genome> elites = new ArrayList<>();
    List<List<Genome>> species = new ArrayList<>();
    Consumer<Genome> fitnessFunction;
    double weightDeviation;
    private double weightMutationRate;
    private double addNodeProb;
    private double addConnectionProb;
    private double weightMutationDeviation;
    double compatibilityThreshold;
    int tournamentK = 3;

    Population(PopulationBuilder bld) {
        for (int i = 0; i < bld.size; i++) {
            genomes.add(new Genome(bld.ins, bld.outs, bld.weightDeviation));
        }
        fitnessFunction = bld.fitnessFunction;
        weightMutationRate = bld.weightMutationRate;
        weightMutationDeviation = bld.weightMutationDeviation;
        addNodeProb = bld.addNodeProb;
        addConnectionProb = bld.addConnectionProb;
        weightDeviation = bld.weightDeviation;
        compatibilityThreshold = bld.compatibilityThreshold;
    }

    void replace() {
        double meanFitness = 0.0;
        for (Genome genome : genomes) {
            meanFitness += genome.fitness;
        }
        if (meanFitness != 0) {
            meanFitness /= genomes.size();
            for (List<Genome> specie : species) {
                double specieFitness = 0.0;
                for (Genome genome : specie) {
                    specieFitness += genome.fitness;
                }
                int newSize = (int) Math.floor(specieFitness / meanFitness);
                specie.sort((g1, g2) -> Double.compare(g1.fitness, g2.fitness));
                for (int i = 0; i < newSize; i++) {
                    genomes.add(specie.get(rnd.nextInt((int) (specie.size() * 0.5 + 1)))
                            .crossover(specie.get(rnd.nextInt((int) (specie.size() * 0.5 + 1)))));
                }
                genomes.removeIf(g -> specie.contains(g) && !elites.contains(g));
                specie.removeIf(g -> !elites.contains(g));
            }
        }

    }

    public void runGeneration() {
        evaluateGenomes();
        speciate();
        share();
        for (List<Genome> specie : species) {
            specie.sort((g1, g2) -> Double.compare(g1.fitness, g2.fitness));
            elites.add(specie.getLast());
        }
        replace();
        mutate();
        elites.clear();
    }

    void share() {

        for (List<Genome> specie : species) {
            for (Genome genome : specie) {
                genome.fitness /= specie.size();
            }
        }
    }

    void speciate() {
        species.removeIf(List::isEmpty);
        for (Genome g : genomes) {
            boolean assigned = false;
            for (List<Genome> specie : species) {
                if (g.difference(specie.get(rnd.nextInt(specie.size()))) < 3.0) {
                    specie.add(g);
                    assigned = true;
                    break;
                }
            }
            if (!assigned) {
                species.add(new ArrayList<>());
                species.getLast().add(g);
            }
        }
    }

    private void mutate() {
        for (Genome genome : genomes) {
            if (!elites.contains(genome)) {
                genome.mutateWeights(weightMutationRate, weightMutationDeviation);
                if (rnd.nextDouble() < addNodeProb) {
                    genome.addNode();
                }
                if (rnd.nextDouble() < addConnectionProb) {
                    genome.addConnection(weightDeviation);
                }
            }
        }
    }

    private void evaluateGenomes() {
        for (Genome genome : genomes) {
            genome.fitness = 0;
            fitnessFunction.accept(genome);
        }
    }

    public Genome getBest() {
        genomes.sort((a, b) -> Double.compare(a.fitness, b.fitness));
        return genomes.getLast();
    }
}
