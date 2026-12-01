package pavlov24.imagelab.transform;

import java.util.ArrayList;
import java.util.List;

/** Формирует порядок умножений и сложений для пошаговой визуализации матричного произведения. */
public final class MatrixMultiplicationTrace {
    private MatrixMultiplicationTrace() {}

    public static List<Step> steps(int rows, int inner, int columns, boolean blocked, int blockSize) {
        List<Step> steps = new ArrayList<>(rows * inner * columns);
        if (!blocked) {
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < columns; j++) {
                    for (int k = 0; k < inner; k++) steps.add(new Step(i, k, j, -1, -1, -1));
                }
            }
            return steps;
        }
        for (int ii = 0; ii < rows; ii += blockSize) {
            for (int kk = 0; kk < inner; kk += blockSize) {
                for (int jj = 0; jj < columns; jj += blockSize) {
                    for (int i = ii; i < Math.min(ii + blockSize, rows); i++) {
                        for (int k = kk; k < Math.min(kk + blockSize, inner); k++) {
                            for (int j = jj; j < Math.min(jj + blockSize, columns); j++) {
                                steps.add(new Step(i, k, j, ii, kk, jj));
                            }
                        }
                    }
                }
            }
        }
        return steps;
    }

    /** Один шаг: C[row][column] += A[row][inner] * B[inner][column]. */
    public record Step(int row, int inner, int column, int blockRow, int blockInner, int blockColumn) {}
}
