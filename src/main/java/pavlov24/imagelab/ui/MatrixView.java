package pavlov24.imagelab.ui;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.GridLayout;

/** Небольшая подписанная матрица с подсветкой текущей ячейки и блока. */
final class MatrixView extends JPanel {
    private final String title;
    private final Color activeColor;
    private final Color blockColor;

    MatrixView(String title, Color activeColor, Color blockColor) {
        super(new GridLayout(1, 1));
        this.title = title;
        this.activeColor = activeColor;
        this.blockColor = blockColor;
        setOpaque(false);
    }

    void show(double[][] values, int activeRow, int activeColumn, int blockRow, int blockColumn, int blockSize) {
        removeAll();
        JPanel content = new JPanel(new java.awt.BorderLayout(4, 4));
        content.setOpaque(false);
        JLabel heading = new JLabel(title, JLabel.CENTER);
        heading.setFont(heading.getFont().deriveFont(java.awt.Font.BOLD, 16f));
        content.add(heading, java.awt.BorderLayout.NORTH);
        JPanel grid = new JPanel(new GridLayout(values.length, values[0].length, 2, 2));
        grid.setOpaque(false);
        for (int row = 0; row < values.length; row++) {
            for (int column = 0; column < values[row].length; column++) {
                JLabel cell = new JLabel(format(values[row][column]), JLabel.CENTER);
                cell.setOpaque(true);
                boolean inBlock = blockRow >= 0 && row >= blockRow && row < blockRow + blockSize
                        && column >= blockColumn && column < blockColumn + blockSize;
                cell.setBackground(row == activeRow && column == activeColumn ? activeColor
                        : inBlock ? blockColor : Color.WHITE);
                cell.setBorder(BorderFactory.createLineBorder(new Color(205, 214, 225)));
                grid.add(cell);
            }
        }
        content.add(grid, java.awt.BorderLayout.CENTER);
        add(content);
        revalidate();
        repaint();
    }

    private String format(double value) {
        if (Math.abs(value - Math.rint(value)) < 1e-9) return String.format("%.0f", value);
        return String.format("%.2f", value);
    }
}
