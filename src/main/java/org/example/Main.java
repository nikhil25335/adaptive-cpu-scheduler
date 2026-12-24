package org.example;

import org.example.ml.BurstTimePredictor;
import org.example.model.ProcessControlBlock;
import org.example.model.SimulationResult;
import org.example.scheduler.*;
import org.example.ui.BenchmarkChart;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Main {
    public static void main(String[] args) {
        try {
            // 1. Train the Weka ML model on 500 historical processes
            System.out.println("Training Weka Linear Regression model...");
            BurstTimePredictor predictor = new BurstTimePredictor();
            predictor.trainWithSyntheticData(500, 42L);
            System.out.println("Model trained successfully!\n");

            // 2. Generate a NEW test workload of 50 processes (unseen by the model)
            List<ProcessControlBlock> workload = generateTestWorkload(50, 99L);

            // 3. Use the ML model to predict burst time for each incoming process
            double totalAbsError = 0;
            for (ProcessControlBlock p : workload) {
                double predicted = predictor.predict(p);
                p.setPredictedBurstTime(predicted);
                totalAbsError += Math.abs(predicted - p.getActualBurstTime());
            }
            double mae = totalAbsError / workload.size();
            System.out.printf("ML Model Mean Absolute Error (MAE): %.2f time units%n%n", mae);

            // 4. Register all schedulers (Polymorphism via Strategy Pattern)
            List<Scheduler> schedulers = List.of(
                    new FCFSScheduler(),
                    new RoundRobinScheduler(4),
                    new MLFQScheduler(),
                    new MLGuidedSJFScheduler()
            );

            // 5. Run benchmark and print comparison table
            System.out.printf("%-22s | %-15s | %-18s | %-15s%n",
                    "Algorithm", "Avg Wait Time", "Avg Turnaround", "Context Switches");
            System.out.println("----------------------------------------------------------------------------");

            List<SimulationResult> results = new ArrayList<>();
            for (Scheduler scheduler : schedulers) {
                SimulationResult result = scheduler.schedule(workload);
                results.add(result);
                result.printRow();
            }

            // 6. Launch Java Swing benchmark comparison chart
            BenchmarkChart.show(results);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static List<ProcessControlBlock> generateTestWorkload(int count, long seed) {
        List<ProcessControlBlock> list = new ArrayList<>();
        Random rand = new Random(seed);

        for (int i = 1; i <= count; i++) {
            int arrival = rand.nextInt(40);            // Arrives between t=0 and t=39
            int memory = 16 + rand.nextInt(512);       // 16 MB to 528 MB
            int ioWait = rand.nextInt(91);             // 0% to 90% I/O wait
            int priority = 1 + rand.nextInt(5);        // 1 to 5

            double noise = rand.nextGaussian() * 2.0;
            int actualBurst = (int) Math.max(1, Math.round(
                    4.0 + (memory * 0.04) - (ioWait * 0.12) + (priority * 1.1) + noise
            ));

            list.add(new ProcessControlBlock(i, arrival, actualBurst, memory, ioWait, priority));
        }
        return list;
    }
}