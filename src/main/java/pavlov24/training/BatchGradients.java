package pavlov24.training;

/**
 * Накопители градиентов и loss для одного mini-batch.
 * Отдельно хранит градиенты каждого набора параметров, чтобы backprop мог
 * добавлять вклад очередного примера, а сеть применила update после всего batch.
 */
public final class BatchGradients {
    /** Градиенты каждого веса между входными признаками и скрытыми нейронами. */
    private final double[][] inputWeightGradients;
    /** Градиенты смещений скрытых нейронов. */
    private final double[] hiddenBiasGradients;
    /** Градиенты каждого веса между скрытыми нейронами и выходными классами. */
    private final double[][] outputWeightGradients;
    /** Градиенты смещений выходных классов. */
    private final double[] outputBiasGradients;
    /** Сумма cross-entropy по примерам batch до изменения параметров. */
    private double totalLoss;

    /**
     * Создаёт нулевые накопители нужных размерностей.
     *
     * @param inputSize число входных признаков
     * @param hiddenSize число скрытых нейронов
     * @param outputSize число выходных классов
     */
    public BatchGradients(int inputSize, int hiddenSize, int outputSize) {
        inputWeightGradients = new double[inputSize][hiddenSize];
        hiddenBiasGradients = new double[hiddenSize];
        outputWeightGradients = new double[hiddenSize][outputSize];
        outputBiasGradients = new double[outputSize];
    }

    /** Добавляет loss одного примера к сумме batch. */
    public void addLoss(double sampleLoss) {
        // TODO: добавьте loss этого примера к сумме batch.
    }

    /** Добавляет градиенты выходных весов и bias текущего примера. */
    public void accumulateOutputLayer(double[] hidden, double[] outputDelta) {
        // TODO: сложите outputDelta в градиенты bias выходного слоя.
        // Затем вызовите DenseLayerMath.accumulateWeightGradient для outputWeightGradients.
    }

    /** Добавляет градиенты скрытых весов и bias текущего примера. */
    public void accumulateHiddenLayer(double[] input, double[] hiddenDelta) {
        // TODO: сложите hiddenDelta в градиенты bias скрытого слоя.
        // Затем вызовите DenseLayerMath.accumulateWeightGradient для inputWeightGradients.
    }

    /** @param batchSize число примеров; @return средний loss mini-batch */
    public double meanLoss(int batchSize) {
        // TODO: верните сумму loss, делённую на размер batch.
        return Double.NaN;
    }

    /** @return градиенты входной матрицы весов, накопленные по всему batch */
    public double[][] inputWeightGradients() { return inputWeightGradients; }
    /** @return градиенты bias скрытого слоя */
    public double[] hiddenBiasGradients() { return hiddenBiasGradients; }
    /** @return градиенты выходной матрицы весов */
    public double[][] outputWeightGradients() { return outputWeightGradients; }
    /** @return градиенты bias выходного слоя */
    public double[] outputBiasGradients() { return outputBiasGradients; }
}
