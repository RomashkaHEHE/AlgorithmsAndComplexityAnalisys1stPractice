package pavlov24.ui;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;

/** Тепловая карта матрицы весов с подсказкой точного численного значения. */
public final class WeightHeatmapPanel extends JPanel {
    private final String title;
    private double[][] values;
    private String[] columnLabels;

    public WeightHeatmapPanel(String title, int rows, int columns, String[] columnLabels) {
        this.title = title;
        values = new double[rows][columns];
        this.columnLabels = columnLabels == null ? new String[0] : columnLabels.clone();
        setBackground(Color.WHITE);
        setToolTipText("");
    }

    public void setValues(double[][] newValues, String[] labels) {
        values = copy(newValues);
        columnLabels = labels == null ? new String[0] : labels.clone();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setColor(new Color(35, 48, 67));
        g.setFont(getFont().deriveFont(Font.BOLD, 13f));
        g.drawString(title, 10, 18);

        int rows = values.length, columns = rows == 0 ? 0 : values[0].length;
        if (rows == 0 || columns == 0) { g.dispose(); return; }
        int left = 12, top = columnLabels.length == columns ? 43 : 30;
        int availableWidth = Math.max(columns, getWidth() - 24);
        int availableHeight = Math.max(rows, getHeight() - top - 16);
        int cellWidth = Math.max(1, availableWidth / columns);
        int cellHeight = Math.max(1, availableHeight / rows);
        // Одна и та же шкала между эпохами: цвет можно сравнивать во времени.
        double scale = 1.0;

        if (columnLabels.length == columns) {
            g.setFont(getFont().deriveFont(Font.PLAIN, 11f));
            g.setColor(new Color(78, 91, 109));
            for (int c = 0; c < columns; c++) {
                int x = left + c * cellWidth;
                g.drawString(columnLabels[c], x + Math.max(1, (cellWidth - g.getFontMetrics().stringWidth(columnLabels[c])) / 2), top - 8);
            }
        }

        for (int row = 0; row < rows; row++) {
            for (int column = 0; column < columns; column++) {
                int x = left + column * cellWidth;
                int y = top + row * cellHeight;
                g.setColor(weightColor(values[row][column] / scale));
                g.fillRect(x, y, cellWidth, cellHeight);
                g.setColor(new Color(255, 255, 255, 120));
                g.drawRect(x, y, cellWidth, cellHeight);
            }
        }
        g.setColor(new Color(89, 102, 121));
        g.setFont(getFont().deriveFont(Font.PLAIN, 10f));
        g.drawString("синий: отрицательный   белый: около 0   красный: положительный (шкала ±1)", 10, getHeight() - 4);
        g.dispose();
    }

    @Override
    public String getToolTipText(MouseEvent event) {
        int rows = values.length, columns = rows == 0 ? 0 : values[0].length;
        if (rows == 0 || columns == 0) return null;
        int top = columnLabels.length == columns ? 43 : 30;
        int cellWidth = Math.max(1, Math.max(columns, getWidth() - 24) / columns);
        int cellHeight = Math.max(1, Math.max(rows, getHeight() - top - 16) / rows);
        int column = (event.getX() - 12) / cellWidth;
        int row = (event.getY() - top) / cellHeight;
        if (row < 0 || row >= rows || column < 0 || column >= columns) return null;
        return String.format("[%d, %d] вес = %.6f", row, column, values[row][column]);
    }

    private static Color weightColor(double value) {
        value = Math.max(-1.0, Math.min(1.0, value));
        Color neutral = new Color(245, 247, 250);
        Color extreme = value >= 0.0 ? new Color(214, 75, 68) : new Color(48, 112, 185);
        double amount = Math.abs(value);
        return new Color(
                (int) Math.round(neutral.getRed() * (1 - amount) + extreme.getRed() * amount),
                (int) Math.round(neutral.getGreen() * (1 - amount) + extreme.getGreen() * amount),
                (int) Math.round(neutral.getBlue() * (1 - amount) + extreme.getBlue() * amount));
    }

    private static double[][] copy(double[][] source) {
        double[][] result = new double[source.length][];
        for (int i = 0; i < source.length; i++) result[i] = source[i].clone();
        return result;
    }
}
