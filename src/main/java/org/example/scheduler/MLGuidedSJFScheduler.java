package org.example.scheduler;

import org.example.model.ProcessControlBlock;
import org.example.model.SimulationResult;
import java.util.*;

public class MLGuidedSJFScheduler implements Scheduler {
    private final double agingFactor;

    // Default constructor (agingFactor = 0.05 means every 20 units waited reduces effective burst by 1)
    public MLGuidedSJFScheduler() {
        this(0.05);
    }

    public MLGuidedSJFScheduler(double agingFactor) {
        this.agingFactor = agingFactor;
    }

    @Override
    public String getName() {
        return "ML-Guided SJF (Aging)";
    }

    private double getEffectiveBurst(ProcessControlBlock p, int currentTime) {
        int waited = Math.max(0, currentTime - p.getArrivalTime());
        return p.getPredictedBurstTime() - (agingFactor * waited);
    }

    @Override
    public SimulationResult schedule(List<ProcessControlBlock> processes) {
        List<ProcessControlBlock> list = new ArrayList<>();
        for (ProcessControlBlock p : processes) list.add(p.copy());
        list.sort(Comparator.comparingInt(ProcessControlBlock::getArrivalTime));

        List<ProcessControlBlock> readyList = new ArrayList<>();

        int currentTime = 0;
        int index = 0;
        int completed = 0;
        int contextSwitches = 0;
        int n = list.size();
        ProcessControlBlock lastRun = null;

        double totalWaiting = 0;
        double totalTurnaround = 0;

        while (completed < n) {
            while (index < n && list.get(index).getArrivalTime() <= currentTime) {
                readyList.add(list.get(index++));
            }

            if (readyList.isEmpty()) {
                currentTime = list.get(index).getArrivalTime();
                continue;
            }

            // Pick the process with the lowest effective burst time (predicted - aging bonus)
            final int now = currentTime;
            ProcessControlBlock current = Collections.min(
                    readyList,
                    Comparator.comparingDouble(p -> getEffectiveBurst(p, now))
            );
            readyList.remove(current);

            if (lastRun != null && lastRun != current) {
                contextSwitches++;
            }

            current.setStartTime(currentTime);
            currentTime += current.getActualBurstTime();
            current.setCompletionTime(currentTime);
            current.setTurnaroundTime(current.getCompletionTime() - current.getArrivalTime());
            current.setWaitingTime(current.getTurnaroundTime() - current.getActualBurstTime());

            totalWaiting += current.getWaitingTime();
            totalTurnaround += current.getTurnaroundTime();
            lastRun = current;
            completed++;
        }

        return new SimulationResult(getName(), totalWaiting / n, totalTurnaround / n, contextSwitches);
    }
}