package pavlov24.ui;

import pavlov24.training.BackpropExample;

import java.util.Locale;

/**
 * Формирует подписи и подробные объяснения для пошаговой вкладки.
 * Класс только отображает уже вычисленные данные из {@link BackpropExample};
 * он не хранит веса и не выполняет шаги обучения.
 */
public final class BackpropWalkthroughPresenter {
    /**
     * Выбирает текст кнопки по этапу показа.
     *
     * @param phase текущее состояние визуализации
     * @return подпись действия, которое выполнится по нажатию
     */
    public String nextButtonText(BackpropPhase phase) {
        return switch (phase) {
            case START -> "Вычислить скрытый слой";
            case HIDDEN_FORWARD -> "Вычислить выход и loss";
            case OUTPUT_FORWARD -> "Найти ошибку выхода";
            case OUTPUT_DELTA -> "Передать ошибку назад";
            case HIDDEN_DELTA -> "Посчитать градиенты";
            case GRADIENTS -> "Обновить веса";
            case UPDATE -> "Начать следующую итерацию";
        };
    }

    /**
     * Создаёт учебное объяснение для указанного этапа из уже вычисленных значений модели.
     *
     * @param example математическая модель и промежуточные результаты примера
     * @param phase этап, который интерфейс сейчас показывает
     * @param iteration число завершённых шагов обновления
     * @return текст, который панель преобразует в оформленный HTML
     */
    public String details(BackpropExample example, BackpropPhase phase, int iteration) {
        return switch (phase) {
            case START -> startDetails(example, iteration);
            case HIDDEN_FORWARD -> hiddenForwardDetails(example);
            case OUTPUT_FORWARD -> outputForwardDetails(example);
            case OUTPUT_DELTA -> outputDeltaDetails(example);
            case HIDDEN_DELTA -> hiddenDeltaDetails(example);
            case GRADIENTS -> gradientsDetails(example);
            case UPDATE -> updateDetails(example);
        };
    }

    /** Показывает фиксированный пример и текущие параметры до следующего forward pass. */
    private String startDetails(BackpropExample e, int iteration) {
        return "Один обучающий пример\n"
                + "Вход: x₁ = " + f(e.input(0)) + ", x₂ = " + f(e.input(1)) + "\n"
                + "Цель: y = " + f(e.target()) + "\n"
                + (iteration == 0 ? "Начальные параметры: " : "Параметры после итерации " + iteration + ": ")
                + "W₁ = [[" + f(e.inputWeight(0, 0)) + ", " + f(e.inputWeight(0, 1)) + "], ["
                + f(e.inputWeight(1, 0)) + ", " + f(e.inputWeight(1, 1)) + "]], b₁ = ["
                + f(e.hiddenBias(0)) + ", " + f(e.hiddenBias(1)) + "]\n"
                + "W₂ = [" + f(e.outputWeight(0)) + ", " + f(e.outputWeight(1)) + "]ᵀ, b₂ = "
                + f(e.outputBias()) + "\n"
                + "Скорость обучения: η = " + f(e.learningRate()) + "\n\n"
                + "На каждом нажатии будет показан один этап. Выходной нейрон использует sigmoid, "
                + "а loss — бинарную cross-entropy. Основная модель стрелок использует softmax для четырёх классов.";
    }

    /** Формирует формулы, подстановки и результаты скрытого слоя. */
    private String hiddenForwardDetails(BackpropExample e) {
        return "Сначала вычисляем взвешенную сумму z, затем применяем sigmoid.\n\n"
                + "НЕЙРОН h₁\n"
                + "Формула: z₁ = x₁·w₁₁ + x₂·w₂₁ + b₁\n"
                + "Подстановка: z₁ = " + f(e.input(0)) + "·" + f(e.inputWeight(0, 0))
                + " + " + f(e.input(1)) + "·" + f(e.inputWeight(1, 0)) + " + " + f(e.hiddenBias(0)) + "\n"
                + "Результат: z₁ = " + f(e.hiddenPreActivation(0)) + "\n"
                + "Активация: a₁ = σ(z₁) = " + f(e.hiddenActivation(0)) + "\n\n"
                + "НЕЙРОН h₂\n"
                + "Формула: z₂ = x₁·w₁₂ + x₂·w₂₂ + b₂\n"
                + "Подстановка: z₂ = " + f(e.input(0)) + "·" + f(e.inputWeight(0, 1))
                + " + " + f(e.input(1)) + "·" + f(e.inputWeight(1, 1)) + " + " + f(e.hiddenBias(1)) + "\n"
                + "Результат: z₂ = " + f(e.hiddenPreActivation(1)) + "\n"
                + "Активация: a₂ = σ(z₂) = " + f(e.hiddenActivation(1)) + "\n\n"
                + "Сигмоида: σ(z)=1/(1+e^(−z)). Значения a₁ и a₂ передаются следующему слою.";
    }

    /** Формирует вывод логита, прогноза и binary cross-entropy. */
    private String outputForwardDetails(BackpropExample e) {
        return "Выходной нейрон объединяет две активации скрытого слоя.\n\n"
                + "Формула: z_out = a₁·v₁ + a₂·v₂ + b_out\n"
                + "Подстановка: z_out = " + f(e.hiddenActivation(0)) + "·" + f(e.outputWeight(0))
                + " + " + f(e.hiddenActivation(1)) + "·" + f(e.outputWeight(1)) + " + " + f(e.outputBias()) + "\n"
                + "Результат: z_out = " + f(e.outputPreActivation()) + "\n"
                + "Прогноз: ŷ = σ(z_out) = " + f(e.prediction()) + "\n\n"
                + "Функция ошибки: L=−[y·ln(ŷ)+(1−y)·ln(1−ŷ)]\n"
                + "Подстановка: L=−[" + f(e.target()) + "·ln(" + f(e.prediction()) + ")+(1−"
                + f(e.target()) + ")·ln(1−" + f(e.prediction()) + ")]\n"
                + "Итог: L = " + f(e.loss()) + ". Правильная метка y=" + f(e.target()) + ".";
    }

