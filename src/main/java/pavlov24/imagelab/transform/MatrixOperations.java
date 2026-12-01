package pavlov24.imagelab.transform;

import java.util.concurrent.CancellationException;

/** Матричные алгоритмы, используемые на вкладке умножения матриц. */
public final class MatrixOperations {
    private static final int DEFAULT_BLOCK_SIZE = 32;

    private MatrixOperations() {}

    /**
     * Прямое вычисление скалярного произведения строки на столбец:
     * C[i][j] = сумма по k значений A[i][k]·B[k][j]. Для N×N — O(N³).
     */
    public static double[][] multiply(double[][] left, double[][] right) {
        return multiply(left, right, false, DEFAULT_BLOCK_SIZE);
    }

    /**
     * Вычисляет то же произведение блоками, чтобы повторно использовать соседние значения
     * и улучшить локальность памяти.
     */
    public static double[][] multiplyBlocked(double[][] left, double[][] right, int blockSize) {
        if (blockSize <= 0) throw new IllegalArgumentException("Block size must be positive");
        return multiply(left, right, true, blockSize);
    }

    private static double[][] multiply(double[][] left, double[][] right, boolean blocked, int blockSize) {
        if (left.length == 0 || right.length == 0 || left[0].length != right.length) {
            throw new IllegalArgumentException("Incompatible matrix dimensions");
        }
        int rows = left.length;
        int inner = right.length;
        int columns = right[0].length;
        double[][] result = new double[rows][columns];

        // Порядок i-j-k напрямую следует формуле, но столбец B читается с большим шагом по памяти.
        if (!blocked) {
            for (int i = 0; i < rows; i++) {
                checkCancelled();
                for (int j = 0; j < columns; j++) {
                    for (int k = 0; k < inner; k++) result[i][j] += left[i][k] * right[k][j];
                }
            }
            return result;
        }

        // Внешние циклы выбирают блоки результата и соответствующие блоки входных матриц.
        for (int ii = 0; ii < rows; ii += blockSize) {
            checkCancelled();
            for (int kk = 0; kk < inner; kk += blockSize) {
                for (int jj = 0; jj < columns; jj += blockSize) {
                    for (int i = ii; i < Math.min(ii + blockSize, rows); i++) {
                        for (int k = kk; k < Math.min(kk + blockSize, inner); k++) {
                            for (int j = jj; j < Math.min(jj + blockSize, columns); j++) {
                                result[i][j] += left[i][k] * right[k][j];
                            }
                        }
                    }
                }
            }
        }
        return result;
    }

    /** Прерывает расчёт, если пользователь уже запросил новый вариант изображения. */
    private static void checkCancelled() {
        if (Thread.currentThread().isInterrupted()) {
            throw new CancellationException("Matrix multiplication cancelled");
        }
    }
}
