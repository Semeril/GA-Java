package com.rceme.neft;

import com.rceme.topology.Activation;
import com.rceme.topology.Network;
import java.util.Random;

public class Genome {
  Random random = new Random();
  double[] weights;
  double[] biases;
  int[] topology;
  public double fitness;

  Genome(double weightInitStrenght, int[] topology) {
    this.topology = topology;
    this.fitness = 0;
    int biasesCount = 0;
    int weightsCount = 0;
    for (int i = 1; i < topology.length; i++) {
      biasesCount += topology[i];
      weightsCount += topology[i] * topology[i - 1];
    }
    this.biases = random.doubles(biasesCount).map(x -> random.nextGaussian(0, weightInitStrenght)).toArray();
    this.weights = random.doubles(weightsCount).map(x -> random.nextGaussian(0, weightInitStrenght)).toArray();
  }

  /**
   * Where this.crossover(other) != other.crossover(this) holds true, while
   * generating same random
   * index of crossover because of seed param.
   */
  Genome crossover(Genome other, long seed) {
    Random rnd = new Random(seed);
    Genome child = new Genome(0, topology);
    int randomIndexB = rnd.nextInt(biases.length);
    int randomIndexW = rnd.nextInt(weights.length);
    System.arraycopy(this.biases, 0, child.biases, 0, randomIndexB);
    System.arraycopy(
        other.biases, randomIndexB, child.biases, randomIndexB, biases.length - randomIndexB);
    System.arraycopy(this.weights, 0, child.weights, 0, randomIndexW);
    System.arraycopy(
        other.weights, randomIndexW, child.weights, randomIndexW, weights.length - randomIndexW);
    return child;
  }

  void mutate(double mutationRate, double mutationStrength) {
    for (int i = 0; i < biases.length; i++) {
      if (random.nextDouble() < mutationRate) {
        biases[i] += random.nextGaussian(0, mutationStrength);
      }
    }
    for (int i = 0; i < weights.length; i++) {
      if (random.nextDouble() < mutationRate) {
        weights[i] += random.nextGaussian(0, mutationStrength);
      }
    }
  }

  public Network toNetwork(Activation activation) {
    Network network = new Network(biases.length + topology[0], topology[0],
        topology[topology.length - 1], activation);
    for (int i = 0; i < biases.length; i++) {
      network.setBias(i + topology[0], biases[i]);
    }
    int id0 = 0;
    int weightIndex = 0;
    for (int i = 0; i < topology.length - 1; i++) {
      for (int j = 0; j < topology[i]; j++) {
        for (int j2 = 0; j2 < topology[i + 1]; j2++) {
          network.setWeight(id0 + j, id0 + topology[i] + j2, weights[weightIndex++]);
        }
      }
      id0 += topology[i];
    }
    return network;
  }
}
