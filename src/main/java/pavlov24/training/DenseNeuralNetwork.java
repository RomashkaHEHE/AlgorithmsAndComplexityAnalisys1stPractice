package pavlov24.training;

import pavlov24.data.ArrowSample;

import java.util.List;
import java.util.Random;

/**
 * Полносвязная сеть с одним sigmoid-скрытым слоем и softmax-выходом.
 * Класс владеет весами, выполняет предсказание и организует batch-backpropagation;
 * отдельные математические операции делегируются вспомогательным классам пакета.
 * Размер входа, скрытого слоя и выхода задаётся конструктором.
 */
public final class DenseNeuralNetwork {
    /** Число входных признаков; для изображения 16×16 равно 256. */
    private final int inputSize;
    /** Число нейронов единственного скрытого слоя. */
    private final int hiddenSize;
    /** Число выходных классов. */
    private final int outputSize;
    /** Веса входного слоя формы {@code [inputSize][hiddenSize]}. */
    private final double[][] inputWeights;
    /** Смещения скрытых нейронов формы {@code [hiddenSize]}. */
    private final double[] hiddenBias;
    /** Веса выходного слоя формы {@code [hiddenSize][outputSize]}. */
    private final double[][] outputWeights;
    /** Смещения выходных логитов формы {@code [outputSize]}. */
    private final double[] outputBias;

    /**
     * Создаёт сеть заданных размеров и инициализирует веса воспроизводимо по seed.
     * Bias при создании равны нулю.
     *
     * @param inputSize число признаков на входе
     * @param hiddenSize число нейронов скрытого слоя
     * @param outputSize число классов; требуется не менее двух
     * @param seed начальное состояние генератора весов
     * @throws IllegalArgumentException если размерности сети некорректны
     */
    public DenseNeuralNetwork(int inputSize, int hiddenSize, int outputSize, long seed) {
        if (inputSize < 1 || hiddenSize < 1 || outputSize < 2) {
            throw new IllegalArgumentException("Некорректные размеры сети");
        }
        this.inputSize = inputSize;
        this.hiddenSize = hiddenSize;
        this.outputSize = outputSize;
        inputWeights = new double[inputSize][hiddenSize];
        hiddenBias = new double[hiddenSize];
        outputWeights = new double[hiddenSize][outputSize];
        outputBias = new double[outputSize];
        initializeWeights(seed);
    }

    /**
     * Заполняет обе матрицы весов нормальными случайными значениями; seed фиксирует результат.
     *
     * @param seed начальное состояние генератора случайных чисел
     */
    private void initializeWeights(long seed) {
        Random random = new Random(seed);
        WeightInitializer.fillGaussian(inputWeights, inputSize, hiddenSize, random);
        WeightInitializer.fillGaussian(outputWeights, hiddenSize, outputSize, random);
    }

    /**
     * Выполняет один шаг обучения на mini-batch: прямой проход, loss, обратный проход,
     * накопление средних градиентов и одно обновление всех параметров методом SGD.
     * Градиенты вычисляются на старых весах, и веса меняются только после всего batch.
     *
     * @param batch непустой список размеченных обучающих примеров
     * @param learningRate положительный конечный размер шага SGD
     * @return средняя cross-entropy batch, вычисленная до обновления весов
     * @throws IllegalArgumentException если batch пуст, learning rate некорректен
     *                                  или размер входного примера не совпадает с сетью
     */
    public synchronized double trainBatch(List<ArrowSample> batch, double learningRate) {
        if (batch.isEmpty()) throw new IllegalArgumentException("Мини-пакет пуст");
        if (!(learningRate > 0.0) || !Double.isFinite(learningRate)) {
            throw new IllegalArgumentException("learningRate должен быть положительным конечным числом");
        }

        // TODO: реализуйте шаги алгоритма из TRAINING_ALGORITHMS.md:
        // создать нулевые градиенты; пройти примеры; вычислить forward и loss;
        // получить delta выходов; накопить градиенты выходного слоя;
        // распространить delta в скрытый слой и накопить его градиенты;
        // один раз применить applyUpdate после всего batch.
        return Double.NaN;
    }

    /**
     * Выполняет только прямой проход для одного входного вектора; параметры не изменяются.
     *
     * @param input значения признаков длины {@code inputSize}
     * @return массив вероятностей по классам длины {@code outputSize}
     * @throws IllegalArgumentException если длина входа не совпадает с размером сети
     */
    public synchronized double[] predict(double[] input) {
        if (input.length != inputSize) throw new IllegalArgumentException("Размер входа не совпадает с сетью");
        double[] hidden = activateHidden(input);
        return outputProbabilities(hidden);
    }

    /**
     * Возвращает общее число скалярных весов и bias во всех слоях.
     *
     * @return {@code inputSize*hiddenSize + hiddenSize + hiddenSize*outputSize + outputSize}
     */
    public int parameterCount() {
        return inputSize * hiddenSize + hiddenSize + hiddenSize * outputSize + outputSize;
    }

    /**
     * Создаёт независимую копию матриц весов для отображения или анализа.
     * Изменение возвращённого снимка не меняет параметры сети.
     *
     * @return неизменяемая снаружи копия весов двух слоёв
     */
    public synchronized NetworkWeights weightsSnapshot() {
        return new NetworkWeights(inputWeights, outputWeights);
    }

    /**
     * Вычисляет логиты выходного слоя и преобразует их в вероятности softmax.
     *
     * @param hidden активации скрытого слоя
     * @return распределение вероятностей по выходным классам
     */
    private double[] outputProbabilities(double[] hidden) {
        double[] logits = DenseLayerMath.affine(hidden, outputWeights, outputBias);
        return Softmax.probabilities(logits);
    }

    /**
     * Применяет SGD к обеим матрицам весов и обоим векторам bias.
     * Все градиенты уже усреднены по mini-batch.
     *
     * @param gradientInputWeights градиенты матрицы входного слоя
     * @param gradientHiddenBias градиенты смещений скрытого слоя
     * @param gradientOutputWeights градиенты матрицы выходного слоя
     * @param gradientOutputBias градиенты смещений выходного слоя
     * @param learningRate размер шага оптимизации
     */
    private void applyUpdate(double[][] gradientInputWeights, double[] gradientHiddenBias,
                             double[][] gradientOutputWeights, double[] gradientOutputBias,
                             double learningRate) {
        SgdOptimizer.update(inputWeights, gradientInputWeights, learningRate);
        SgdOptimizer.update(hiddenBias, gradientHiddenBias, learningRate);
        SgdOptimizer.update(outputWeights, gradientOutputWeights, learningRate);
        SgdOptimizer.update(outputBias, gradientOutputBias, learningRate);
    }

    /**
     * Вычисляет предактивации скрытого слоя и применяет sigmoid к каждому нейрону.
     *
     * @param input признаки текущего примера
     * @return вектор активаций скрытых нейронов
     */
    private double[] activateHidden(double[] input) {
        double[] preActivations = DenseLayerMath.affine(input, inputWeights, hiddenBias);
        for (int h = 0; h < preActivations.length; h++) {
            preActivations[h] = ActivationFunctions.sigmoid(preActivations[h]);
        }
        return preActivations;
    }
}
