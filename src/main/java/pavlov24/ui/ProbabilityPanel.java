package pavlov24.ui;

import pavlov24.data.ArrowDirection;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Показывает предсказанный класс и softmax-вероятности четырёх направлений. */
public final class ProbabilityPanel extends JPanel {
    private double[] probabilities = new double[ArrowDirection.values().length];
    private ArrowDirection prediction = ArrowDirection.UP;

    public ProbabilityPanel() {
        setPreferredSize(new Dimension(330, 260));
        setBackground(Color.WHITE);
        setBorder(javax.swing.BorderFactory.createCompoundBorder(
                javax.swing.BorderFactory.createLineBorder(new Color(215, 222, 232)),
                javax.swing.BorderFactory.createEmptyBorder(16, 16, 16, 16)));
    }

    public void setProbabilities(double[] values) {
        if (values.length != ArrowDirection.values().length) {
            throw new IllegalArgumentException("Нужно четыре вероятности");
        }
        probabilities = values.clone();
        int best = 0;
        for (int i = 1; i < values.length; i++) if (values[i] > values[best]) best = i;
        prediction = ArrowDirection.fromIndex(best);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int left = 18, top = 30;
        g.setColor(new Color(27, 40, 60));
        g.setFont(getFont().deriveFont(Font.BOLD, 19f));
        g.drawString("Предсказание: " + prediction.russianName().toLowerCase(), left, top);
        g.setFont(getFont().deriveFont(Font.PLAIN, 14f));
        int rowHeight = 43;
        int barX = left + 82;
        int barWidth = Math.max(60, getWidth() - barX - 48);
        for (ArrowDirection direction : ArrowDirection.values()) {
            int y = top + 35 + direction.index() * rowHeight;
            g.setColor(new Color(83, 96, 116));
            g.drawString(direction.russianName(), left, y + 16);
            g.setColor(new Color(232, 237, 244));
            g.fillRoundRect(barX, y, barWidth, 20, 9, 9);
            g.setColor(direction == prediction ? new Color(47, 119, 213) : new Color(116, 163, 222));
            int filled = (int) Math.round(barWidth * Math.max(0.0, Math.min(1.0, probabilities[direction.index()])));
            if (filled > 0) g.fillRoundRect(barX, y, Math.max(9, filled), 20, 9, 9);
            g.setColor(new Color(27, 40, 60));
            g.drawString(String.format("%.1f%%", probabilities[direction.index()] * 100.0),
                    barX + barWidth + 7, y + 16);
        }
        g.dispose();
    }
}
