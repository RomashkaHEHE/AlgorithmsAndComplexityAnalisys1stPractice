package pavlov24.training;

/**
 * Преобразует логиты выходного слоя в распределение вероятностей классов.
 * Перед экспонентой вычитает максимальный логит; это не меняет softmax,
 * но делает вычисление устойчивее к переполнению.
 */
public final class Softmax {
    /** Запрещает создавать экземпляры класса со статическими вычислениями. */
    private Softmax() { }

    /**
     * Нормирует логиты так, чтобы каждая вероятность была неотрицательной,
     * а сумма вероятностей была равна единице с погрешностью double.
     *
     * @param logits оценки классов до нормировки
     * @return новый массив softmax-вероятностей в том же порядке, что и логиты
     */
    public static double[] probabilities(double[] logits) {
        double[] probabilities = new double[logits.length];
        double max = logits[0];
        for (double value : logits) {
            max = Math.max(max, value);
        }
        double sum = 0;
        for (int i = 0; i < logits.length; i++) {
            probabilities[i] = Math.exp(logits[i] - max);
            sum += probabilities[i];
        }
        for (int i = 0; i < logits.length; i++) {
            probabilities[i] /= sum;
        }
        return probabilities;
    }
}
