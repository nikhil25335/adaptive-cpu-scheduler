package org.example.model;

public class ProcessControlBlock {
    private final int pid;
    private final int arrivalTime;
    private final int actualBurstTime;
    private int remainingTime;

    // Features our ML model will use later to predict burst time
    private final int memoryFootprintMB;
    private final int ioWaitRatio; // 0 to 100
    private final int priority;    // 1 (highest) to 5 (lowest)

    // Predicted value filled in by Weka later
    private double predictedBurstTime;

    // Metrics recorded during simulation
    private int startTime = -1;
    private int completionTime = 0;
    private int waitingTime = 0;
    private int turnaroundTime = 0;

    public ProcessControlBlock(int pid, int arrivalTime, int actualBurstTime,
                               int memoryFootprintMB, int ioWaitRatio, int priority) {
        this.pid = pid;
        this.arrivalTime = arrivalTime;
        this.actualBurstTime = actualBurstTime;
        this.remainingTime = actualBurstTime;
        this.memoryFootprintMB = memoryFootprintMB;
        this.ioWaitRatio = ioWaitRatio;
        this.priority = priority;
        this.predictedBurstTime = actualBurstTime; // placeholder until ML predicts it
    }

    // Creates a fresh copy so every scheduler runs on the exact same workload
    public ProcessControlBlock copy() {
        ProcessControlBlock clone = new ProcessControlBlock(
                pid, arrivalTime, actualBurstTime, memoryFootprintMB, ioWaitRatio, priority
        );
        clone.setPredictedBurstTime(this.predictedBurstTime);
        return clone;
    }

    public int getPid() { return pid; }
    public int getArrivalTime() { return arrivalTime; }
    public int getActualBurstTime() { return actualBurstTime; }
    public int getRemainingTime() { return remainingTime; }
    public void setRemainingTime(int remainingTime) { this.remainingTime = remainingTime; }

    public int getMemoryFootprintMB() { return memoryFootprintMB; }
    public int getIoWaitRatio() { return ioWaitRatio; }
    public int getPriority() { return priority; }

    public double getPredictedBurstTime() { return predictedBurstTime; }
    public void setPredictedBurstTime(double predictedBurstTime) { this.predictedBurstTime = predictedBurstTime; }

    public int getStartTime() { return startTime; }
    public void setStartTime(int startTime) { this.startTime = startTime; }

    public int getCompletionTime() { return completionTime; }
    public void setCompletionTime(int completionTime) { this.completionTime = completionTime; }

    public int getWaitingTime() { return waitingTime; }
    public void setWaitingTime(int waitingTime) { this.waitingTime = waitingTime; }

    public int getTurnaroundTime() { return turnaroundTime; }
    public void setTurnaroundTime(int turnaroundTime) { this.turnaroundTime = turnaroundTime; }
}