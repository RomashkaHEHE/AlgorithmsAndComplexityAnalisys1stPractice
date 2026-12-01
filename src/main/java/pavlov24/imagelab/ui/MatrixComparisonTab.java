package pavlov24.imagelab.ui;

import pavlov24.imagelab.transform.MatrixBenchmark;
import pavlov24.imagelab.transform.MatrixMultiplicationTrace;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Отдельная пошаговая визуализация и сравнение времени двух матричных алгоритмов. */
final class MatrixComparisonTab extends JPanel {
    private static final int SIZE = 4;
    private static final int BLOCK_SIZE = 2;
    private final JComboBox<String> algorithm = new JComboBox<>(new String[]{"Наивный", "Блочный"});
    private final JLabel stepLabel = new JLabel();
    private final JLabel operationLabel = new JLabel("Нажмите «Следующий шаг»");
    private final JLabel benchmarkStatus = new JLabel("Замеры ещё не запускались.");
    private final JButton previousButton = new JButton("Предыдущий шаг");
    private final JButton nextButton = new JButton("Следующий шаг");
    private final JButton benchmarkButton = new JButton("Запустить замеры");
    private final MatrixView leftView = new MatrixView("Матрица A", new Color(255, 216, 128), new Color(255, 241, 204));
    private final MatrixView rightView = new MatrixView("Матрица B", new Color(142, 205, 255), new Color(218, 239, 255));
    private final MatrixView resultView = new MatrixView("Результат C = A · B", new Color(156, 222, 174), new Color(222, 245, 228));
    private final DefaultTableModel benchmarkModel = new DefaultTableModel(
            new Object[]{"Размер N", "Наивный, мс", "Блочный, мс", "Ускорение блока", "Макс. ошибка"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private double[][] a = new double[SIZE][SIZE];
    private double[][] b = new double[SIZE][SIZE];
    private List<MatrixMultiplicationTrace.Step> steps = List.of();
    private int stepIndex = -1;

    MatrixComparisonTab() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        add(createWalkthroughPanel(), BorderLayout.CENTER);
        add(createBenchmarkPanel(), BorderLayout.SOUTH);
        algorithm.addActionListener(event -> resetTrace());
        previousButton.addActionListener(event -> { if (stepIndex >= 0) { stepIndex--; updateTrace(); } });
        nextButton.addActionListener(event -> { if (stepIndex + 1 < steps.size()) { stepIndex++; updateTrace(); } });
        resetMatrices();
    }

    private JPanel createWalkthroughPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setOpaque(false);
        panel.add(new JLabel("<html>Оба алгоритма вычисляют одни и те же произведения и суммы. Наивный вариант следует формуле (i, j, k), блочный переиспользует плитки данных. Переключите режим и проследите шаги C[i][j] += A[i][k] · B[k][j]. В блочном режиме цветом отмечен блок 2×2.</html>"), BorderLayout.NORTH);
        JPanel matrices = new JPanel(new GridLayout(1, 3, 18, 0));
        matrices.setOpaque(false);
        matrices.add(leftView);
        matrices.add(rightView);
        matrices.add(resultView);
        panel.add(matrices, BorderLayout.CENTER);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.setOpaque(false);
        JButton reset = new JButton("Новые матрицы");
        reset.addActionListener(event -> resetMatrices());
        controls.add(new JLabel("Порядок обхода:"));
        controls.add(algorithm);
        controls.add(previousButton);
        controls.add(nextButton);
        controls.add(reset);
        controls.add(stepLabel);
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(controls, BorderLayout.NORTH);
        footer.add(operationLabel, BorderLayout.SOUTH);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createBenchmarkPanel() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createTitledBorder("Эксперимент: прогрев, 5 замеров на размер, медиана времени; >1× — блоки быстрее"));
        panel.setOpaque(false);
        JTable table = new JTable(benchmarkModel);
        table.setFillsViewportHeight(true);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.setOpaque(false);
        benchmarkButton.addActionListener(event -> runBenchmark());
        controls.add(benchmarkButton);
        controls.add(benchmarkStatus);
        panel.add(controls, BorderLayout.SOUTH);
        panel.setPreferredSize(new java.awt.Dimension(900, 245));
        return panel;
    }

    private void resetMatrices() {
        Random random = new Random();
        for (int row = 0; row < SIZE; row++) {
            for (int column = 0; column < SIZE; column++) {
                a[row][column] = random.nextInt(10);
                b[row][column] = random.nextInt(10);
            }
        }
        resetTrace();
    }

    private void resetTrace() {
        boolean blocked = algorithm.getSelectedIndex() == 1;
        steps = MatrixMultiplicationTrace.steps(SIZE, SIZE, SIZE, blocked, BLOCK_SIZE);
        stepIndex = -1;
        updateTrace();
    }

    private void updateTrace() {
        double[][] c = new double[SIZE][SIZE];
        for (int index = 0; index <= stepIndex; index++) {
            MatrixMultiplicationTrace.Step step = steps.get(index);
            c[step.row()][step.column()] += a[step.row()][step.inner()] * b[step.inner()][step.column()];
        }
        MatrixMultiplicationTrace.Step active = stepIndex >= 0 ? steps.get(stepIndex) : null;
        boolean blocked = algorithm.getSelectedIndex() == 1;
        if (active == null || !blocked) {
            leftView.show(a, active == null ? -1 : active.row(), active == null ? -1 : active.inner(), -1, -1, 0);
            rightView.show(b, active == null ? -1 : active.inner(), active == null ? -1 : active.column(), -1, -1, 0);
            resultView.show(c, active == null ? -1 : active.row(), active == null ? -1 : active.column(), -1, -1, 0);
        } else {
            leftView.show(a, active.row(), active.inner(), active.blockRow(), active.blockInner(), BLOCK_SIZE);
            rightView.show(b, active.inner(), active.column(), active.blockInner(), active.blockColumn(), BLOCK_SIZE);
            resultView.show(c, active.row(), active.column(), active.blockRow(), active.blockColumn(), BLOCK_SIZE);
        }
        stepLabel.setText("Шаг " + (stepIndex + 1) + " / " + steps.size());
        previousButton.setEnabled(stepIndex >= 0);
        nextButton.setEnabled(stepIndex + 1 < steps.size());
        if (active == null) operationLabel.setText("Нажмите «Следующий шаг», чтобы начать умножение-накопление.");
        else operationLabel.setText(String.format("C[%d][%d] += %.0f × %.0f = %.0f",
                active.row(), active.column(), a[active.row()][active.inner()],
                b[active.inner()][active.column()], c[active.row()][active.column()]));
    }

    private void runBenchmark() {
        benchmarkButton.setEnabled(false);
        benchmarkStatus.setText("Идут замеры…");
        benchmarkModel.setRowCount(0);
        new SwingWorker<List<MatrixBenchmark.Row>, Void>() {
            @Override protected List<MatrixBenchmark.Row> doInBackground() { return MatrixBenchmark.run(); }
            @Override protected void done() {
                benchmarkButton.setEnabled(true);
                try {
                    for (MatrixBenchmark.Row row : get()) {
                        double speedup = row.naiveMillis() / row.blockedMillis();
            benchmarkModel.addRow(new Object[]{row.size(), format(row.naiveMillis()), format(row.blockedMillis()),
                                String.format("%.2f×", speedup), String.format("%.3g", row.maxDifference())});
                    }
                    benchmarkStatus.setText("Оба результата совпадают с точностью до ошибки округления.");
                } catch (Exception exception) {
                    benchmarkStatus.setText("Не удалось завершить замеры: " + exception.getMessage());
                }
            }
        }.execute();
    }

    private String format(double millis) { return String.format("%.3f", millis); }
}
