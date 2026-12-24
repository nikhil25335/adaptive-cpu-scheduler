package org.example.ml;

import org.example.model.ProcessControlBlock;
import weka.classifiers.functions.LinearRegression;
import weka.core.Attribute;
import weka.core.DenseInstance;
import weka.core.Instance;
import weka.core.Instances;

import java.util.ArrayList;
import java.util.Random;

public class BurstTimePredictor {
    private final LinearRegression model;
    private final Instances datasetStructure;

    public BurstTimePredictor() {
        this.model = new LinearRegression();
        this.datasetStructure = createDatasetStructure();
    }

    // Define the columns (features + target) for Weka
    private Instances createDatasetStructure() {
        ArrayList<Attribute> attributes = new ArrayList<>();
        attributes.add(new Attribute("memoryFootprintMB")); // index 0
        attributes.add(new Attribute("ioWaitRatio"));       // index 1
        attributes.add(new Attribute("priority"));          // index 2
        attributes.add(new Attribute("burstTime"));         // index 3 (target)

        Instances structure = new Instances("ProcessWorkload", attributes, 0);
        structure.setClassIndex(3); // We are predicting burstTime
        return structure;
    }

    // Generates realistic training data and trains the Weka model
    public void trainWithSyntheticData(int numSamples, long seed) throws Exception {
        Instances trainingData = new Instances(datasetStructure, numSamples);
        Random rand = new Random(seed);

        for (int i = 0; i < numSamples; i++) {
            int memory = 16 + rand.nextInt(512);      // 16 MB to 528 MB
            int ioWait = rand.nextInt(91);            // 0% to 90% I/O wait
            int priority = 1 + rand.nextInt(5);       // 1 (high) to 5 (low)

            // Realistic relationship with a bit of noise:
            // Higher memory & lower I/O wait generally mean longer CPU bursts
            double noise = rand.nextGaussian() * 2.0;
            double burst = 4.0 + (memory * 0.04) - (ioWait * 0.12) + (priority * 1.1) + noise;
            burst = Math.max(1.0, Math.round(burst));

            Instance row = new DenseInstance(4);
            row.setValue(0, memory);
            row.setValue(1, ioWait);
            row.setValue(2, priority);
            row.setValue(3, burst);
            trainingData.add(row);
        }

        model.buildClassifier(trainingData);
    }

    // Predicts burst time for a newly arrived process using ONLY arrival features
    public double predict(ProcessControlBlock p) throws Exception {
        Instance instance = new DenseInstance(4);
        instance.setDataset(datasetStructure);
        instance.setValue(0, p.getMemoryFootprintMB());
        instance.setValue(1, p.getIoWaitRatio());
        instance.setValue(2, p.getPriority());

        double predicted = model.classifyInstance(instance);
        return Math.max(1.0, predicted); // Burst time can never be <= 0
    }
}