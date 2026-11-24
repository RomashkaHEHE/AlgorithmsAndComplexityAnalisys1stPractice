package pavlov24.training;

/**
 * Численная модель одного шага backprop для фиксированной сети 2→2→1.
 * Класс отвечает только за входные данные, параметры сети и вычисления;
 * этапы показа, подписи и форматирование формул находятся в пакете {@code ui}.
 */
public final class BackpropExample {
    /** Два значения входа фиксированного обучающего примера. */
    private static final double[] INPUT = {1.0, 0.5};
    /** Бинарная правильная метка примера. */
    private static final double TARGET = 1.0;
    /** Learning rate одного демонстрационного шага. */
    private static final double LEARNING_RATE = 0.5;
    /** Исходные веса слоя вход → скрытый слой. */
    private static final double[][] INITIAL_INPUT_WEIGHTS = {{0.15, 0.10}, {-0.20, 0.25}};
    /** Исходные bias скрытых нейронов. */
    private static final double[] INITIAL_HIDDEN_BIAS = {0.05, -0.10};
    /** Исходные веса скрытый слой → выход. */
    private static final double[][] INITIAL_OUTPUT_WEIGHTS = {{0.30}, {-0.15}};
    /** Исходный bias единственного выходного нейрона. */
    private static final double INITIAL_OUTPUT_BIAS = 0.05;

    /** Текущие обучаемые веса первого слоя. */
    private final double[][] inputWeights = new double[2][2];
    /** Текущие смещения скрытого слоя. */
    private final double[] hiddenBias = new double[2];
    /** Текущие обучаемые веса выходного слоя. */
    private final double[][] outputWeights = new double[2][1];
    /** Текущее смещение выходного нейрона. */
    private double outputBias;

    /** Сохранённые взвешенные суммы скрытых нейронов для текущего прохода. */
    private final double[] hiddenPreActivation = new double[2];
    /** Сохранённые sigmoid-активации скрытых нейронов. */
    private final double[] hiddenActivation = new double[2];
    /** Взвешенная сумма выходного нейрона. */
    private double outputPreActivation;
    /** Вероятность положительного бинарного класса. */
    private double prediction;
    /** Binary cross-entropy текущего примера. */
    private double loss;
    /** Производная loss по выходной предактивации. */
    private double outputDelta;
    /** Производные loss по скрытым предактивациям. */
    private final double[] hiddenDelta = new double[2];
    /** Градиенты весов входного слоя. */
    private final double[][] gradientInputWeights = new double[2][2];
    /** Градиенты смещений скрытого слоя. */
    private final double[] gradientHiddenBias = new double[2];
    /** Градиенты весов выходного слоя. */
    private final double[][] gradientOutputWeights = new double[2][1];
    /** Градиент смещения выходного нейрона. */
    private double gradientOutputBias;

    /** Создаёт пример с фиксированными входом, меткой и начальными параметрами. */
    public BackpropExample() {
        reset();
    }

    /** Вычисляет взвешенные суммы и sigmoid-активации двух скрытых нейронов. */
    public void calculateHiddenLayer() {
        for (int h = 0; h < 2; h++) {
            hiddenPreActivation[h] = INPUT[0] * inputWeights[0][h]
                    + INPUT[1] * inputWeights[1][h] + hiddenBias[h];
            hiddenActivation[h] = ActivationFunctions.sigmoid(hiddenPreActivation[h]);
        }
    }

    /** Вычисляет выходной логит, бинарный прогноз sigmoid и binary cross-entropy. */
    public void calculateOutputAndLoss() {
        outputPreActivation = hiddenActivation[0] * outputWeights[0][0]
                + hiddenActivation[1] * outputWeights[1][0] + outputBias;
        prediction = ActivationFunctions.sigmoid(outputPreActivation);
        loss = -(TARGET * Math.log(prediction) + (1.0 - TARGET) * Math.log(1.0 - prediction));
    }

    /** Для sigmoid на выходе и binary cross-entropy вычисляет delta {@code prediction - target}. */
    public void calculateOutputDelta() {
        outputDelta = prediction - TARGET;
    }

    /** Передаёт выходную ошибку двум скрытым нейронам через веса и производную sigmoid. */
    public void calculateHiddenDeltas() {
        for (int h = 0; h < 2; h++) {
            hiddenDelta[h] = outputDelta * outputWeights[h][0]
                    * ActivationFunctions.sigmoidDerivativeFromOutput(hiddenActivation[h]);
        }
    }

