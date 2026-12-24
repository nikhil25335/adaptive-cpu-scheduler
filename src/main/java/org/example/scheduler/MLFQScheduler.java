package org.example.scheduler;

import org.example.model.ProcessControlBlock;
import org.example.model.SimulationResult;
import java.util.*;

public class MLFQScheduler implements Scheduler {
    private final int[] quantums = {4, 8, 16}; // Queue 0 (highest) -> Queue 2 (lowest)

    @Override
    public String getName() {
        return "MLFQ (3 Queues)";
    }

    @Override
    public SimulationResult schedule(List<ProcessControlBlock> processes) {
        List<ProcessControlBlock> list = new ArrayList<>();
        for (ProcessControlBlock p : processes) list.add(p.copy());
        list.sort(Comparator.comparingInt(ProcessControlBlock::getArrivalTime));

        List<Queue<ProcessControlBlock>> queues = new ArrayList<>();
        for (int i = 0; i < quantums.length; i++) queues.add(new LinkedList<>());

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
                queues.get(0).add(list.get(index++)); // All new processes enter Q0
            }

            int activeLevel = -1;
            for (int i = 0; i < queues.size(); i++) {
                if (!queues.get(i).isEmpty()) {
                    activeLevel = i;
                    break;
                }
            }

            if (activeLevel == -1) {
                currentTime = list.get(index).getArrivalTime();
                continue;
            }

            ProcessControlBlock current = queues.get(activeLevel).poll();
            if (lastRun != null && lastRun != current) {
                contextSwitches++;
            }
            if (current.getStartTime() == -1) {
                current.setStartTime(currentTime);
            }

            int execTime = Math.min(quantums[activeLevel], current.getRemainingTime());
            current.setRemainingTime(current.getRemainingTime() - execTime);
            currentTime += execTime;
            lastRun = current;

            while (index < n && list.get(index).getArrivalTime() <= currentTime) {
                queues.get(0).add(list.get(index++));
            }

            if (current.getRemainingTime() > 0) {
                // Demote to lower priority queue if it used its full quantum
                int nextLevel = Math.min(activeLevel + 1, queues.size() - 1);
                queues.get(nextLevel).add(current);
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