    /** Объясняет производную loss по выходному логиту и её знак. */
    private String outputDeltaDetails(BackpropExample e) {
        return "Нужно понять, как изменить выходной логит z₃, чтобы уменьшить loss.\n"
                + "Для sigmoid на выходе и binary cross-entropy производная упрощается:\n\n"
                + "δ₃ = ∂L/∂z₃ = ŷ − y = " + f(e.prediction()) + " − " + f(e.target())
                + " = " + f(e.outputDelta()) + "\n\n"
                + (e.outputDelta() < 0
                ? "Знак отрицательный: выход ниже цели, поэтому обновление должно повысить выход."
                : "Знак положительный: выход выше цели, поэтому обновление должно понизить выход.");
    }

    /** Показывает распространение ошибки к скрытым нейронам. */
    private String hiddenDeltaDetails(BackpropExample e) {
        return "Ошибка распределяется по скрытым нейронам с учётом связи с выходом и производной sigmoid:\n\n"
                + "δ₁ = δ₃·v₁·σ'(z₁) = " + f(e.outputDelta()) + "·" + f(e.outputWeight(0))
                + "·" + f(e.hiddenActivation(0)) + "·(1−" + f(e.hiddenActivation(0)) + ") = " + f(e.hiddenDelta(0)) + "\n"
                + "δ₂ = δ₃·v₂·σ'(z₂) = " + f(e.outputDelta()) + "·" + f(e.outputWeight(1))
                + "·" + f(e.hiddenActivation(1)) + "·(1−" + f(e.hiddenActivation(1)) + ") = " + f(e.hiddenDelta(1)) + "\n\n"
                + "Множитель v переносит ошибку через связь; σ' учитывает чувствительность нейрона.";
    }

    /** Формирует список подстановок для градиентов весов и bias. */
    private String gradientsDetails(BackpropExample e) {
        StringBuilder text = new StringBuilder("Градиент веса равен входу этой связи, умноженному на delta нейрона-получателя.\n\n");
        for (int h = 0; h < 2; h++) {
            text.append("∂L/∂v").append(h + 1).append(" = a").append(h + 1).append("·δ₃ = ")
                    .append(f(e.hiddenActivation(h))).append("·").append(f(e.outputDelta())).append(" = ")
                    .append(f(e.gradientOutputWeight(h))).append('\n');
            for (int i = 0; i < 2; i++) {
                text.append("∂L/∂w₁[").append(i + 1).append(",").append(h + 1).append("] = x")
                        .append(i + 1).append("·δ").append(h + 1).append(" = ").append(f(e.input(i)))
                        .append("·").append(f(e.hiddenDelta(h))).append(" = ")
                        .append(f(e.gradientInputWeight(i, h))).append('\n');
            }
            text.append("∂L/∂b₁[").append(h + 1).append("] = δ").append(h + 1).append(" = ")
                    .append(f(e.gradientHiddenBias(h))).append("\n\n");
        }
        return text.append("∂L/∂b₂ = δ₃ = ").append(f(e.gradientOutputBias())).toString();
    }

    /** Восстанавливает старые значения из результата update и показывает шаг SGD. */
    private String updateDetails(BackpropExample e) {
        StringBuilder text = new StringBuilder("Правило SGD: параметр_new = параметр_old − η · градиент\n")
                .append("η = ").append(f(e.learningRate())).append("; все градиенты вычислены до обновления.\n\n");
        for (int i = 0; i < 2; i++) {
            for (int h = 0; h < 2; h++) {
                double updated = e.inputWeight(i, h);
                double gradient = e.gradientInputWeight(i, h);
                text.append("w₁[").append(i + 1).append(",").append(h + 1).append("]: ")
                        .append(f(updated + e.learningRate() * gradient)).append(" − ")
                        .append(f(e.learningRate())).append("·").append(f(gradient)).append(" = ")
                        .append(f(updated)).append('\n');
            }
            double updatedBias = e.hiddenBias(i);
            double biasGradient = e.gradientHiddenBias(i);
            text.append("b₁[").append(i + 1).append("]: ")
                    .append(f(updatedBias + e.learningRate() * biasGradient))
                    .append(" → ").append(f(updatedBias)).append('\n');
        }
        for (int h = 0; h < 2; h++) {
            double updated = e.outputWeight(h);
            double gradient = e.gradientOutputWeight(h);
            text.append("w₂[").append(h + 1).append("]: ")
                    .append(f(updated + e.learningRate() * gradient)).append(" → ").append(f(updated)).append('\n');
        }
        double updatedBias = e.outputBias();
        double biasGradient = e.gradientOutputBias();
        text.append("b₂: ").append(f(updatedBias + e.learningRate() * biasGradient)).append(" → ")
                .append(f(updatedBias))
                .append("\n\nНа диаграмме уже показаны обновлённые веса; активации в узлах рассчитаны до обновления. Нажмите ещё раз, чтобы начать следующую итерацию.");
        return text.toString();
    }

    /** @param value число для вывода; @return форматированное значение с пятью знаками */
    private static String f(double value) {
        return String.format(Locale.ROOT, "%.5f", value);
    }
}
