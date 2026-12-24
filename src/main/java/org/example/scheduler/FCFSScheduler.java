package org.example.scheduler;

import org.example.model.ProcessControlBlock;
import org.example.model.SimulationResult;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class FCFSScheduler implements Scheduler {

    @Override
    public String getName() {
        return "FCFS";
    }

    @Override
    public SimulationResult schedule(List<ProcessControlBlock> processes) {
        List<ProcessControlBlock> list = new ArrayList<>();
        for (ProcessControlBlock p : processes) list.add(p.copy());

        // Sort by arrival time
        list.sort(Comparator.comparingInt(ProcessControlBlock::getArrivalTime));

        int currentTime = 0;
        double totalWaiting = 0;
        double totalTurnaround = 0;
        int contextSwitches = 0;

        for (int i = 0; i < list.size(); i++) {
            ProcessControlBlock p = list.get(i);
            if (currentTime < p.getArrivalTime()) {
                currentTime = p.getArrivalTime();
            }

            p.setStartTime(currentTime);
            currentTime += p.getActualBurstTime();
            p.setCompletionTime(currentTime);
            p.setTurnaroundTime(p.getCompletionTime() - p.getArrivalTime());
            p.setWaitingTime(p.getTurnaroundTime() - p.getActualBurstTime());

            totalWaiting += p.getWaitingTime();
            totalTurnaround += p.getTurnaroundTime();

            if (i < list.size() - 1) contextSwitches++;
        }

        int n = list.size();
        return new SimulationResult(getName(), totalWaiting / n, totalTurnaround / n, contextSwitches);
    }
}