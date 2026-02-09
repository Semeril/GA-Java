package com.rceme.neft;

import com.rceme.topology.Activation;
import java.util.Arrays;
import java.util.Random;
import java.util.function.Consumer;

public class Population {
  Random random = new Random();
  int eliteAmount;
  double mutationStrength;
  double mutationRate;
  int checkInterwal;
  double previousFitness = Integer.MIN_VALUE;
  int generation = 0;
  Consumer<Genome> fitnessFunction;
  int tournamentSize;
  Genome best;
  Genome[] genomes;
  Genome[] parents;

  public static class Builder {

    private double mutationRate = 0.2;
    private Consumer<Genome> fitnessFunction = null;
    private double mutationStrength = 0.5;
    private int eliteAmount = 2;
    private int tournamentSize = 4;
    private int populationSize = 100;
    private double weightStrength = 1;
    private int[] topology = null;
    private int replacementAmount = 50;
    private int checkInterwal = 100;

    public Population build() {
      if (fitnessFunction == null)
        throw new IllegalStateException("forgot fitnessfunc");
      if (topology == null)
        throw new IllegalStateException("forgot shape");
      return new Population(this);
    }

    public Builder checkInterwal(int generation) {
      this.checkInterwal = generation;
      return this;
    }

    public Builder shape(int[] topology) {
      this.topology = topology;
      return this;
    }

    public Builder populationSize(int size) {
      this.populationSize = size;
      return this;
    }

    public Builder replacementAmount(int amount) {
      this.replacementAmount = amount;
      return this;
    }

    public Builder eliteAmount(int amount) {
      this.eliteAmount = amount;
      return this;
    }

    public Builder tournamentSize(int size) {
      this.tournamentSize = size;
      return this;
    }

    public Builder mutationRate(double rate) {
      this.mutationRate = rate;
      return this;
    }

    public Builder mutationStrength(double strength) {
      this.mutationStrength = strength;
      return this;
    }

    public Builder weightStrength(double strength) {
      this.weightStrength = strength;
      return this;
    }

    public Builder fitnessFunction(Consumer<Genome> func) {
      this.fitnessFunction = func;
      return this;
    }
  }

  private Population(Builder builder) {
    this.mutationRate = builder.mutationRate;
    this.checkInterwal = builder.checkInterwal;
    this.fitnessFunction = builder.fitnessFunction;
    this.mutationStrength = builder.mutationStrength;
    this.eliteAmount = builder.eliteAmount;
    this.tournamentSize = builder.tournamentSize;
    this.genomes = new Genome[builder.populationSize];
    for (int i = 0; i < genomes.length; i++)
      genomes[i] = new Genome(builder.weightStrength, builder.topology);
    this.parents = new Genome[builder.replacementAmount];
    this.best = genomes[0];
    System.out.println("Be cautious about local maxima.");
  }

  public Genome getBest() {
    return best;
  }

  public void runGeneration() {
    evaluateGenomes();
    Arrays.sort(genomes, (g1, g2) -> Double.compare(g2.fitness, g1.fitness));
    best = genomes[0];
    selectParents();
    crossover();
    replace();
    mutate();
    System.out.printf("[GENERATION %d] best fitness: %.6f %n", generation, best.fitness);
    generation++;
  }

  void replace() {
    System.arraycopy(parents, 0, genomes, genomes.length - parents.length, parents.length);
  }

  void mutate() {
    for (int index = eliteAmount; index < genomes.length; index++) {
      genomes[index].mutate(mutationRate, mutationStrength);
    }
  }

  void evaluateGenomes() {
    for (Genome genome : genomes) {
      genome.fitness = 0;
      fitnessFunction.accept(genome);
    }
  }

  public boolean foundLocalMaxima() {
    if (generation % checkInterwal == 0) {
      if (best.fitness - previousFitness <= Double.MIN_VALUE) {
        return true;
      }
      previousFitness = best.fitness;
      return false;
    }
    return false;
  }

  void selectParents() {
    for (int i = 0; i < parents.length; i++) {
      int minIndex = random.nextInt(genomes.length);
      for (int j = 0; j < tournamentSize - 1; j++) {
        minIndex = Math.min(minIndex, random.nextInt(genomes.length));
      }
      parents[i] = genomes[minIndex];
    }
  }

  void crossover() {
    for (int i = 0; i < parents.length; i += 2) {
      long seed = random.nextLong();
      parents[i] = parents[i].crossover(parents[i + 1], seed);
      parents[i + 1] = parents[i + 1].crossover(parents[i], seed);
    }
  }
}
