package org.example.scheduler;

import org.example.model.ProcessControlBlock;
import org.example.model.SimulationResult;
import java.util.*;

public class RoundRobinScheduler implements Scheduler {
    private final int timeQuantum;

    public RoundRobinScheduler(int timeQuantum) {
        this.timeQuantum = timeQuantum;
    }

    @Override
    public String getName() {
        return "Round Robin (q=" + timeQuantum + ")";
    }

    @Override
    public SimulationResult schedule(List<ProcessControlBlock> processes) {
        List<ProcessControlBlock> list = new ArrayList<>();
        for (ProcessControlBlock p : processes) list.add(p.copy());
        list.sort(Comparator.comparingInt(ProcessControlBlock::getArrivalTime));

        Queue<ProcessControlBlock> readyQueue = new LinkedList<>();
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
                readyQueue.add(list.get(index++));
            }

            if (readyQueue.isEmpty()) {
                currentTime = list.get(index).getArrivalTime();
                continue;
            }

            ProcessControlBlock current = readyQueue.poll();
            if (lastRun != null && lastRun != current) {
                contextSwitches++;
            }
            if (current.getStartTime() == -1) {
                current.setStartTime(currentTime);
            }

            int execTime = Math.min(timeQuantum, current.getRemainingTime());
            current.setRemainingTime(current.getRemainingTime() - execTime);
            currentTime += execTime;
            lastRun = current;

            // Enqueue any newly arrived processes before re-queueing current
            while (index < n && list.get(index).getArrivalTime() <= currentTime) {
                readyQueue.add(list.get(index++));
            }

            if (current.getRemainingTime() > 0) {
                readyQueue.add(current);
            } else {
                current.setCompletionTime(currentTime);
                current.setTurnaroundTime(current.getCompletionTime() - current.getArrivalTime());
                current.setWaitingTime(current.getTurnaroundTime() - current.getActualBurstTime());
                totalWaiting += current.getWaitingTime();
                totalTurnaround += current.getTurnaroundTime();
                completed++;
            }
        }

        return new SimulationResult(getName(), totalWaiting / n, totalTurnaround / n, contextSwitches);
    }
}