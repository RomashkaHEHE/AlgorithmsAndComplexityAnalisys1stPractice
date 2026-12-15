package pavlov24.training;

/**
 * Базовые вычисления полносвязного слоя без хранения его параметров.
 * Во всех матрицах весов первая размерность соответствует входам,
 * вторая — нейронам слоя: {@code weights[input][neuron]}.
 */
public final class DenseLayerMath {
    /** Запрещает создавать экземпляры класса со статическими вычислениями. */
    private DenseLayerMath() { }

    /**
     * Вычисляет аффинное преобразование {@code z = input * weights + bias}.
     *
     * @param input значения нейронов предыдущего слоя
     * @param weights матрица связей размера {@code input.length × bias.length}
     * @param bias смещение каждого нейрона текущего слоя
     * @return предактивации (логиты) текущего слоя
     */
    public static double[] affine(double[] input, double[][] weights, double[] bias) {
        double[] output = new double[bias.length];
        for (int j = 0; j < output.length; j++) {
            output[j] = bias[j];
            for (int i = 0; i < input.length; i++) {
                output[j] += input[i] * weights[i][j];
            }
        }
        return output;
    }

    /**
     * Добавляет внешнее произведение входа и delta в накопитель градиента весов.
     * Операция соответствует формуле {@code dW[i][j] += input[i] * delta[j]}.
     *
     * @param gradient матрица-накопитель размера {@code input.length × delta.length}; изменяется на месте
     * @param input входные значения связи
     * @param delta производные loss по предактивациям нейронов-получателей
     */
    public static void accumulateWeightGradient(double[][] gradient, double[] input, double[] delta) {
        for (int i = 0; i < input.length; i++) {
            for (int j = 0; j < delta.length; j++) {
                gradient[i][j] += input[i] * delta[j];
            }
        }
    }

    /**
     * Передаёт производную loss на предыдущий слой через матрицу весов.
     * Вычисляет {@code propagated[i] = sum_j(delta[j] * weights[i][j])};
     * производную функции активации вызывающий код применяет отдельно.
     *
     * @param delta производные на текущем (выходном для этой матрицы) слое
     * @param weights матрица размера {@code предыдущийСлой × текущийСлой}
     * @return производные, переданные к каждому входу матрицы
     */
    public static double[] propagateDelta(double[] delta, double[][] weights) {
        double[] propagated = new double[weights.length];
        for (int i = 0; i < weights.length; i++) {
            for (int j = 0; j < delta.length; j++) {
                propagated[i] += delta[j] * weights[i][j];
            }
        }
        return propagated;
    }
}
