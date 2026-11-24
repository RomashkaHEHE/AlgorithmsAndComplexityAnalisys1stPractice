package pavlov24.ui;

import pavlov24.training.BackpropExample;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Чертёж учебной сети 2→2→1 с текущими активациями и значениями связей. */
public final class TinyNetworkDiagram extends JPanel {
    /** Радиус узлов схемы в пикселях. */
    private static final int NODE_RADIUS = 35;
    /** Численная модель, из которой диаграмма читает веса и активации. */
    private final BackpropExample example;
    /** Текущий этап интерфейса, определяющий видимость значений и подсветку связей. */
    private BackpropPhase phase = BackpropPhase.START;

    /**
     * Создаёт схему для заданного фиксированного учебного примера.
     *
     * @param example источник параметров и вычисленных значений; диаграмма их не изменяет
     */
    public TinyNetworkDiagram(BackpropExample example) {
        this.example = example;
        setPreferredSize(new Dimension(620, 410));
        setBackground(Color.WHITE);
    }

    /** Обновляет отображаемый этап и запрашивает повторную отрисовку. */
    public void refresh(BackpropPhase phase) {
        this.phase = phase;
        repaint();
    }

    /** Рисует узлы, веса, значения и активные на текущем шаге связи. */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(36, 49, 68));
        g.setFont(getFont().deriveFont(Font.BOLD, 16f));
        g.drawString("Учебная сеть: 2 входа → 2 скрытых нейрона → 1 выход", 16, 25);
        g.setFont(getFont().deriveFont(Font.PLAIN, 12f));
        g.setColor(new Color(105, 117, 134));
        g.drawString("Значения на связях — веса; цвет показывает, какие связи участвуют в текущем этапе", 16, 45);

        int inputX = 82;
        int hiddenX = getWidth() / 2;
        int outputX = getWidth() - 82;
        int topY = Math.max(112, getHeight() / 2 - 76);
        int bottomY = Math.min(getHeight() - 74, getHeight() / 2 + 76);
        int outputY = (topY + bottomY) / 2;
        int[] inputY = {topY, bottomY};
        int[] hiddenY = {topY, bottomY};

        drawSectionLabel(g, "ВХОД", inputX, 70);
        drawSectionLabel(g, "СКРЫТЫЙ СЛОЙ", hiddenX, 70);
        drawSectionLabel(g, "ВЫХОД", outputX, 70);

        for (int i = 0; i < 2; i++) {
            for (int h = 0; h < 2; h++) {
                Color color = inputEdgeColor();
                int edgeStartX = inputX + NODE_RADIUS - 3;
                int edgeEndX = hiddenX - NODE_RADIUS + 3;
                drawArrow(g, edgeStartX, inputY[i], edgeEndX, hiddenY[h], color);
                // Для двух пересекающихся диагоналей ставим подписи ближе к их разным концам.
                double t = i == h ? 0.50 : 0.28;
                int labelX = (int) Math.round(edgeStartX + t * (edgeEndX - edgeStartX));
                int labelY = (int) Math.round(inputY[i] + t * (hiddenY[h] - inputY[i])) - 10;
                drawEdgeLabel(g, "w" + subscript(i + 1) + subscript(h + 1) + " = "
                        + f(example.inputWeight(i, h)), labelX, labelY);
            }
        }
        for (int h = 0; h < 2; h++) {
            int edgeStartX = hiddenX + NODE_RADIUS - 3;
            int edgeEndX = outputX - NODE_RADIUS + 3;
            drawArrow(g, edgeStartX, hiddenY[h], edgeEndX, outputY, outputEdgeColor());
            double t = 0.52;
            int labelX = (int) Math.round(edgeStartX + t * (edgeEndX - edgeStartX));
            int labelY = (int) Math.round(hiddenY[h] + t * (outputY - hiddenY[h])) - 10;
            drawEdgeLabel(g, "v" + subscript(h + 1) + " = " + f(example.outputWeight(h)), labelX, labelY);
        }

        for (int i = 0; i < 2; i++) {
            drawNode(g, "x" + subscript(i + 1), f(example.input(i)), inputX, inputY[i], true, false);
        }
        boolean hiddenReady = phase.ordinal() >= BackpropPhase.HIDDEN_FORWARD.ordinal();
        for (int h = 0; h < 2; h++) {
            String value = hiddenReady ? "a" + subscript(h + 1) + "=" + f(example.hiddenActivation(h)) : "ожидает";
            drawNode(g, "h" + subscript(h + 1), value, hiddenX, hiddenY[h],
                    hiddenReady, isHiddenDeltaPhase());
        }
        boolean outputReady = phase.ordinal() >= BackpropPhase.OUTPUT_FORWARD.ordinal();
        String outputValue = outputReady ? "ŷ=" + f(example.prediction()) : "ожидает";
        drawNode(g, "ŷ", outputValue, outputX, outputY,
                outputReady, phase == BackpropPhase.OUTPUT_DELTA);
        g.setColor(new Color(90, 102, 120));
        g.setFont(getFont().deriveFont(Font.PLAIN, 12f));
        g.drawString("цель y = " + f(example.target()), outputX - 40, outputY + NODE_RADIUS + 24);
        g.dispose();
    }

    /** Выбирает цвет связей входного слоя в зависимости от активного этапа backprop. */
    private Color inputEdgeColor() {
        return switch (phase) {
            case HIDDEN_FORWARD, GRADIENTS, UPDATE -> new Color(39, 139, 100);
            case HIDDEN_DELTA -> new Color(119, 92, 177);
            default -> new Color(190, 199, 211);
        };
    }

    /** Выбирает цвет выходных связей в зависимости от активного этапа backprop. */
    private Color outputEdgeColor() {
        return switch (phase) {
            case OUTPUT_FORWARD, OUTPUT_DELTA, HIDDEN_DELTA, GRADIENTS, UPDATE -> new Color(39, 139, 100);
            default -> new Color(190, 199, 211);
        };
    }

    /** @return нужно ли выделить скрытые нейроны как получателей обратной ошибки */
    private boolean isHiddenDeltaPhase() {
        return phase == BackpropPhase.HIDDEN_DELTA
                || phase == BackpropPhase.GRADIENTS
                || phase == BackpropPhase.UPDATE;
    }

    /** Рисует центрированную подпись над одним из слоёв. */
    private void drawSectionLabel(Graphics2D g, String text, int centerX, int y) {
        g.setFont(getFont().deriveFont(Font.BOLD, 11f));
        g.setColor(new Color(111, 123, 140));
        int width = g.getFontMetrics().stringWidth(text);
        g.drawString(text, centerX - width / 2, y);
    }

    /** Рисует нейрон, его имя и значение; стиль показывает готовность и подсветку. */
    private void drawNode(Graphics2D g, String title, String value, int x, int y,
                          boolean computed, boolean highlighted) {
        Color fill = highlighted ? new Color(255, 239, 199)
                : computed ? new Color(225, 240, 255) : Color.WHITE;
        g.setColor(fill);
        g.fillOval(x - NODE_RADIUS, y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);
        g.setColor(highlighted ? new Color(212, 137, 35) : new Color(96, 119, 151));
        g.setStroke(new BasicStroke(highlighted ? 3f : 1.8f));
        g.drawOval(x - NODE_RADIUS, y - NODE_RADIUS, NODE_RADIUS * 2, NODE_RADIUS * 2);
        g.setColor(new Color(35, 48, 67));
        g.setFont(getFont().deriveFont(Font.BOLD, 15f));
        int titleWidth = g.getFontMetrics().stringWidth(title);
        g.drawString(title, x - titleWidth / 2, y - 4);
        g.setFont(getFont().deriveFont(Font.PLAIN, 10f));
        int valueWidth = g.getFontMetrics().stringWidth(value);
        g.drawString(value, x - valueWidth / 2, y + 14);
    }

    /** Рисует направленную линию связи между нейронами. */
    private void drawArrow(Graphics2D g, int x1, int y1, int x2, int y2, Color color) {
        g.setColor(color);
        g.setStroke(new BasicStroke(1.6f));
        g.drawLine(x1, y1, x2, y2);
        double angle = Math.atan2(y2 - y1, x2 - x1);
        int size = 7;
        int xA = x2 - (int) (size * Math.cos(angle - Math.PI / 6));
        int yA = y2 - (int) (size * Math.sin(angle - Math.PI / 6));
        int xB = x2 - (int) (size * Math.cos(angle + Math.PI / 6));
        int yB = y2 - (int) (size * Math.sin(angle + Math.PI / 6));
        g.drawLine(x2, y2, xA, yA);
        g.drawLine(x2, y2, xB, yB);
    }

    /** Рисует подпись веса на непрозрачной светлой подложке. */
    private void drawEdgeLabel(Graphics2D g, String text, int centerX, int centerY) {
        g.setFont(getFont().deriveFont(Font.PLAIN, 10f));
        int textWidth = g.getFontMetrics().stringWidth(text);
        int x = centerX - textWidth / 2;
        int y = centerY - g.getFontMetrics().getAscent() / 2;
        g.setColor(new Color(255, 255, 255, 238));
        g.fillRoundRect(x - 4, y - g.getFontMetrics().getAscent(), textWidth + 8,
                g.getFontMetrics().getHeight() + 2, 6, 6);
        g.setColor(new Color(218, 225, 233));
        g.drawRoundRect(x - 4, y - g.getFontMetrics().getAscent(), textWidth + 8,
                g.getFontMetrics().getHeight() + 2, 6, 6);
        g.setColor(new Color(57, 69, 86));
        g.drawString(text, x, y);
    }

    /** Преобразует небольшие индексы в Unicode-подстрочные цифры. */
    private static String subscript(int value) {
        return switch (value) {
            case 0 -> "₀";
            case 1 -> "₁";
            case 2 -> "₂";
            case 3 -> "₃";
            default -> Integer.toString(value);
        };
    }

    /** Форматирует значения узлов и весов для компактного отображения. */
    private static String f(double value) { return String.format("%.3f", value); }
}
