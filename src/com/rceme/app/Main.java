package com.rceme.app;

import com.rceme.neat.Genome;
import com.rceme.neat.PopulationBuilder;
import com.rceme.neat.Population;
import com.rceme.topology.Activation;
import com.rceme.topology.Network;

import java.io.FileWriter;
import java.io.IOException;
import java.util.Random;

public class Main {
  static Random random = new Random();

  static void fitnessFunction(Genome g) {
    Network n = g.toNetwork(Activation.SIGMOID);
    g.fitness = 4
        - Math.pow(n.run(0, 0, 1)[0] - 0, 2)
        - Math.pow(n.run(1, 0, 1)[0] - 1, 2)
        - Math.pow(n.run(0, 1, 1)[0] - 1, 2)
        - Math.pow(n.run(1, 1, 1)[0] - 0, 2);
  }

  public static void main(String[] args) {
    Population population = new PopulationBuilder()
        .fitnessFunction(Main::fitnessFunction)
        .weightDeviation(5)
        .numberOfInputs(2)
        .numberOfOutputs(1)
        .build();

    for (int index = 0; index <= 100; index++) {
      population.runGeneration();
      System.out.println("Gen: " + index + ", best fitness: " + population.getBest().fitness);
    }
    System.out.println(population.getBest().toNetwork(Activation.SIGMOID).run(0, 0)[0]);
    System.out.println(population.getBest().toNetwork(Activation.SIGMOID).run(1, 0)[0]);
    System.out.println(population.getBest().toNetwork(Activation.SIGMOID).run(0, 1)[0]);
    System.out.println(population.getBest().toNetwork(Activation.SIGMOID).run(1, 1)[0]);

    try (FileWriter writer = new FileWriter("best.nn")) {
      writer.write(population.getBest().toNetwork(Activation.SIGMOID).toString());
      System.out.println("File written successfully!");
    } catch (IOException e) {
      e.printStackTrace();
    }
  }
}
