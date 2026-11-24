package pavlov24.training;

import pavlov24.data.ArrowDirection;
import pavlov24.data.ArrowSample;
import pavlov24.data.ArrowDataset;

/**
 * Фасад распознавателя, который соединяет нейросеть, обучение по эпохам и оценку.
 * Swing-интерфейс использует этот класс, не обращаясь напрямую к внутренним вычислениям сети.
 */
public final class ArrowRecognizer {
    /** Модель, хранящая веса и выполняющая прямой проход и обновление batch. */
    private final DenseNeuralNetwork network;
    /** Компонент, который перемешивает обучающие примеры и организует эпохи. */
    private final EpochTrainer trainer;
    /** Компонент оценки, не меняющий параметры сети. */
    private final ClassifierEvaluator evaluator;

    /**
     * Создаёт сеть распознавания 256 входов → 32 скрытых нейрона → 4 направления.
     * Тот же seed обеспечивает воспроизводимые начальные веса и перемешивание.
     *
     * @param seed seed инициализации весов; для перемешивания используется {@code seed + 1}
     */
    public ArrowRecognizer(long seed) {
        network = new DenseNeuralNetwork(ArrowSample.PIXEL_COUNT, 32,
                ArrowDirection.values().length, seed);
        trainer = new EpochTrainer(network, seed + 1);
        evaluator = new ClassifierEvaluator(network);
    }

    /**
     * Обучает модель одну эпоху на переданном обучающем наборе.
     *
     * @param dataset набор примеров для обучения
     * @param batchSize число примеров в mini-batch
     * @param learningRate шаг SGD для всех параметров
     * @return средний loss по эпохе
     */
    public double trainEpoch(ArrowDataset dataset, int batchSize, double learningRate) {
        return trainer.trainEpoch(dataset, batchSize, learningRate);
    }

    /**
     * Получает распределение вероятностей классов для одного рисунка без обучения.
     *
     * @param pixels вектор пикселей длиной 256
     * @return вероятности в порядке, заданном {@link ArrowDirection}
     */
    public double[] probabilities(double[] pixels) {
        return network.predict(pixels);
    }

    /**
     * Возвращает класс с наибольшей предсказанной вероятностью.
     * При равных значениях выбирается класс с меньшим индексом.
     *
     * @param pixels вектор пикселей длиной 256
     * @return предсказанное направление стрелки
     */
    public ArrowDirection classify(double[] pixels) {
        return ArrowDirection.fromIndex(ClassifierEvaluator.argmax(probabilities(pixels)));
    }

    /**
     * Вычисляет метрики модели на наборе, не обновляя её параметры.
     *
     * @param dataset размеченный набор оценки
     * @return accuracy, cross-entropy и confusion matrix
     */
    public ArrowMetrics evaluate(ArrowDataset dataset) {
        return evaluator.evaluate(dataset);
    }

    /** @return число обучаемых весов и смещений модели */
    public int parameterCount() { return network.parameterCount(); }

    /** @return независимый снимок матриц весов для UI */
    public NetworkWeights weightsSnapshot() { return network.weightsSnapshot(); }
}
