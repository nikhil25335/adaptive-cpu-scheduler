package org.example.scheduler;

import org.example.model.ProcessControlBlock;
import org.example.model.SimulationResult;
import java.util.List;

public interface Scheduler {
    String getName();
    SimulationResult schedule(List<ProcessControlBlock> processes);
}