package com.rceme.topology;

import java.io.Serializable;
import java.util.Arrays;

public class Network implements Serializable {
  double[] nodes;
  double[][] edges;
  Activation activationFunction;
  int outs;

  public void setOuts(int outs) {
    this.outs = outs;
  }

  int ins;

  public void setIns(int ins) {
    this.ins = ins;
  }

  public Network(int numberOfNodes, Activation activationFunction) {
    this.nodes = new double[numberOfNodes];
    this.edges = new double[numberOfNodes][numberOfNodes];
    this.activationFunction = activationFunction;
  }

  public void updateIO() {
    int i = 0;
    int o = 0;
    for (int j = 0; j < nodes.length; j++) {
      boolean isInput = true;
      boolean isOutput = true;
      for (int j2 = 0; j2 < nodes.length; j2++) {
        if (edges[j2][j] != 0 && j != j2) {
          isInput = false;
        }
        if (edges[j][j2] != 0 && j != j2) {
          isOutput = false;
        }
      }
      if (isInput) {
        i++;
      }
      if (isOutput) {
        o++;
      }
    }
    ins = i;
    outs = o;
  }

  public void setBias(int node, double bias) {
    edges[node][node] = bias;
  }

  public void setWeight(int fromNode, int toNode, double weight) {
    edges[fromNode][toNode] = weight;
  }

  public double[] run(double... input) {
    double[] y = new double[outs];
    System.arraycopy(input, 0, nodes, 0, input.length);

    for (int i = 0; i < nodes.length; i++) {
      if (i >= ins) {
        nodes[i] = activationFunction.applyAsDouble(nodes[i] + edges[i][i]);
      }
      for (int j = i + 1; j < nodes.length; j++) {
        nodes[j] += nodes[i] * edges[i][j];
      }
    }

    System.arraycopy(nodes, nodes.length - outs, y, 0, outs);
    Arrays.fill(nodes, 0);

    return y;
  }

  @Override
  public String toString() {
    StringBuilder builder = new StringBuilder();
    builder.append(nodes.length).append("?");
    builder.append(ins).append("?");
    builder.append(outs).append("?");
    builder.append(activationFunction).append("?");
    for (int i = 0; i < nodes.length; i++) {
      for (int j = i; j < nodes.length; j++) {
        if (edges[i][j] != 0) {
          builder
              .append(i)
              .append(",")
              .append(j)
              .append(",")
              .append(edges[i][j])
              .append(";");
        }
      }
    }
    return builder.deleteCharAt(builder.lastIndexOf(";")).toString();
  }

  public Network(String encoded) {
    String[] networkParts = encoded.split("\\?");
    this.nodes = new double[Integer.parseInt(networkParts[0])];
    this.edges = new double[Integer.parseInt(networkParts[0])][Integer.parseInt(networkParts[0])];

    this.ins = Integer.parseInt(networkParts[1]);
    this.outs = Integer.parseInt(networkParts[2]);
    this.activationFunction = Activation.valueOf(networkParts[3]);
    String[] connections = networkParts[4].split(";");
    for (String string : connections) {
      String[] connParts = string.split(",");
      setWeight(Integer.parseInt(connParts[0]), Integer.parseInt(connParts[1]), Double.parseDouble(connParts[2]));
    }
  }

}
