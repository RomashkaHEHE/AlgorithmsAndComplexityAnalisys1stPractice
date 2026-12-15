package pavlov24.training;

/**
 * Статические функции активации, используемые скрытыми слоями нейросети.
 * Класс не хранит параметров модели: методы можно вызывать независимо для каждого нейрона.
 */
public final class ActivationFunctions {
    /** Запрещает создавать экземпляры класса со статическими функциями. */
    private ActivationFunctions() { }

    /**
     * Вычисляет сигмоиду, переводящую вещественный логит в диапазон от 0 до 1.
     * Для положительных и отрицательных аргументов используются разные формы,
     * чтобы уменьшить риск переполнения экспоненты.
     *
     * @param x входная взвешенная сумма нейрона до активации
     * @return значение {@code 1 / (1 + exp(-x))} в интервале (0, 1)
     */
    public static double sigmoid(double x) {
        if (x >= 0) {
            return 1 / (1 + Math.exp(-x));
        }
        double exp = Math.exp(x);
        return exp / (1 + exp);
    }

    /**
     * Вычисляет производную sigmoid по её входу через сохранённый выход активации.
     * Такая форма позволяет backprop не вычислять экспоненту повторно.
     *
     * @param activation ранее вычисленное значение sigmoid(z)
     * @return производная {@code activation * (1 - activation)}
     */
    public static double sigmoidDerivativeFromOutput(double activation) {
        return activation * (1 - activation);
    }
}
