package pavlov24.training;

import pavlov24.data.ArrowDataset;
import pavlov24.data.ArrowSample;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Управляет внешним циклом обучения: перемешивает примеры и передаёт сети mini-batch-и.
 * Вычисления forward и backprop выполняются {@link DenseNeuralNetwork#trainBatch(java.util.List, double)}.
 */
public final class EpochTrainer {
    /** Обучаемая сеть, которой этот компонент передаёт очередные mini-batch-и. */
    private final DenseNeuralNetwork network;
    /** Отдельный генератор для воспроизводимого перемешивания порядка примеров. */
    private final Random shuffleRandom;

    /**
     * Создаёт тренер для одной сети и фиксирует последовательность перемешиваний.
     *
     * @param network сеть, параметры которой будут обновляться
     * @param seed seed генератора порядка примеров
     */
    public EpochTrainer(DenseNeuralNetwork network, long seed) {
        this.network = network;
        this.shuffleRandom = new Random(seed);
    }

    /**
     * Выполняет одну эпоху: копирует и перемешивает данные, обучает сеть на batch-ах,
     * затем возвращает средний loss по всем примерам.
     *
     * @param dataset полный обучающий набор
     * @param batchSize максимальное число примеров в batch; последний batch может быть меньше
     * @param learningRate шаг SGD, передаваемый каждому вызову {@code trainBatch}
     * @return средняя cross-entropy по эпохе
     * @throws IllegalArgumentException если {@code batchSize < 1}
     */
    public synchronized double trainEpoch(ArrowDataset dataset, int batchSize, double learningRate) {
        if (batchSize < 1) throw new IllegalArgumentException("batchSize должен быть >= 1");
        // TODO: сделайте копию dataset.samples(), перемешайте её shuffleRandom;
        // обходите копию mini-batch-ами и вызовите network.trainBatch для каждого;
        // усредните потери с весом batch.size(), чтобы корректно обработать последний batch.
        return Double.NaN;
    }
}
