package pavlov24.ui;

import pavlov24.training.NetworkWeights;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

/** График L2-нормы изменения матриц W1 и W2 между эпохами. */
public final class WeightChangePanel extends JPanel {
    private record Change(int epoch, double inputLayer, double outputLayer) { }
    private final List<Change> changes = new ArrayList<>();
    private NetworkWeights previous;
    private String lastSummary = "Изменение весов появится после первой эпохи";

    public WeightChangePanel() {
        setPreferredSize(new java.awt.Dimension(500, 160));
        setBackground(Color.WHITE);
    }

    public String addSnapshot(int epoch, NetworkWeights current) {
        if (previous != null) {
            double inputDelta = distance(current, previous, true);
            double outputDelta = distance(current, previous, false);
            changes.add(new Change(epoch, inputDelta, outputDelta));
            lastSummary = String.format("Эпоха %d: ||ΔW₁||₂ = %.5f, ||ΔW₂||₂ = %.5f",
                    epoch, inputDelta, outputDelta);
        } else {
            lastSummary = "Эпоха 0: начальные веса";
        }
        previous = current;
        repaint();
        return lastSummary;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int left = 48, top = 25, width = getWidth() - 66, height = getHeight() - 53;
        g.setColor(new Color(35, 48, 67));
        g.setFont(getFont().deriveFont(Font.BOLD, 13f));
        g.drawString("Насколько веса изменились за эпоху (L2-норма)", 8, 16);
        if (changes.isEmpty()) {
            g.setColor(new Color(105, 117, 134));
            g.setFont(getFont().deriveFont(Font.PLAIN, 12f));
            g.drawString("Нажмите «Одна эпоха», чтобы увидеть первое изменение.", left, top + height / 2);
            g.dispose();
            return;
        }

        double max = 1e-9;
        for (Change change : changes) max = Math.max(max, Math.max(change.inputLayer(), change.outputLayer()));
        for (int i = 0; i <= 4; i++) {
            int y = top + i * height / 4;
            g.setColor(new Color(231, 235, 241));
            g.drawLine(left, y, left + width, y);
        }
        g.setColor(new Color(112, 124, 140));
        g.drawLine(left, top, left, top + height);
        g.drawLine(left, top + height, left + width, top + height);
        drawSeries(g, true, left, top, width, height, max, new Color(46, 123, 204));
        drawSeries(g, false, left, top, width, height, max, new Color(210, 89, 72));
        drawLegend(g, 8, getHeight() - 5, new Color(46, 123, 204), "W₁ (пиксели → скрытый слой)",
                new Color(210, 89, 72), "W₂ (скрытый слой → классы)");
        g.dispose();
    }

    private void drawSeries(Graphics2D g, boolean inputLayer, int left, int top, int width,
                            int height, double max, Color color) {
        g.setColor(color);
        g.setStroke(new BasicStroke(2.2f));
        int denominator = Math.max(1, changes.size() - 1);
        for (int i = 0; i < changes.size(); i++) {
            int x = left + i * width / denominator;
            double value = inputLayer ? changes.get(i).inputLayer() : changes.get(i).outputLayer();
            int y = top + height - (int) Math.round(value / max * height);
            g.fillOval(x - 3, y - 3, 6, 6);
            if (i > 0) {
                Change previousChange = changes.get(i - 1);
                double previousValue = inputLayer ? previousChange.inputLayer() : previousChange.outputLayer();
                int previousX = left + (i - 1) * width / denominator;
                int previousY = top + height - (int) Math.round(previousValue / max * height);
                g.drawLine(previousX, previousY, x, y);
            }
        }
    }

    private void drawLegend(Graphics2D g, int x, int y, Color firstColor, String first,
                            Color secondColor, String second) {
        g.setFont(getFont().deriveFont(Font.PLAIN, 10f));
        g.setColor(firstColor);
        g.fillOval(x, y - 8, 8, 8);
        g.setColor(new Color(72, 83, 100));
        g.drawString(first, x + 12, y);
        int secondX = x + 170;
        g.setColor(secondColor);
        g.fillOval(secondX, y - 8, 8, 8);
        g.setColor(new Color(72, 83, 100));
        g.drawString(second, secondX + 12, y);
    }

    private static double distance(NetworkWeights a, NetworkWeights b, boolean inputLayer) {
        double sum = 0.0;
        if (inputLayer) {
            for (int i = 0; i < a.inputSize(); i++) {
                for (int h = 0; h < a.hiddenSize(); h++) {
                    double difference = a.inputWeight(i, h) - b.inputWeight(i, h);
                    sum += difference * difference;
                }
            }
        } else {
            for (int h = 0; h < a.hiddenSize(); h++) {
                for (int o = 0; o < a.outputSize(); o++) {
                    double difference = a.outputWeight(h, o) - b.outputWeight(h, o);
                    sum += difference * difference;
                }
            }
        }
        return Math.sqrt(sum);
    }
}
