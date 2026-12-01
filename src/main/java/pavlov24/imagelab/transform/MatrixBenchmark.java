package pavlov24.imagelab.transform;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/** Сравнивает прогретые повторные запуски и возвращает медианное время и погрешность результата. */
public final class MatrixBenchmark {
    private static final int[] SIZES = {16, 32, 64, 96, 128, 192, 256, 384, 512, 768};
    private static final int WARMUP_ROUNDS = 2;
    private static final int MEASURED_ROUNDS = 5;
    private static final int BLOCK_SIZE = 32;

    private MatrixBenchmark() {}

    public static List<Row> run() {
        List<Row> rows = new ArrayList<>();
        Random random = new Random(20261130L);
        for (int size : SIZES) {
            checkCancelled();
            double[][] left = randomMatrix(size, random);
            double[][] right = randomMatrix(size, random);

            // Прогрев JIT: первые вызовы могут включать компиляцию горячих циклов.
            for (int i = 0; i < WARMUP_ROUNDS; i++) {
                MatrixOperations.multiply(left, right);
                MatrixOperations.multiplyBlocked(left, right, BLOCK_SIZE);
            }

            double[] naiveTimes = new double[MEASURED_ROUNDS];
            double[] blockedTimes = new double[MEASURED_ROUNDS];
            double[][] naiveResult = null;
            double[][] blockedResult = null;
            for (int round = 0; round < MEASURED_ROUNDS; round++) {
                checkCancelled();
                // Чередуем порядок, чтобы один вариант систематически не получал преимущество.
                if (round % 2 == 0) {
                    long start = System.nanoTime();
                    naiveResult = MatrixOperations.multiply(left, right);
                    naiveTimes[round] = elapsedMillis(start);
                    start = System.nanoTime();
                    blockedResult = MatrixOperations.multiplyBlocked(left, right, BLOCK_SIZE);
                    blockedTimes[round] = elapsedMillis(start);
                } else {
                    long start = System.nanoTime();
                    blockedResult = MatrixOperations.multiplyBlocked(left, right, BLOCK_SIZE);
                    blockedTimes[round] = elapsedMillis(start);
                    start = System.nanoTime();
                    naiveResult = MatrixOperations.multiply(left, right);
                    naiveTimes[round] = elapsedMillis(start);
                }
            }
            rows.add(new Row(size, median(naiveTimes), median(blockedTimes), maxDifference(naiveResult, blockedResult)));
        }
        return rows;
    }

    private static double[][] randomMatrix(int size, Random random) {
        double[][] matrix = new double[size][size];
        for (int row = 0; row < size; row++) {
            for (int column = 0; column < size; column++) matrix[row][column] = random.nextDouble();
        }
        return matrix;
    }

    private static double elapsedMillis(long startNanos) {
        return (System.nanoTime() - startNanos) / 1_000_000.0;
    }

    private static double median(double[] values) {
        double[] sorted = values.clone();
        Arrays.sort(sorted);
        return sorted[sorted.length / 2];
    }

    private static double maxDifference(double[][] left, double[][] right) {
        double maximum = 0;
        for (int row = 0; row < left.length; row++) {
            for (int column = 0; column < left[row].length; column++) {
                maximum = Math.max(maximum, Math.abs(left[row][column] - right[row][column]));
            }
        }
        return maximum;
    }

    private static void checkCancelled() {
        if (Thread.currentThread().isInterrupted()) throw new java.util.concurrent.CancellationException();
    }

    public record Row(int size, double naiveMillis, double blockedMillis, double maxDifference) {}
}