    /** Считает градиенты всех весов и смещений до изменения параметров. */
    public void calculateGradients() {
        for (int h = 0; h < 2; h++) {
            gradientOutputWeights[h][0] = hiddenActivation[h] * outputDelta;
            gradientHiddenBias[h] = hiddenDelta[h];
            for (int i = 0; i < 2; i++) {
                gradientInputWeights[i][h] = INPUT[i] * hiddenDelta[h];
            }
        }
        gradientOutputBias = outputDelta;
    }

    /** Применяет один шаг SGD ко всем параметрам после вычисления градиентов. */
    public void updateWeights() {
        for (int i = 0; i < 2; i++) {
            for (int h = 0; h < 2; h++) {
                inputWeights[i][h] -= LEARNING_RATE * gradientInputWeights[i][h];
            }
            hiddenBias[i] -= LEARNING_RATE * gradientHiddenBias[i];
        }
        for (int h = 0; h < 2; h++) {
            outputWeights[h][0] -= LEARNING_RATE * gradientOutputWeights[h][0];
        }
        outputBias -= LEARNING_RATE * gradientOutputBias;
    }

    /** Возвращает все параметры и промежуточные значения к исходному примеру. */
    public void reset() {
        for (int i = 0; i < 2; i++) {
            System.arraycopy(INITIAL_INPUT_WEIGHTS[i], 0, inputWeights[i], 0, 2);
            hiddenBias[i] = INITIAL_HIDDEN_BIAS[i];
            outputWeights[i][0] = INITIAL_OUTPUT_WEIGHTS[i][0];
        }
        outputBias = INITIAL_OUTPUT_BIAS;
        clearStepValues();
    }

    /** Очищает только вычисленные значения и градиенты, сохраняя обученные параметры. */
    public void clearStepValues() {
        for (int i = 0; i < 2; i++) {
            hiddenPreActivation[i] = 0.0;
            hiddenActivation[i] = 0.0;
            hiddenDelta[i] = 0.0;
            gradientHiddenBias[i] = 0.0;
            gradientOutputWeights[i][0] = 0.0;
            for (int h = 0; h < 2; h++) gradientInputWeights[i][h] = 0.0;
        }
        outputPreActivation = prediction = loss = outputDelta = gradientOutputBias = 0.0;
    }

    /** @param index индекс входа (0 или 1); @return значение входного признака */
    public double input(int index) { return INPUT[index]; }
    /** @return правильная бинарная метка */
    public double target() { return TARGET; }
    /** @return фиксированный learning rate */
    public double learningRate() { return LEARNING_RATE; }
    /** @param input индекс входа; @param hidden индекс скрытого нейрона; @return вес связи */
    public double inputWeight(int input, int hidden) { return inputWeights[input][hidden]; }
    /** @param hidden индекс нейрона; @return его bias */
    public double hiddenBias(int hidden) { return hiddenBias[hidden]; }
    /** @param hidden индекс скрытого нейрона; @return вес его связи с выходом */
    public double outputWeight(int hidden) { return outputWeights[hidden][0]; }
    /** @return текущее смещение выходного нейрона */
    public double outputBias() { return outputBias; }
    /** @param hidden индекс скрытого нейрона; @return его предактивация */
    public double hiddenPreActivation(int hidden) { return hiddenPreActivation[hidden]; }
    /** @param hidden индекс скрытого нейрона; @return его sigmoid-активация */
    public double hiddenActivation(int hidden) { return hiddenActivation[hidden]; }
    /** @return предактивация выхода */
    public double outputPreActivation() { return outputPreActivation; }
    /** @return бинарный прогноз сети */
    public double prediction() { return prediction; }
    /** @return binary cross-entropy текущего прохода */
    public double loss() { return loss; }
    /** @return производная loss по выходному логиту */
    public double outputDelta() { return outputDelta; }
    /** @param hidden индекс скрытого нейрона; @return его delta */
    public double hiddenDelta(int hidden) { return hiddenDelta[hidden]; }
    /** @param input индекс входа; @param hidden индекс нейрона; @return градиент этого веса */
    public double gradientInputWeight(int input, int hidden) { return gradientInputWeights[input][hidden]; }
    /** @param hidden индекс нейрона; @return градиент его bias */
    public double gradientHiddenBias(int hidden) { return gradientHiddenBias[hidden]; }
    /** @param hidden индекс скрытого нейрона; @return градиент его выходного веса */
    public double gradientOutputWeight(int hidden) { return gradientOutputWeights[hidden][0]; }
    /** @return градиент выходного bias */
    public double gradientOutputBias() { return gradientOutputBias; }
}
