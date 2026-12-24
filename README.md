# Adaptive CPU Task Scheduler (ML-Guided SJF)

A pure-Java CPU scheduling simulator that combines Operating Systems, Machine Learning (Weka), and Object-Oriented Design to solve the classic Shortest Job First (SJF) prediction problem.

---

## 1. The Problem: Why SJF Isn't Used Directly in Real OSes
In Operating Systems, Shortest Job First (SJF) is mathematically proven to produce the minimum possible average waiting time for a given set of processes. By running shorter jobs first, it avoids the Convoy Effect (where quick tasks get stuck behind massive CPU-bound tasks).

The catch is the "Prediction Paradox": an OS cannot see into the future. When a new process enters the ready queue, the CPU has no way of knowing its exact burst time beforehand. Because of this, real-world operating systems have to fall back on compromises like Round Robin or Multi-Level Feedback Queue (MLFQ).

## 2. Why Not Just Use MLFQ?
MLFQ is the classic real-world approximation of SJF. It puts every new process into a high-priority queue and demotes it to lower queues if it uses up its time quantum. However, MLFQ still has three major blind spots that Machine Learning addresses:

- Reactive vs. Proactive: MLFQ assumes every new process is short and only learns otherwise after wasting time slices and triggering context switches. An ML model predicts burst time at arrival.
- Manual Tuning: MLFQ requires hardcoding queue counts, time quantums, and boost intervals for specific workloads. An ML model adapts to the historical workload automatically.
- Single-Dimensional Feedback: Classic MLFQ only tracks whether a process exceeded its CPU quantum. An ML model can use multiple arrival-time features together (memory footprint, I/O wait ratio, priority).

---

## 3. How This Project Works

### Machine Learning Pipeline (`BurstTimePredictor.java`)
- Uses Weka's `LinearRegression` classifier in pure Java (no Python bridge required).
- Trains on 500 synthetic historical processes generated with realistic correlations and Gaussian noise:
    - Higher memory footprint and lower I/O wait ratio generally correlate with longer CPU bursts.
- Features used at arrival:
    - `memoryFootprintMB` (16 MB to 528 MB)
    - `ioWaitRatio` (0% to 90%)
    - `priority` (1 = highest, 5 = lowest)
- Target variable: `burstTime`.
- Evaluation: Tested on 50 unseen processes with a different random seed, achieving a Mean Absolute Error (MAE) of 1.39 time units.

### Anti-Starvation with Aging (`MLGuidedSJFScheduler.java`)
Pure SJF can starve long-running processes if short jobs keep arriving continuously. To prevent this, the scheduler computes an effective burst time before selecting the next process:

    effectiveBurst = predictedBurstTime - (agingFactor * waitTime)

With the default `agingFactor = 0.05`, every 20 time units a process spends waiting reduces its effective burst score by 1. Over time, even the longest process is guaranteed to reach the front of the queue.

### Object-Oriented Architecture
- Strategy Pattern: All scheduling algorithms (`FCFSScheduler`, `RoundRobinScheduler`, `MLFQScheduler`, `MLGuidedSJFScheduler`) implement a common `Scheduler` interface. `Main.java` runs them polymorphically on identical copies of the same workload.
- Encapsulation: `ProcessControlBlock` stores process state, arrival-time features, ML predictions, and execution metrics, exposing a `copy()` method so algorithms never mutate each other's data.
- Separation of Concerns: Distinct packages separate data models (`model`), ML logic (`ml`), OS scheduling algorithms (`scheduler`), and visualization (`ui`).

---

## 4. Benchmark Results (50 Simulated Processes)
ML Model Mean Absolute Error (MAE): 1.39 time units

| Algorithm | Avg Wait Time | Avg Turnaround | Context Switches |
| :--- | :---: | :---: | :---: |
| FCFS | 309.98 | 323.74 | 49 |
| Round Robin (q=4) | 420.04 | 433.80 | 187 |
| MLFQ (3 Queues: q=4, 8, 16) | 399.84 | 413.60 | 118 |
| ML-Guided SJF (Aging) | 221.70 | 235.46 | 49 |

Key Takeaways:
- 28.5% lower average waiting time than FCFS.
- 44.6% lower average waiting time than MLFQ.
- 47.2% lower average waiting time than Round Robin.
- Minimum possible context switches (49 switches for 50 processes), avoiding the preemption overhead of Round Robin (187) and MLFQ (118).

---

## 5. Tech Stack
- Language: Java 21 (Oracle OpenJDK)
- Machine Learning: Weka 3.8.6 (`weka-stable`)
- Build Tool: Maven
- Visualization: Java Swing (`BenchmarkChart` dual bar chart)

---

## 6. Project Structure
```text
src/main/java/org/example/
├── ml/
│   └── BurstTimePredictor.java
├── model/
│   ├── ProcessControlBlock.java
│   └── SimulationResult.java
├── scheduler/
│   ├── Scheduler.java
│   ├── FCFSScheduler.java
│   ├── RoundRobinScheduler.java
│   ├── MLFQScheduler.java
│   └── MLGuidedSJFScheduler.java
├── ui/
│   └── BenchmarkChart.java
└── Main.java
```
---

## 7. How to Run
1. Clone or open the project in IntelliJ IDEA (with JDK 21 configured).
2. Let Maven download the `nz.ac.waikato.cms.weka:weka-stable:3.8.6` dependency from `pom.xml`.
3. Run `src/main/java/org/example/Main.java`.
4. View the MAE and comparison table in the console, along with the Swing bar chart window comparing Average Waiting Time and Context Switches.

---

## 8. Limitations & Future Improvements
- Synthetic Data: The model is currently trained on generated workloads. Future work could import real OS process traces (CSV/ARFF).
- Preemptive Version: Extend ML-Guided SJF to Shortest Remaining Time First (SRTF) using live remaining-time estimates.
- Non-Linear Models: Benchmark Weka `RandomForest` or `M5P` decision trees against `LinearRegression` for complex, non-linear workloads.
- Gantt Chart UI: Add a timeline/Gantt chart view to the Swing UI to visualize process execution order step-by-step.
