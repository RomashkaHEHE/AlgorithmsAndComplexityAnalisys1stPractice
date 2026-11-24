package pavlov24.training;

import pavlov24.data.ArrowDataset;
import pavlov24.data.ArrowDirection;
import pavlov24.data.ArrowSample;

/**
 * Оценивает классификатор на размеченном наборе без градиентных обновлений.
 * Матрица ошибок хранит число примеров по строке правильного класса и столбцу прогноза.
 */
public final class ClassifierEvaluator {
    /** Сеть, чьи предсказания измеряются. */
    private final DenseNeuralNetwork network;

    /**
     * Создаёт оценщик для заданной сети.
     *
     * @param network модель, используемая только для предсказаний
     */
    public ClassifierEvaluator(DenseNeuralNetwork network) {
        this.network = network;
    }

    /**
     * Считает accuracy, средний categorical cross-entropy и матрицу ошибок.
     *
     * @param dataset размеченный набор проверки или тестирования
     * @return объект метрик; матрица ошибок имеет размер числоКлассов × числоКлассов
     */
    public ArrowMetrics evaluate(ArrowDataset dataset) {
        int classCount = ArrowDirection.values().length;
        int[][] confusion = new int[classCount][classCount];
        int correct = 0;
        double loss = 0.0;
        for (ArrowSample sample : dataset.samples()) {
            double[] probabilities = network.predict(sample.pixels());
            int expected = sample.direction().index();
            int predicted = argmax(probabilities);
            confusion[expected][predicted]++;
            if (predicted == expected) correct++;
            loss += CategoricalCrossEntropy.loss(probabilities, expected);
        }
        return new ArrowMetrics((double) correct / dataset.size(), loss / dataset.size(), confusion);
    }

    /**
     * Возвращает индекс наибольшего значения массива.
     * Если несколько значений одинаковы, возвращается индекс первого из них.
     *
     * @param values оценки или вероятности классов
     * @return индекс максимального значения; предполагается, что массив не пуст
     */
    public static int argmax(double[] values) {
        int best = 0;
        for (int i = 1; i < values.length; i++) if (values[i] > values[best]) best = i;
        return best;
    }
}
