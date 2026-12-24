package org.example.ui;

import org.example.model.SimulationResult;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class BenchmarkChart extends JPanel {
    private final List<SimulationResult> results;
    private final boolean showWaitTime; // true = Avg Wait Time, false = Context Switches

    public BenchmarkChart(List<SimulationResult> results, boolean showWaitTime) {
        this.results = results;
        this.showWaitTime = showWaitTime;
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();
        int padding = 60;
        int chartWidth = width - 2 * padding;
        int chartHeight = height - 2 * padding;

        // Title
        String title = showWaitTime ? "Average Waiting Time (Lower is Better)" : "Context Switches (Lower is Better)";
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.setColor(new Color(33, 37, 41));
        int titleWidth = g2.getFontMetrics().stringWidth(title);
        g2.drawString(title, (width - titleWidth) / 2, 30);

        // Find max value for scaling
        double maxVal = 0;
        for (SimulationResult r : results) {
            double val = showWaitTime ? r.getAvgWaitingTime() : r.getContextSwitches();
            if (val > maxVal) maxVal = val;
        }
        maxVal = Math.max(1, maxVal * 1.15);

        // Axes
        g2.setColor(new Color(180, 180, 180));
        g2.drawLine(padding, padding, padding, height - padding);
        g2.drawLine(padding, height - padding, width - padding, height - padding);

        int barCount = results.size();
        int slotWidth = chartWidth / barCount;
        int barWidth = Math.min(80, slotWidth - 30);

        Color[] colors = {
                new Color(108, 117, 125), // FCFS - Gray
                new Color(220, 53, 69),   // RR - Red
                new Color(255, 193, 7),   // MLFQ - Amber
                new Color(25, 135, 84)    // ML-Guided SJF - Green
        };

        for (int i = 0; i < barCount; i++) {
            SimulationResult r = results.get(i);
            double val = showWaitTime ? r.getAvgWaitingTime() : r.getContextSwitches();
            int barHeight = (int) ((val / maxVal) * chartHeight);

            int x = padding + i * slotWidth + (slotWidth - barWidth) / 2;
            int y = height - padding - barHeight;

            // Bar
            g2.setColor(colors[i % colors.length]);
            g2.fillRoundRect(x, y, barWidth, barHeight, 8, 8);

            // Value label on top of bar
            g2.setFont(new Font("SansSerif", Font.BOLD, 12));
            g2.setColor(Color.BLACK);
            String valStr = showWaitTime ? String.format("%.1f", val) : String.valueOf((int) val);
            int valW = g2.getFontMetrics().stringWidth(valStr);
            g2.drawString(valStr, x + (barWidth - valW) / 2, y - 8);

            // Algorithm label below axis
            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            String label = r.getAlgorithmName();
            int labelW = g2.getFontMetrics().stringWidth(label);
            g2.drawString(label, x + (barWidth - labelW) / 2, height - padding + 20);
        }
    }

    public static void show(List<SimulationResult> results) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Adaptive CPU Scheduler — Benchmark Results");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(950, 480);
            frame.setLayout(new GridLayout(1, 2));
            frame.add(new BenchmarkChart(results, true));
            frame.add(new BenchmarkChart(results, false));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}