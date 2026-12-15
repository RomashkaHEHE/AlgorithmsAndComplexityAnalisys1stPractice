package pavlov24.training;

/**
 * Обратный проход для одного примера многоклассовой сети.
 * Получает значения, уже вычисленные прямым проходом, и добавляет их градиенты
 * в {@link BatchGradients}; сам класс не владеет параметрами и не меняет веса.
 */
public final class Backpropagation {
    /** Запрещает создавать экземпляры класса со статическими вычислениями backprop. */
    private Backpropagation() { }

    /**
     * Вычисляет выходную delta, передаёт её в скрытый слой и накапливает градиенты.
     * Все output delta нормируются на размер batch; поэтому накопленные градиенты
     * уже являются средними и дополнительно на batch size не делятся.
     *
     * @param input признаки текущего примера
     * @param hidden активации скрытого слоя этого примера
     * @param probabilities выходные вероятности softmax
     * @param correctClass индекс правильного класса
     * @param outputWeights текущие веса скрытого слоя к выходу; до update они не меняются
     * @param batchSize число примеров, на которое нормируется градиент
     * @param gradients накопитель градиентов всего mini-batch
     */
    public static void accumulateExample(double[] input, double[] hidden, double[] probabilities,
                                         int correctClass, double[][] outputWeights, int batchSize,
                                         BatchGradients gradients) {
        double[] outputDelta = CategoricalCrossEntropy.logitsGradient(probabilities, correctClass, batchSize);
        gradients.accumulateOutputLayer(hidden, outputDelta);
        double[] propagated = DenseLayerMath.propagateDelta(outputDelta, outputWeights);
        gradients.accumulateHiddenLayer(input, hiddenDelta(propagated, hidden));
    }

    /**
     * Применяет производную sigmoid к ошибке, переданной из следующего слоя.
     *
     * @param propagatedDelta результат передачи ошибки через веса следующего слоя
     * @param hidden активации скрытого слоя; используются для производной sigmoid
     * @return delta каждого скрытого нейрона
     */
    public static double[] hiddenDelta(double[] propagatedDelta, double[] hidden) {
        double[] delta = new double[hidden.length];
        for (int i = 0; i < hidden.length; i++) {
            delta[i] = propagatedDelta[i] * ActivationFunctions.sigmoidDerivativeFromOutput(hidden[i]);
        }
        return delta;
    }
}
