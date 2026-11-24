package pavlov24.training;

/**
 * Неизменяемый снаружи снимок матриц весов полносвязной сети.
 * Смещения в этом снимке не хранятся; класс предназначен для карт весов и сравнения эпох.
 */
public final class NetworkWeights {
    /** Связи входных признаков со скрытыми нейронами, индексируются как [признак][нейрон]. */
    private final double[][] inputWeights;
    /** Связи скрытых нейронов с выходными классами, индексируются как [нейрон][класс]. */
    private final double[][] outputWeights;

    /**
     * Создаёт снимок с копированием обеих входных матриц.
     *
     * @param inputWeights матрица весов входного слоя
     * @param outputWeights матрица весов выходного слоя
     */
    public NetworkWeights(double[][] inputWeights, double[][] outputWeights) {
        this.inputWeights = copy(inputWeights);
        this.outputWeights = copy(outputWeights);
    }

    /** @return число входных признаков, то есть число строк {@code inputWeights} */
    public int inputSize() { return inputWeights.length; }
    /** @return число скрытых нейронов */
    public int hiddenSize() { return outputWeights.length; }
    /** @return число выходных классов */
    public int outputSize() { return outputWeights.length == 0 ? 0 : outputWeights[0].length; }
    /**
     * Возвращает вес связи от входного признака к скрытому нейрону.
     *
     * @param pixelIndex индекс признака (для изображения это индекс пикселя)
     * @param hiddenNeuron индекс скрытого нейрона
     * @return значение соответствующего веса
     */
    public double inputWeight(int pixelIndex, int hiddenNeuron) { return inputWeights[pixelIndex][hiddenNeuron]; }
    /**
     * Возвращает вес связи от скрытого нейрона к выходному классу.
     *
     * @param hiddenNeuron индекс скрытого нейрона
     * @param outputClass индекс выходного класса
     * @return значение соответствующего веса
     */
    public double outputWeight(int hiddenNeuron, int outputClass) { return outputWeights[hiddenNeuron][outputClass]; }

    /**
     * Создаёт независимую построчную копию матрицы.
     *
     * @param source исходная матрица весов
     * @return матрица с копией каждой строки
     */
    private static double[][] copy(double[][] source) {
        double[][] result = new double[source.length][];
        for (int i = 0; i < source.length; i++) result[i] = source[i].clone();
        return result;
    }
}
