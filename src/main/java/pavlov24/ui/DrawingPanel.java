package pavlov24.ui;

import pavlov24.data.ArrowSample;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import java.util.function.Consumer;

/** Интерактивное поле 16x16; изменённое изображение передаётся слушателю. */
public final class DrawingPanel extends JPanel {
    private final double[] pixels = new double[ArrowSample.PIXEL_COUNT];
    private Consumer<double[]> pixelsChanged = ignored -> { };
    private int previousColumn = -1;
    private int previousRow = -1;

    public DrawingPanel() {
        setPreferredSize(new Dimension(480, 480));
        setMinimumSize(new Dimension(320, 320));
        setBackground(Color.WHITE);
        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent event) {
                previousColumn = columnAt(event.getX());
                previousRow = rowAt(event.getY());
                paintCell(previousColumn, previousRow);
            }

            @Override public void mouseDragged(MouseEvent event) {
                int column = columnAt(event.getX());
                int row = rowAt(event.getY());
                if (previousColumn >= 0 && previousRow >= 0) {
                    drawLine(previousColumn, previousRow, column, row);
                } else {
                    paintCell(column, row);
                }
                previousColumn = column;
                previousRow = row;
            }

            @Override public void mouseReleased(MouseEvent event) {
                previousColumn = -1;
                previousRow = -1;
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    public void setPixelsChangedListener(Consumer<double[]> listener) {
        pixelsChanged = listener == null ? ignored -> { } : listener;
    }

    public double[] pixels() { return pixels.clone(); }

    public void clear() {
        Arrays.fill(pixels, 0.0);
        repaint();
        pixelsChanged.accept(pixels());
    }

    private void drawLine(int x0, int y0, int x1, int y1) {
        int dx = Math.abs(x1 - x0), sx = x0 < x1 ? 1 : -1;
        int dy = -Math.abs(y1 - y0), sy = y0 < y1 ? 1 : -1;
        int error = dx + dy;
        while (true) {
            paintCell(x0, y0);
            if (x0 == x1 && y0 == y1) break;
            int twiceError = 2 * error;
            if (twiceError >= dy) { error += dy; x0 += sx; }
            if (twiceError <= dx) { error += dx; y0 += sy; }
        }
    }

    private void paintCell(int column, int row) {
        if (column < 0 || column >= ArrowSample.SIDE || row < 0 || row >= ArrowSample.SIDE) return;
        int index = row * ArrowSample.SIDE + column;
        if (pixels[index] != 1.0) {
            pixels[index] = 1.0;
            repaint();
            pixelsChanged.accept(pixels());
        }
    }

    private int columnAt(int x) {
        return (int) ((long) x * ArrowSample.SIDE / Math.max(1, getWidth()));
    }

    private int rowAt(int y) {
        return (int) ((long) y * ArrowSample.SIDE / Math.max(1, getHeight()));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int cellWidth = getWidth() / ArrowSample.SIDE;
        int cellHeight = getHeight() / ArrowSample.SIDE;
        for (int row = 0; row < ArrowSample.SIDE; row++) {
            for (int column = 0; column < ArrowSample.SIDE; column++) {
                int x = column * getWidth() / ArrowSample.SIDE;
                int y = row * getHeight() / ArrowSample.SIDE;
                int x2 = (column + 1) * getWidth() / ArrowSample.SIDE;
                int y2 = (row + 1) * getHeight() / ArrowSample.SIDE;
                g.setColor(pixels[row * ArrowSample.SIDE + column] > 0.0 ? new Color(25, 38, 58) : Color.WHITE);
                g.fillRect(x, y, x2 - x, y2 - y);
                g.setColor(new Color(218, 225, 234));
                g.setStroke(new BasicStroke(1f));
                g.drawRect(x, y, x2 - x, y2 - y);
            }
        }
        g.dispose();
    }
}
