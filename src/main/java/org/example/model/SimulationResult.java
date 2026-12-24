package org.example.model;

public class SimulationResult {
    private final String algorithmName;
    private final double avgWaitingTime;
    private final double avgTurnaroundTime;
    private final int contextSwitches;

    public SimulationResult(String algorithmName, double avgWaitingTime,
                            double avgTurnaroundTime, int contextSwitches) {
        this.algorithmName = algorithmName;
        this.avgWaitingTime = avgWaitingTime;
        this.avgTurnaroundTime = avgTurnaroundTime;
        this.contextSwitches = contextSwitches;
    }

    public String getAlgorithmName() { return algorithmName; }
    public double getAvgWaitingTime() { return avgWaitingTime; }
    public double getAvgTurnaroundTime() { return avgTurnaroundTime; }
    public int getContextSwitches() { return contextSwitches; }

    public void printRow() {
        System.out.printf("%-22s | %-15.2f | %-18.2f | %-15d%n",
                algorithmName, avgWaitingTime, avgTurnaroundTime, contextSwitches);
    }
}