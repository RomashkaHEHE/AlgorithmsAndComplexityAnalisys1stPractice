package pavlov24.ui;

import pavlov24.training.TrainingPoint;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/** Два живых графика: train/test cross-entropy и test accuracy по эпохам. */
public final class TrainingHistoryPanel extends JPanel {
    private final List<TrainingPoint> points = new ArrayList<>();

    public TrainingHistoryPanel() {
        setPreferredSize(new Dimension(760, 220));
        setBackground(Color.WHITE);
        setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new Color(215, 222, 232)),
                javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8)));
    }

    public void setPoints(List<TrainingPoint> newPoints) {
        points.clear();
        points.addAll(newPoints);
        repaint();
    }

    public void addPoint(TrainingPoint point) {
        points.add(point);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int gap = 24;
        int panelWidth = (getWidth() - gap) / 2;
        drawLossPlot(g, 8, 8, panelWidth, getHeight() - 16);
        drawAccuracyPlot(g, panelWidth + gap, 8, panelWidth, getHeight() - 16);
        g.dispose();
    }

    private void drawLossPlot(Graphics2D g, int x, int y, int width, int height) {
        g.setColor(new Color(28, 42, 62));
        g.setFont(getFont().deriveFont(Font.BOLD, 13f));
        g.drawString("Cross-entropy", x + 8, y + 15);
        int left = x + 38, top = y + 27, plotWidth = width - 52, plotHeight = height - 55;
        double max = 1.5;
        for (TrainingPoint point : points) max = Math.max(max, Math.max(point.trainLoss(), point.testLoss()) * 1.05);
        drawAxes(g, left, top, plotWidth, plotHeight, max, "0", String.format("%.1f", max));
        drawSeries(g, left, top, plotWidth, plotHeight, max, true, new Color(41, 148, 107));
        drawSeries(g, left, top, plotWidth, plotHeight, max, false, new Color(49, 112, 207));
        drawLegend(g, left + 6, top + plotHeight + 31,
                new Color(41, 148, 107), "train", new Color(49, 112, 207), "test");
    }

    private void drawAccuracyPlot(Graphics2D g, int x, int y, int width, int height) {
        g.setColor(new Color(28, 42, 62));
        g.setFont(getFont().deriveFont(Font.BOLD, 13f));
        g.drawString("Точность на test", x + 8, y + 15);
        int left = x + 38, top = y + 27, plotWidth = width - 52, plotHeight = height - 55;
        drawAxes(g, left, top, plotWidth, plotHeight, 1.0, "0%", "100%");
        if (points.isEmpty()) return;
        g.setColor(new Color(132, 83, 190));
        g.setStroke(new BasicStroke(2.3f));
        int denominator = Math.max(1, points.size() - 1);
        for (int i = 1; i < points.size(); i++) {
            int x1 = left + (i - 1) * plotWidth / denominator;
            int x2 = left + i * plotWidth / denominator;
            int y1 = top + plotHeight - (int) Math.round(points.get(i - 1).testAccuracy() * plotHeight);
            int y2 = top + plotHeight - (int) Math.round(points.get(i).testAccuracy() * plotHeight);
            g.drawLine(x1, y1, x2, y2);
            g.fillOval(x2 - 3, y2 - 3, 6, 6);
        }
        if (points.size() == 1) {
            int pointY = top + plotHeight - (int) Math.round(points.get(0).testAccuracy() * plotHeight);
            g.fillOval(left - 3, pointY - 3, 6, 6);
        }
    }

    private void drawAxes(Graphics2D g, int left, int top, int width, int height,
                          double maxY, String bottomLabel, String topLabel) {
        g.setStroke(new BasicStroke(1f));
        g.setFont(getFont().deriveFont(Font.PLAIN, 10f));
        for (int step = 0; step <= 4; step++) {
            int y = top + step * height / 4;
            g.setColor(new Color(231, 235, 241));
            g.drawLine(left, y, left + width, y);
        }
        g.setColor(new Color(107, 119, 137));
        g.drawString(topLabel, 2, top + 4);
        g.drawString(bottomLabel, 2, top + height);
        g.drawLine(left, top, left, top + height);
        g.drawLine(left, top + height, left + width, top + height);
        g.drawString("эпоха", left + width - 32, top + height + 27);
    }

    private void drawSeries(Graphics2D g, int left, int top, int width, int height,
                            double maxY, boolean training, Color color) {
        if (points.isEmpty()) return;
        g.setColor(color);
        g.setStroke(new BasicStroke(2.0f));
        int denominator = Math.max(1, points.size() - 1);
        for (int i = 1; i < points.size(); i++) {
            double value1 = training ? points.get(i - 1).trainLoss() : points.get(i - 1).testLoss();
            double value2 = training ? points.get(i).trainLoss() : points.get(i).testLoss();
            int x1 = left + (i - 1) * width / denominator;
            int x2 = left + i * width / denominator;
            int y1 = top + height - (int) Math.round(Math.min(1.0, value1 / maxY) * height);
            int y2 = top + height - (int) Math.round(Math.min(1.0, value2 / maxY) * height);
            g.drawLine(x1, y1, x2, y2);
            g.fillOval(x2 - 2, y2 - 2, 5, 5);
        }
        if (points.size() == 1) {
            double value = training ? points.get(0).trainLoss() : points.get(0).testLoss();
            int pointY = top + height - (int) Math.round(Math.min(1.0, value / maxY) * height);
            g.fillOval(left - 2, pointY - 2, 5, 5);
        }
    }

    private void drawLegend(Graphics2D g, int x, int y, Color firstColor, String first,
                            Color secondColor, String second) {
        g.setFont(getFont().deriveFont(Font.PLAIN, 10f));
        g.setColor(firstColor);
        g.fillOval(x, y - 7, 8, 8);
        g.setColor(new Color(75, 86, 102));
        g.drawString(first, x + 12, y);
        g.setColor(secondColor);
        g.fillOval(x + 52, y - 7, 8, 8);
        g.setColor(new Color(75, 86, 102));
        g.drawString(second, x + 64, y);
    }
}
