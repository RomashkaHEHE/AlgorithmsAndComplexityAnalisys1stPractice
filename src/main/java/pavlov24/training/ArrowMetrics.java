package pavlov24.training;

/**
 * Неизменяемый результат оценки классификатора на одном наборе данных.
 * Accuracy и cross-entropy усреднены по примерам, а confusion matrix содержит счётчики классов.
 */
public final class ArrowMetrics {
    /** Доля примеров, для которых предсказанный класс совпал с правильным; диапазон [0, 1]. */
    private final double accuracy;
    /** Средний categorical cross-entropy на оцениваемом наборе; меньше — лучше. */
    private final double crossEntropy;
    /** Матрица ошибок: строки — правильные классы, столбцы — предсказанные. */
    private final int[][] confusionMatrix;

    /**
     * Создаёт снимок метрик и копирует матрицу ошибок, чтобы её нельзя было изменить снаружи.
     *
     * @param accuracy доля правильных предсказаний
     * @param crossEntropy средний loss
     * @param confusionMatrix счётчики ошибок по парам правильный/предсказанный класс
     */
    public ArrowMetrics(double accuracy, double crossEntropy, int[][] confusionMatrix) {
        this.accuracy = accuracy;
        this.crossEntropy = crossEntropy;
        this.confusionMatrix = copy(confusionMatrix);
    }

    /** @return доля правильных предсказаний */
    public double accuracy() { return accuracy; }
    /** @return средний categorical cross-entropy */
    public double crossEntropy() { return crossEntropy; }
    /** @return независимая копия матрицы ошибок */
    public int[][] confusionMatrix() { return copy(confusionMatrix); }

    /**
     * Копирует двумерный массив построчно, не разделяя строки с исходным массивом.
     *
     * @param source массив, который нужно скопировать
     * @return независимая копия всех строк массива
     */
    private static int[][] copy(int[][] source) {
        int[][] result = new int[source.length][];
        for (int i = 0; i < source.length; i++) result[i] = source[i].clone();
        return result;
    }
}
